plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "id.shaf.tv"
    compileSdk = 34

    defaultConfig {
        applicationId = "id.shaf.tv"
        minSdk = 21
        targetSdk = 34
        // Di GitHub Actions nomor build dan nama tag dipakai, supaya versi baru selalu lebih tinggi
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
        versionName = System.getenv("GITHUB_REF_NAME")?.takeIf { it.startsWith("v") }?.removePrefix("v") ?: "dev"
    }

    // Kunci tanda tangan tetap: android/shaf.keystore, dikunci dengan sandi dari rahasia GitHub
    // SHAF_KEY_PASSWORD. Tanpa sandi itu (misalnya build di laptop) dipakai kunci debug biasa.
    val keyFile = rootProject.file("shaf.keystore")
    val keyPass = System.getenv("SHAF_KEY_PASSWORD").orEmpty()
    if (keyFile.exists() && keyPass.isNotEmpty()) {
        signingConfigs.getByName("debug") {
            storeFile = keyFile
            storePassword = keyPass
            keyAlias = "shaf"
            keyPassword = keyPass
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    // Halaman layar dan editor diambil dari folder /web di akar repo
    sourceSets["main"].assets.srcDir(layout.buildDirectory.dir("generated/shafAssets"))
}

val copyWeb by tasks.registering(Copy::class) {
    from(rootProject.file("../web"))
    into(layout.buildDirectory.dir("generated/shafAssets/web"))
}
tasks.named("preBuild") { dependsOn(copyWeb) }

dependencies {
    implementation("org.nanohttpd:nanohttpd:2.3.1")
}
