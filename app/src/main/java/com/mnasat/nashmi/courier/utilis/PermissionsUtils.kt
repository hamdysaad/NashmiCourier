package com.mnasat.nashmi.courier.utilis

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
//import io.sentry.core.Sentry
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
                    arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION), REQUEST_NETWORK_PERMISSIONS)

            return
        }
    }

    fun checkAccessNotificationPolicy(activity: Activity): Boolean{
        if ( ActivityCompat.checkSelfPermission(activity,
                        Manifest.permission.ACCESS_NOTIFICATION_POLICY)
                != PackageManager.PERMISSION_GRANTED) {
            Log.d("TestingAccessNotification ", "false")

            ActivityCompat.requestPermissions(activity,
                    arrayOf(Manifest.permission.ACCESS_NOTIFICATION_POLICY),
                    ACCESS_NOTIFICATIONS_POLICY)
            return false
        }
        Log.d("TestingAccessNotification ", "true")

        return true
    }

    fun hasCallPermission(activity: Activity): Boolean {
        if (ContextCompat.checkSelfPermission(activity,
                        Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity,
                    arrayOf(Manifest.permission.CALL_PHONE),
                    REQUEST_CALL_PERMISSIONS)
            return false
        }
        return true
    }


    fun checkCallPermissionInFragment(activity: Activity, fragment: Fragment): Boolean {
        Log.d("TEstingCall ", "checkCallPermissionInFragment triggered ")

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
            Log.d("TEstingCall ", "checkCallPermissionInFragment false ")

            return false
        }
        Log.d("TEstingCall ", "checkCallPermissionInFragment true ")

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
                    REQUEST_CALL_PERMISSIONS)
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
//                Sentry.captureException(ex)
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
                123
        )
    }


}

