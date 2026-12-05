package id.shaf.tv

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import fi.iki.elonen.NanoHTTPD
import fi.iki.elonen.NanoHTTPD.IHTTPSession
import fi.iki.elonen.NanoHTTPD.Method
import fi.iki.elonen.NanoHTTPD.Response
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.net.Inet4Address
import java.net.NetworkInterface
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Server mini di jaringan Wi-Fi masjid.
 * - Menyajikan layar TV (/) dan editor HP (/atur/) dari folder assets/web
 * - API yang sama persis dengan dev/server.js, supaya bisa diuji di laptop
 * Data tersimpan di penyimpanan internal aplikasi, tidak pernah dikirim ke internet.
 */
class LocalServer private constructor(private val ctx: Context) : NanoHTTPD(PORT) {

    private val rnd = SecureRandom()
    private val stateFile = File(ctx.filesDir, "state.json")
    private val prefs = ctx.getSharedPreferences("shaf", Context.MODE_PRIVATE)
    private val tokens = mutableSetOf<String>()

    private var rev = 0
    private var state = JSONObject()
    private var pairCode = ""
    private var pairUntil = 0L
    private var pairUrl = ""
    private var cmd: JSONObject? = null
    private var fails = 0
    private var lockUntil = 0L

    init {
        try {
            if (stateFile.exists()) {
                val j = JSONObject(stateFile.readText())
                rev = j.optInt("rev", 0)
                state = j.optJSONObject("state") ?: JSONObject()
            }
        } catch (_: Exception) {}
        if (!prefs.contains("salt")) prefs.edit().putString("salt", hex(8)).apply()
    }

    /* Jam dari HP pengurus, disimpan relatif ke waktu sejak TV box menyala (elapsedRealtime).
       Tetap benar walau jam sistem TV box salah, dan gugur otomatis saat TV box menyala ulang. */
    private fun bootCount(): Int = if (Build.VERSION.SDK_INT >= 24)
        try { Settings.Global.getInt(ctx.contentResolver, Settings.Global.BOOT_COUNT) } catch (_: Exception) { -1 } else -1
    private var phoneMinusMono: Long? = null
    init {
        val bc = bootCount()
        if (bc >= 0 && prefs.getInt("clockBoot", -2) == bc && prefs.contains("phoneMinusMono"))
            phoneMinusMono = prefs.getLong("phoneMinusMono", 0)
    }
    private fun setClock(n: Long) {
        if (n < 1_700_000_000_000L || n > 4_000_000_000_000L) return
        val v = n - SystemClock.elapsedRealtime(); phoneMinusMono = v
        prefs.edit().putLong("phoneMinusMono", v).putInt("clockBoot", bootCount()).apply()
    }
    private fun clockFix(): Any = phoneMinusMono?.let { it + SystemClock.elapsedRealtime() - System.currentTimeMillis() } ?: JSONObject.NULL

    private fun hex(n: Int): String { val b = ByteArray(n); rnd.nextBytes(b); return b.joinToString("") { "%02x".format(it) } }
    private fun hash(pin: String): String {
        val d = MessageDigest.getInstance("SHA-256").digest((prefs.getString("salt", "") + ":" + pin).toByteArray())
        return d.joinToString("") { "%02x".format(it) }
    }
    private fun save() = stateFile.writeText(JSONObject().put("rev", rev).put("state", state).toString())

    private fun json(status: Response.Status, o: JSONObject): Response =
        NanoHTTPD.newFixedLengthResponse(status, "application/json", o.toString()).apply { addHeader("Cache-Control", "no-store") }
    private fun err(status: Response.Status, msg: String) = json(status, JSONObject().put("error", msg))

    private fun body(s: IHTTPSession): JSONObject {
        val len = s.headers["content-length"]?.toIntOrNull() ?: 0
        if (len <= 0) return JSONObject()
        if (len > 20_000_000) throw IllegalArgumentException("too big")
        val buf = ByteArray(len)
        var off = 0
        val input: InputStream = s.inputStream
        while (off < len) { val r = input.read(buf, off, len - off); if (r < 0) break; off += r }
        return JSONObject(String(buf, 0, off, Charsets.UTF_8))
    }
    private fun authed(s: IHTTPSession) = tokens.contains((s.headers["authorization"] ?: "").removePrefix("Bearer "))

