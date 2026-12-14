plugins {
    id("com.android.application") version "9.4.1" apply false
    // AGP 9+ provides built-in Kotlin. The Compose compiler plugin remains explicit.
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}
