package id.shaf.tv

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Membuka Shaf otomatis setelah TV box menyala (misalnya setelah listrik padam). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val i = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { context.startActivity(i) } catch (_: Exception) {}
    }
}
