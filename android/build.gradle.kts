plugins {
    id("com.android.application") version "9.5.3" apply false
    // AGP 9.5 provides built-in Kotlin; this plugin supplies the Compose compiler.
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}
