plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.vexor.unbound.googleauth"
    compileSdk = 35
    defaultConfig { minSdk = 23 }
}

dependencies {
    implementation("org.godotengine:godot:4.8.0.stable")
    implementation("com.google.android.gms:play-services-auth:21.3.0")
}
