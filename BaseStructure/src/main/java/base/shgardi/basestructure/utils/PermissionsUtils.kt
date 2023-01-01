package base.shgardi.basestructure.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import base.shgardi.basestructure.app_base.REQUEST_CALL_PERMISSIONS
import base.shgardi.basestructure.app_base.REQUEST_NETWORK_PERMISSIONS
import timber.log.Timber
import java.lang.Exception

object PermissionsUtils {

    fun hasLocationPermissions(context: Context): Boolean {

        return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    fun checkNetworkPermission(activity: Activity) {
        if (ActivityCompat.checkSelfPermission(
                        activity, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity,
                    arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION), REQUEST_NETWORK_PERMISSIONS
            )

            return
        }
    }

    fun hasCallPermission(activity: Activity): Boolean {
        if (ContextCompat.checkSelfPermission(activity,
                        Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity,
                    arrayOf(Manifest.permission.CALL_PHONE),
                    REQUEST_CALL_PERMISSIONS
            )
            return false
        }
        return true
    }


    fun checkCallPermissionInFragment(
        activity: Context,
        requestPermissionLauncher: ActivityResultLauncher<String>? = null
    ): Boolean {

        Timber.d("checkCallPermissionInFragment triggered ")
        if (ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.CALL_PHONE
            )
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher?.launch(android.Manifest.permission.CALL_PHONE)
            return false
        }
        Timber.d("checkCallPermissionInFragment true ")

        return true
    }

    fun checkRecordPermissionInFragment(activity: Activity, fragment: Fragment): Boolean {
        if (ContextCompat.checkSelfPermission(
                        activity,
                        Manifest.permission.CALL_PHONE
                )
                != PackageManager.PERMISSION_GRANTED
        ) {
            val requestCode = REQUEST_CALL_PERMISSIONS
            fragment.requestPermissions(
                    arrayOf(Manifest.permission.CALL_PHONE),
                    requestCode
            )
            return false
        }
        return true
    }

    fun checkCallPermission(activity: Activity) {
        if (ContextCompat.checkSelfPermission(activity,
                        Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity,
                    arrayOf(Manifest.permission.CALL_PHONE),
                    REQUEST_CALL_PERMISSIONS
            )
        }
    }

    fun checkLocationPermissions(activity: Activity): Boolean {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
        ) {
            try {
                ActivityCompat.requestPermissions(
                        activity,
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                        123
                )
                return false
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
        return true
    }

    fun hasRecordPermission(activity: Activity): Boolean {
        return (ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED)
    }

    fun requestRecordPermission(activity: Activity) {
        ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                125
        )
    }


}

