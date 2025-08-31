package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build

fun Context.getVersionCode(packageName: String = this.packageName): String {
    var versionCode = ""
    getPackageInfo(packageName)?.let {
        versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            it.longVersionCode.toString()
        } else {
            it.versionCode.toString()
        }
    }
    return versionCode
}

fun Context.getVersionName(packageName: String = this.packageName): String {
    return (if (getPackageInfo(packageName) != null)
        getPackageInfo(packageName)!!.versionName else "").toString()
}

fun Context.getPackageInfo(packageName: String = this.packageName): PackageInfo? {
    return try {
        this.packageManager.getPackageInfo(packageName, 0)
    } catch (e: PackageManager.NameNotFoundException) {
        null
    }
}