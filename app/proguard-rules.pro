# LockVault ProGuard rules
# No special rules required for the default build (minify disabled).
# Keep our service/overlay entry points obfuscation-safe if minify is enabled later.
-keep class com.lockvault.app.lock.** { *; }
-keep class com.lockvault.app.ui.** { *; }
