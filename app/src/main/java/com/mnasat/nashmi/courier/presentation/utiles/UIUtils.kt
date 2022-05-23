package com.mnasat.nashmi.courier.presentation.utiles

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Base64
import android.util.LayoutDirection
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginWithPhoneActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.generalwebview.WebViewActivity
import com.mnasat.nashmi.courier.presentation.utiles.PermissionsUtils.checkCallPermissionInFragment
import com.mnasat.nashmi.courier.presentation.utiles.PermissionsUtils.hasCallPermission
import java.io.ByteArrayOutputStream
import java.util.*


fun enableFullScreen(activity: androidx.fragment.app.FragmentActivity?) {
    //show system UI
    activity!!.window?.setFlags(
        WindowManager.LayoutParams.FLAG_FULLSCREEN,
        WindowManager.LayoutParams.FLAG_FULLSCREEN
    )

    //show navigation bar
    activity.window!!.decorView.systemUiVisibility =
        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY


}


fun goToWhatsappIfNotInContacts(context: Context, phoneNumber: String?) {
    val url = "https://api.whatsapp.com/send?phone=$phoneNumber"
    val i = Intent(Intent.ACTION_VIEW)
    i.data = Uri.parse(url)
    context.startActivity(i)
}


fun restartToActivity(context: Context) {
    CourierLoginAndSignupActivity.start(context)
}


fun openWebViewActivity(url: String, titleRes: String, activity: Activity) {

    val intent = Intent(activity, WebViewActivity::class.java)
    intent.putExtra("URL", url)
    intent.putExtra("TITLE", titleRes)
    activity.startActivity(intent)
}

fun textColor(
    activeTxtView: TextView,
    dimmedTxtView: TextView,
    activity: Activity,
    @ColorRes activeColorId: Int,
    @ColorRes dimmedColorId: Int
) {
    activeTxtView.setTextColor(ContextCompat.getColor(activity, activeColorId))
    dimmedTxtView.setTextColor(ContextCompat.getColor(activity, dimmedColorId))
}

fun textColor(
    activeTxtView: RadioButton,
    dimmedTxtView: RadioButton,
    activity: Activity,
    @ColorRes activeColorId: Int,
    @ColorRes dimmedColorId: Int
) {
    activeTxtView.setTextColor(ContextCompat.getColor(activity, activeColorId))
    dimmedTxtView.setTextColor(ContextCompat.getColor(activity, dimmedColorId))
}


fun encodeToBase64(image: Bitmap, compressFormat: Bitmap.CompressFormat, quality: Int): String {
    val byteArrayOS = ByteArrayOutputStream()
    image.compress(compressFormat, quality, byteArrayOS)
    return Base64.encodeToString(byteArrayOS.toByteArray(), Base64.DEFAULT)
}


fun hideKeyboardFromFragment(context: Context, view: View) {
    val imm = context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(view.windowToken, 0)
}

fun doToast(context: Context, message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(context, message, duration).show()
}

fun doHandlerToast(context: Context, message: String) {
    val handler = Handler(Looper.getMainLooper())
    handler.post {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}

fun restartApp(activity: Activity) {
    val restartApp = Intent(activity, MainActivity::class.java)
    restartApp.flags = Intent.FLAG_ACTIVITY_NEW_TASK
    restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
    restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
    activity.finish()
    activity.startActivity(restartApp)
    activity.overridePendingTransition(0, 0)
}

fun makeCall(activity: Activity, phoneNumber: String) {

    if (hasCallPermission(activity)) {
        call(activity, phoneNumber)
    } else {
        return
    }
}


fun makeCallInFragment(activity: Activity, phoneNumber: String, fragment: Fragment) {

    if (checkCallPermissionInFragment(activity, fragment)) {
        call(activity, phoneNumber)
    } else {
        return
    }
}

fun call(activity: Activity, phoneNumber: String) {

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

fun setAppViewDirection(): Int {
    var layoutDirection = 0
    if (Locale.getDefault().language == "en") {
        layoutDirection = LayoutDirection.LTR
    } else {
        layoutDirection = LayoutDirection.RTL
    }
    return layoutDirection
}


fun startSettingsInstalledAppDetails(activity: Activity) {
    val intent = Intent()
    intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
    intent.addCategory(Intent.CATEGORY_DEFAULT)
    intent.data = Uri.parse("package:" + activity.packageName)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
    intent.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
    activity.startActivity(intent)
}

fun hideBankAccountNumber(number: String): String {
    if (number.isNullOrBlank())
        return ""

    var finalText = ""
    try {
        var hidden = ""
        for (i in 0 until (number.length - 4)) {
            hidden += "*"
        }
        finalText = hidden + number.takeLast(4)
    } catch (e: Exception) {
        finalText = ""
    }
    return finalText
}

fun getScreenHeight() = Resources.getSystem().displayMetrics.heightPixels