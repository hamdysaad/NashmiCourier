package com.mnasat.nashmi.courier.utilis

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat.startActivityForResult
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity

const val DRAW_OVER_OTHER_APP_PERMISSION = 123
fun askForSystemOverlayPermission(activity: Activity) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M /*&& !Settings.canDrawOverlays(activity!!.applicationContext)*/) {
        //If the draw over permission is not available to open the settings screen
        //to grant the permission.
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + activity.packageName))
        activity.startActivityForResult(intent, DRAW_OVER_OTHER_APP_PERMISSION)
    }
}

 fun restartApplication(activity: Activity){
    val restartApp = Intent(activity, MainActivity::class.java)
    restartApp.flags = Intent.FLAG_ACTIVITY_NEW_TASK
    restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
    restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
     activity.finish()
     activity.startActivity(restartApp)
}
