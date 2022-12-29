package base.shgardi.basestructure.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import base.shgardi.basestructure.app_base.PHONE_VERIFY
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.webviewActivity.WebViewActivity
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.PhoneAuthProvider
import timber.log.Timber
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

fun hideActionBar(supportActionBar: androidx.appcompat.app.ActionBar?) {
    supportActionBar?.hide()
}

fun openExternalBrowser(activity: Activity, url: String?) {
    val browserIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse(url)
    )
    activity.startActivity(browserIntent)
}


fun openWebViewActivity(url: String?, titleRes: String?, activity: Activity) {
    val intent = Intent(activity, WebViewActivity::class.java)
    intent.putExtra("URL", url)
    intent.putExtra("TITLE", titleRes)
    activity.startActivity(intent)

}

fun setPassVisib(et: EditText?, iv: ImageView?) {
    if (et?.text?.toString()?.isEmpty() == true)
        return

    if (et?.inputType == InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD) {
        et.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        iv?.setImageResource(R.drawable.ic_auth_eye_off)
    } else {
        et?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        iv?.setImageResource(R.drawable.ic_auth_eye)
    }
}

fun reLaunchApp(activity: Activity) {


    // Systems at 29/Q and later don't allow relaunch, but System.exit(0) on
    // all supported systems will relaunch ... but by killing the process, then
    // restarting the process with the back stack intact. We must make sure that
    // the launch activity is the only thing in the back stack before exiting.
//    val  pm = activity.packageManager;
//    val intent = pm.getLaunchIntentForPackage(activity.packageName);
//    activity.finishAffinity(); // Finishes all activities.
//    activity.startActivity(intent);    // Start the launch activity
    exitProcess(0);    // System finishes and automatically relaunches us.


    /* val mStartActivity = Intent(activity, SplashActivity::class.java)
     val mPendingIntentId = 123456
     val mPendingIntent = PendingIntent.getActivity(activity, mPendingIntentId, mStartActivity, PendingIntent.FLAG_CANCEL_CURRENT)
     val mgr = activity.getSystemService(Context.ALARM_SERVICE) as AlarmManager
     mgr[AlarmManager.RTC, System.currentTimeMillis() + 100] = mPendingIntent
     exitProcess(0)*/
}

fun doToast(context: Context, message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(context, message, duration).show()
}

fun Context.adjustFontScale() {
    if (resources.configuration.fontScale > 1.1f) {
        resources.configuration.fontScale = 1f
        val metrics = resources.displayMetrics
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        wm.defaultDisplay.getMetrics(metrics)
        metrics.scaledDensity = resources.configuration.fontScale * metrics.density
        resources.updateConfiguration(resources.configuration, metrics)
    }
}