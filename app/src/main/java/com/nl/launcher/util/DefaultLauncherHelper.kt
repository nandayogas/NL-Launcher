package com.nl.launcher.util

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.provider.Settings

object DefaultLauncherHelper {

    /** True jika NL Launcher saat ini dipilih sebagai Home default. */
    fun isDefaultLauncher(context: Context): Boolean {
        val roleManager = context.getSystemService(RoleManager::class.java) ?: return false
        return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
    }

    /**
     * Intent untuk meminta pengguna memilih NL Launcher sebagai Home.
     * Jika RoleManager tidak tersedia, fallback ke layar pengaturan Home.
     */
    fun createRequestIntent(context: Context): Intent {
        val roleManager = context.getSystemService(RoleManager::class.java)
        return roleManager?.createRequestRoleIntent(RoleManager.ROLE_HOME)
            ?: Intent(Settings.ACTION_HOME_SETTINGS)
    }
}