    @Synchronized
    override fun serve(s: IHTTPSession): Response {
        val p = s.uri
        val m = s.method
        try {
            if (p == "/api/state" && m == Method.GET) {
                val o = JSONObject().put("rev", rev).put("state", state)
                o.put("cmd", cmd ?: JSONObject.NULL)
                o.put("clockFix", clockFix())
                o.put("pair", if (pairUntil > System.currentTimeMillis())
                    JSONObject().put("code", pairCode).put("until", pairUntil).put("url", pairUrl) else JSONObject.NULL)
                return json(Response.Status.OK, o)
            }
            if (p == "/api/info") {
                return json(Response.Status.OK, JSONObject().put("hasPin", prefs.contains("pin")).put("name", state.optString("name")))
            }
            if (p == "/api/pair" && m == Method.POST) {
                pairCode = (100000 + rnd.nextInt(900000)).toString()
                pairUntil = System.currentTimeMillis() + 60_000
                pairUrl = "http://${lanIp()}:$PORT/atur/?k=$pairCode"
                return json(Response.Status.OK, JSONObject().put("code", pairCode).put("until", pairUntil).put("url", pairUrl))
            }
            if (p == "/api/auth" && m == Method.POST) {
                if (System.currentTimeMillis() < lockUntil) return err(Response.Status.FORBIDDEN, "Terlalu banyak percobaan. Tunggu sebentar")
                val b = body(s)
                val pin = b.optString("pin")
                if (!Regex("^\\d{4,6}$").matches(pin)) return err(Response.Status.BAD_REQUEST, "PIN harus 4 sampai 6 angka")
                if (!prefs.contains("pin")) {
                    if (pairCode.isEmpty() || pairCode != b.optString("code") || pairUntil < System.currentTimeMillis())
                        return err(Response.Status.FORBIDDEN, "Kode sambung tidak cocok atau sudah lewat. Panggil QR lagi di TV")
                    prefs.edit().putString("pin", hash(pin)).apply()
                } else if (prefs.getString("pin", "") != hash(pin)) {
                    if (++fails >= 5) { lockUntil = System.currentTimeMillis() + 60_000; fails = 0 }
                    return err(Response.Status.FORBIDDEN, "PIN salah")
                }
                fails = 0; pairUntil = 0
                if (b.has("now")) setClock(b.optLong("now"))
                val t = hex(16); tokens.add(t)
                return json(Response.Status.OK, JSONObject().put("token", t))
            }
            if (p == "/api/state" && m == Method.POST) {
                if (!authed(s)) return err(Response.Status.UNAUTHORIZED, "Perlu masuk lagi")
                val b = body(s)
                val st = b.optJSONObject("state") ?: return err(Response.Status.BAD_REQUEST, "Data tidak valid")
                state = st; rev++; save()
                return json(Response.Status.OK, JSONObject().put("rev", rev))
            }
            if (p == "/api/clock" && m == Method.POST) {
                if (!authed(s)) return err(Response.Status.UNAUTHORIZED, "Perlu masuk lagi")
                setClock(body(s).optLong("now"))
                return json(Response.Status.OK, JSONObject().put("clockFix", clockFix()))
            }
            if (p == "/api/cmd" && m == Method.POST) {
                if (!authed(s)) return err(Response.Status.UNAUTHORIZED, "Perlu masuk lagi")
                val b = body(s)
                cmd = JSONObject().put("id", hex(4)).put("mode", b.optString("mode")).put("at", System.currentTimeMillis())
                return json(Response.Status.OK, cmd!!)
            }
            if (p == "/api/pin" && m == Method.POST) {
                if (!authed(s)) return err(Response.Status.UNAUTHORIZED, "Perlu masuk lagi")
                val pin = body(s).optString("pin")
                if (!Regex("^\\d{4,6}$").matches(pin)) return err(Response.Status.BAD_REQUEST, "PIN harus 4 sampai 6 angka")
                prefs.edit().putString("pin", hash(pin)).apply(); tokens.clear()
                return json(Response.Status.OK, JSONObject().put("ok", true))
            }
            return asset(p)
        } catch (e: Exception) {
            return err(Response.Status.INTERNAL_ERROR, "Gagal memproses")
        }
    }

    private fun asset(uri: String): Response {
        var path = uri.trimStart('/').substringBefore('?')
        if (path.contains("..")) return NanoHTTPD.newFixedLengthResponse(Response.Status.FORBIDDEN, "text/plain", "")
        if (path.isEmpty() || path.endsWith("/")) path += "index.html"
        val candidates = listOf("web/$path", "web/$path/index.html")
        for (c in candidates) {
            try {
                val input = ctx.assets.open(c)
                return NanoHTTPD.newChunkedResponse(Response.Status.OK, mime(c), input)
            } catch (_: Exception) {}
        }
        return NanoHTTPD.newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Tidak ada")
    }

    private fun mime(f: String) = when (f.substringAfterLast('.').lowercase()) {
        "html" -> "text/html; charset=utf-8"; "js" -> "text/javascript"; "css" -> "text/css"
        "png" -> "image/png"; "webp" -> "image/webp"; "jpg", "jpeg" -> "image/jpeg"; "svg" -> "image/svg+xml"
        "woff2" -> "font/woff2"; "json" -> "application/json"; else -> "application/octet-stream"
    }

    private fun lanIp(): String {
        try {
            val list = NetworkInterface.getNetworkInterfaces().toList()
                .filter { it.isUp && !it.isLoopback }
                .sortedBy { if (it.name.startsWith("wlan")) 0 else if (it.name.startsWith("eth")) 1 else 2 }
            for (ni in list) for (a in ni.inetAddresses.toList()) if (a is Inet4Address && !a.isLoopbackAddress) return a.hostAddress ?: continue
        } catch (_: Exception) {}
        return "127.0.0.1"
    }

    companion object {
        const val PORT = 8080
        const val LOCAL_URL = "http://127.0.0.1:$PORT/"
        @Volatile private var instance: LocalServer? = null
        fun start(ctx: Context) {
            if (instance != null) return
            synchronized(this) {
                if (instance == null) {
                    val s = LocalServer(ctx)
                    s.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false)
                    instance = s
                }
            }
        }
    }
}
