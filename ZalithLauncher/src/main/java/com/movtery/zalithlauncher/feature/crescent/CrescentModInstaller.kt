package com.movtery.zalithlauncher.feature.crescent

import android.content.Context
import android.util.Log
import com.movtery.zalithlauncher.feature.version.Version
import java.io.File

/**
 * Installs the bundled Crescent Client Fabric mod into a version's mods folder
 * before the game starts. Only applies to Minecraft 1.21.11 with Fabric.
 */
object CrescentModInstaller {
    private const val TAG = "CrescentModInstaller"
    private const val MC_VERSION = "1.21.11"
    private const val ASSET_PATH = "crescent/crescent-mod.jar"
    private const val TARGET_NAME = "crescent-client.jar"

    @JvmStatic
    fun installFor(context: Context, version: Version) {
        runCatching {
            val info = version.getVersionInfo() ?: return
            if (info.minecraftVersion != MC_VERSION) return
            val hasFabric = info.loaderInfo?.any { it.name.equals("fabric", ignoreCase = true) } == true
            if (!hasFabric) return

            val modsDir = File(version.getGameDir(), "mods").apply { mkdirs() }
            val target = File(modsDir, TARGET_NAME)
            context.assets.open(ASSET_PATH).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            Log.i(TAG, "Installed Crescent mod to ${target.absolutePath}")
        }.onFailure { Log.w(TAG, "Could not install Crescent mod", it) }
    }
}
