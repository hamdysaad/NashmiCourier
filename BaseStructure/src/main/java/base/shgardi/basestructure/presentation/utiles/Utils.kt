package base.shgardi.basestructure.presentation.utiles

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Context.CLIPBOARD_SERVICE
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.MessageResponse
import base.shgardi.basestructure.domain.entities.OtherSideLocation
import base.shgardi.basestructure.utils.PermissionsUtils.checkCallPermissionInFragment
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import org.apache.commons.compress.archivers.sevenz.CLI
import timber.log.Timber


object Utils {

    @SuppressLint("CheckResult")
    fun loadImage(context: Context, url: String, defaultImage: Int?, imageView: ImageView?) {
        val requestOptions = RequestOptions()
        defaultImage?.let { requestOptions.placeholder(it) }
        defaultImage?.let { requestOptions.error(it) }
        imageView?.let {
            Glide.with(context).setDefaultRequestOptions(requestOptions)
                .load(url).into(it)
        }

    }


    fun makeCall(
        activity: Context,
        phoneNumber: String,
        requestPermissionLauncher: ActivityResultLauncher<String>? = null
    ) {

        if (checkCallPermissionInFragment(activity, requestPermissionLauncher)) {
            call(activity, phoneNumber)
        } else {
            return
        }
    }


    fun call(activity: Context, phoneNumber: String) {

        val intent = Intent(Intent.ACTION_CALL)
        intent.data = Uri.parse("tel:$phoneNumber")

        if (ActivityCompat.checkSelfPermission(
                activity,
                Manifest.permission.CALL_PHONE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        activity.startActivity(intent)

    }

    fun openGoogleMap(context: Context, location: OtherSideLocation) {
        try {
            Timber.e("location$location")
            val uri =
                "http://maps.google.com/maps?q=" + location.latitude.toFloat() + "," + location.longitude!!.toFloat() + "(" + "" + ")&iwloc=A&hl=es"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
            context.startActivity(intent)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
            Timber.e("openMAp Exc ${e.message} ")
            e.printStackTrace()
        }
    }

    fun Context.copyText(str: String) {
        val clipboardManager = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText("label", str)
        clipboardManager.setPrimaryClip(clipData)
        Toast.makeText(this, getString(R.string.number_is_copied), Toast.LENGTH_LONG).show()
    }
}