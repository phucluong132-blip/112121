package com.example.data.repository

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.example.data.model.InstalledDeviceInfo
import com.example.data.model.StoreApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppChecker(private val context: Context) {

    suspend fun checkInstalledVersions(apps: List<StoreApp>): Map<String, InstalledDeviceInfo> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val result = mutableMapOf<String, InstalledDeviceInfo>()
            apps.forEach { app ->
                val pkg = app.packageName.trim()
                if (pkg.isEmpty()) return@forEach
                val info = getPackageInfoSafely(pm, pkg) ?: return@forEach
                result[app.id] = info
            }
            result
        }

    @Suppress("DEPRECATION")
    private fun getPackageInfoSafely(pm: PackageManager, packageName: String): InstalledDeviceInfo? {
        return runCatching {
            val pi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                pm.getPackageInfo(packageName, 0)
            }
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pi.longVersionCode
            } else {
                pi.versionCode.toLong()
            }
            val name = pi.versionName ?: code.toString()
            InstalledDeviceInfo(
                packageName = packageName,
                versionCode = code,
                versionName = name
            )
        }.getOrNull()
    }
}
