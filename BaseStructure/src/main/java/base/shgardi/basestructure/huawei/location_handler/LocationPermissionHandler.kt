package base.shgardi.basestructure.huawei.location_handler

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale
import androidx.core.content.ContextCompat.checkSelfPermission
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.R
import timber.log.Timber

class LocationPermissionHandler(
    val activity: AppCompatActivity,
    val listener: LocationPermissionListener,
    var ignoreAccessBackgroundPermission: Boolean
) {

    private var isRequesting = false
    private var startSettingLocation: ActivityResultLauncher<Intent>? = null
    private var requestPermission: ActivityResultLauncher<Array<String>>? = null
    private val context: Context = activity

    init {
        requestPermission =
            activity.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { mapResult ->
                isRequesting = false
                val isGranted = mapResult.values.any { it }
                onResultPermission(isGranted || (isFinLocationPermission() && isCoarseLocationPermission()))
            }

        startSettingLocation =
            activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { it ->
                Timber.e("startSettingLocation $it")
                isRequesting = false
                onPermissionGranted()
            }
    }

    @Synchronized
    private fun onResultPermission(isGranted: Boolean?) {
        if (isGranted == true) {
            onPermissionGranted()
        } else
            onPermissionDenied()
    }

    private fun onPermissionDenied() {
        listener.onPermissionDenied()
    }

    private fun onPermissionGranted() {
        listener.onPermissionGranted()
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    fun checkLocationPermission(): Boolean {
        return isFinLocationPermission() && isCoarseLocationPermission() && (ignoreAccessBackgroundPermission || isAccessBackgroundLocationPermission() != false)
    }

    private fun isAccessBackgroundLocationPermission(): Boolean? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            checkSelfPermission(
                context,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            null
        }
    }

    private fun isFinLocationPermission(): Boolean {
        return checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun isCoarseLocationPermission(): Boolean {
        return checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }


    @RequiresApi(api = Build.VERSION_CODES.M)
    fun requestRuntimeLocationPermission() {
        Timber.e("requestRuntimeLocationPermission")
        isRequesting = true
        if (isFinLocationPermission() && isCoarseLocationPermission()) {
            if (isAccessBackgroundLocationPermission() == false) {
                if (!shouldShowRequestPermissionRationale(
                        activity,
                        Manifest.permission.ACCESS_BACKGROUND_LOCATION
                    ) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ) {
                    val builder = AlertDialog.Builder(context)
                    builder.setTitle(activity.getString(R.string.access_backgorund_dialog_title))
                    builder.setMessage(R.string.background_location_access_message)
                    builder.setPositiveButton(android.R.string.ok, null)
                    builder.setOnDismissListener {
                        requestRuntimeAccessBackgroundLocationPermission()
                    }
                    Handler(Looper.getMainLooper()).post {
                        builder.show()
                    }

                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        showDialogToOpenSettingForAccessBackground()
                    }
                }
            }
        }
        else if (!shouldShowRequestPermissionRationale(activity, Manifest.permission.ACCESS_FINE_LOCATION))
            activity.lifecycleScope.launchWhenResumed {
                requestPermission?.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    )
                )
            }
            else showDialogToOpenSetting()
    }

    private fun showDialogToOpenSettingForAccessBackground() {
        Handler(Looper.getMainLooper()).post {
            val builder = AlertDialog.Builder(context)
            builder.setTitle(activity.getString(R.string.access_backgorund_dialog_title))
            builder.setMessage(R.string.background_location_access_message)
            builder.setPositiveButton(android.R.string.ok, null)
            builder.setOnDismissListener {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri: Uri = Uri.fromParts("package", context.packageName, null)
                intent.data = uri
                // This will take the user to a page where they have to click twice to drill down to grant the permission
                startSettingLocation?.launch(intent)
            }
            builder.show()
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    fun requestRuntimeAccessBackgroundLocationPermission() {
        Timber.e("requestRuntimeAccessBackgroundLocationPermission")
        isRequesting = true
        requestPermission?.launch(
            arrayOf(
                Manifest.permission.ACCESS_BACKGROUND_LOCATION,
            )
        )
    }


    private fun showDialogToOpenSetting() {
        Handler(Looper.getMainLooper()).post {
            val builder = AlertDialog.Builder(context)
            builder.setTitle(activity.getString(R.string.location_permission))
            builder.setMessage(activity.getString(R.string.open_setting_to_location_permission))
            builder.setPositiveButton(android.R.string.ok, null)
            builder.setOnDismissListener {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri: Uri = Uri.fromParts("package", context.packageName, null)
                intent.data = uri
                // This will take the user to a page where they have to click twice to drill down to grant the permission
                startSettingLocation?.launch(intent)
            }
            builder.show()
        }

    }

    fun isRequestingPermission() = isRequesting
}