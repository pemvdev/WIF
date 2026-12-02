import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat
import java.util.Locale

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

if (providers.systemProperty("os.name").get().startsWith("Windows")) {
    val checkout = rootDir.toPath().toAbsolutePath().normalize()
    val oneDriveRoots = listOf("OneDrive", "OneDriveConsumer", "OneDriveCommercial")
        .mapNotNull { providers.environmentVariable(it).orNull }
        .filter { it.isNotBlank() }
        .map { Path.of(it).toAbsolutePath().normalize() }
    val localAppData = providers.environmentVariable("LOCALAPPDATA").orNull

    // OneDrive can mark generated folders read-only between builds.
    if (!localAppData.isNullOrBlank() && oneDriveRoots.any { checkout.startsWith(it) }) {
        val checkoutId = HexFormat.of().formatHex(
            MessageDigest.getInstance("SHA-256")
                .digest(checkout.toString().lowercase(Locale.ROOT).toByteArray(Charsets.UTF_8))
        ).take(16)
        val localBuildRoot = file(localAppData).resolve("WIF/builds/$checkoutId")

        allprojects {
            val output = if (path == ":") "root" else "modules/${path.removePrefix(":").replace(':', '/')}"
            layout.buildDirectory.set(localBuildRoot.resolve(output))
        }
    }
}
