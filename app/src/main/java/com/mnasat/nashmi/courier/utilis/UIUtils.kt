package com.mnasat.nashmi.courier.utilis

import android.app.Activity
import android.app.AlertDialog
import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.SpannableStringBuilder
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Base64
import android.util.LayoutDirection
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProviders
import com.appizona.yehiahd.fastsave.FastSave
import com.firebase.ui.auth.AuthUI
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.model.langauge.LanguageRequest
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingViewModel
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingsFragment
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.checkCallPermissionInFragment
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.hasCallPermission
import java.io.ByteArrayOutputStream
import java.util.*
import java.util.concurrent.TimeUnit


fun enableFullScreen(activity: androidx.fragment.app.FragmentActivity?) {
    //show system UI
    activity!!.window?.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN)

    //show navigation bar
    activity.window!!.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY


}


fun restartToActivity(context: Context) {
//    val mStartActivity = Intent(context, LoginActivity::class.java)
//    val mPendingIntentId = 123456
//    val mPendingIntent = PendingIntent.getActivity(context, mPendingIntentId, mStartActivity, PendingIntent.FLAG_CANCEL_CURRENT)
//    val mgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
//    mgr[AlarmManager.RTC, System.currentTimeMillis() + 100] = mPendingIntent
//    exitProcess(0)

    val intent = Intent(context, LoginActivity::class.java)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    context?.startActivity(intent)
}

fun disableFullScreen(activity: androidx.fragment.app.FragmentActivity?) {
    //hide system UI
    activity!!.window!!.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)

    //hide navigation bar
    activity.window!!.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY


}

fun openAccessNotification(activity: Activity) {
    // Initialize a new instance of
    val builder = AlertDialog.Builder(activity)

    // Set the alert dialog title
    builder.setTitle(activity.getString(R.string.app_name))

    // Display a message on alert dialog
    builder.setMessage(activity.getString(R.string.access_do_not_disturb))

    // Set a positive button and its click listener on alert dialog
    builder.setPositiveButton(activity.getString(R.string.confirm)) { dialog, which ->
        NotificationUtils.openNotificationsSettings(activity)
    }


    // Display a neutral button on alert dialog
    builder.setNeutralButton(activity.getString(R.string.cancel)) { dialog, _ ->
        dialog.dismiss()
    }

    // Finally, make the alert dialog using builder
    val dialog: AlertDialog = builder.create()

    // Display the alert dialog on app interface
    dialog.show()
}

fun disableDoNotDisturbMode(activity: Activity) {
    // Initialize a new instance of
    val builder = AlertDialog.Builder(activity)

    // Set the alert dialog title
    builder.setTitle(activity.getString(R.string.app_name))

    // Display a message on alert dialog
    builder.setMessage(activity.getString(R.string.disable_do_not_disturb))

    // Set a positive button and its click listener on alert dialog
    builder.setPositiveButton(activity.getString(R.string.confirm)) { dialog, which ->
        val am: AudioManager = activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.ringerMode = AudioManager.RINGER_MODE_NORMAL
    }


    // Display a neutral button on alert dialog
    builder.setNeutralButton(activity.getString(R.string.cancel)) { dialog, _ ->
        dialog.dismiss()
    }

    // Finally, make the alert dialog using builder
    val dialog: AlertDialog = builder.create()

    // Display the alert dialog on app interface
    dialog.show()
}


/*concatenate text view to in inject it with clickable links*/
fun customTextView(view: TextView, activity: Activity, remoteConfig: FirebaseRemoteConfig, driverTerms: String, driverPrivacy: String) {
    val spanTxt = SpannableStringBuilder("")
    val txt1 = SpannableStringBuilder(activity.getString(R.string.i_agree_to_the))
    val txt2 = SpannableStringBuilder(activity.getString(R.string.terms_and_conditions))
    val txt3 = SpannableStringBuilder(activity.getString(R.string.in_addition_to))
    val txt4 = SpannableStringBuilder(activity.getString(R.string.policy_of_privacy))

    spanTxt.append(txt1)
    spanTxt.append(" ")
    spanTxt.append(txt2)
    spanTxt.setSpan(object : ClickableSpan() {
        override fun onClick(widget: View) {
            openWebViewActivity(driverTerms, activity.getString(R.string.terms_and_conditions), activity)
            remoteConfig.fetch(cacheExpiration!!)
            remoteConfig.activateFetched()
        }
    }, spanTxt.length - txt2.length, spanTxt.length, 0)
    spanTxt.append(" ")
    spanTxt.append(txt3)
    spanTxt.append(" ")
    spanTxt.append(txt4)
    spanTxt.setSpan(object : ClickableSpan() {
        override fun onClick(widget: View) {
            openWebViewActivity(driverPrivacy, activity.getString(R.string.policy_of_privacy), activity)
            remoteConfig.fetch(cacheExpiration!!)
            remoteConfig.activateFetched()
        }
    }, spanTxt.length - txt4.length, spanTxt.length, 0)
    view.movementMethod = LinkMovementMethod.getInstance()
    view.setText(spanTxt, TextView.BufferType.SPANNABLE)
}

/*Use firebaseUI to Authenticate with phone*/
fun loginWithFirebaseUI(fragmentActivity: androidx.fragment.app.FragmentActivity) {

    //Choose authentication providers
    val providers = arrayListOf(
            AuthUI.IdpConfig.PhoneBuilder().build())

    // login by mobile number
    fragmentActivity.startActivityForResult(
            AuthUI.getInstance()
                    .createSignInIntentBuilder()
                    .setTheme(R.style.AppTheme)
                    .setIsSmartLockEnabled(!BuildConfig.DEBUG /* credentials */, true /* hints */)
                    .setAvailableProviders(providers)
                    .build(),
            RC_FIREBASE_SIGN_IN)

}


fun loginWithFirebase(fragmentActivity: androidx.fragment.app.FragmentActivity, phoneNumber: String, callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks) {

    Log.d("TestingFirebase ", "LoginWithFirebase Triggered")

    val bundle = Bundle()
    bundle.putString(FirebaseAnalytics.Param.METHOD, fragmentActivity.javaClass.name)
    bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, phoneNumber)
    bundle.putString(FirebaseAnalytics.Param.ORIGIN, fragmentActivity.packageName)
    bundle.putString(FirebaseAnalytics.Param.START_DATE, System.currentTimeMillis().toString())
    logEvent(fragmentActivity, "FireBaseVerify", bundle)

    Log.v("loginWithFirebase", "verifyPhoneNumber $phoneNumber")
    if (phoneNumber.isNotEmpty()) {
        PhoneAuthProvider.getInstance().verifyPhoneNumber(
                phoneNumber,      // Phone number to verify
                60,               // Timeout duration
                TimeUnit.SECONDS, // Unit of timeout
                fragmentActivity,             // Activity (for callback binding)
                callbacks)
    } else {
        Toast.makeText(fragmentActivity, fragmentActivity.getString(R.string.write_your_phone_number), Toast.LENGTH_LONG).show()
    }
}


fun changeLanguage(context: Context, language: String) {
    val locale = Locale(language)
    Locale.setDefault(locale)

    val config = context.resources.configuration
    config.setLocale(locale)
    context.createConfigurationContext(config)
    context.resources.updateConfiguration(config, context.resources.displayMetrics)
}


fun hideKeyboard(activity: Activity) {
    val inputManager = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    if (activity.currentFocus != null) {
        inputManager.hideSoftInputFromWindow(
                activity.currentFocus!!.windowToken,
                InputMethodManager.HIDE_NOT_ALWAYS
        )
    }
}

fun switchLanguage(activity: Activity?) {
    var langCode = ""

    //get current language of app
    when (activity!!.applicationContext.resources.getString(R.string.langauge_code)) {
        "ar" -> langCode = "en"
        "en" -> langCode = "ar"
    }


    //change language
    changeLanguage(context = activity.applicationContext, language = langCode)

    //recreate activity to display it with new selected language
    activity.recreate()
}

fun hideActionBar(supportActionBar: androidx.appcompat.app.ActionBar?) {
    supportActionBar?.hide()
}

fun openWebViewActivity(url: String, titleRes: String, activity: Activity) {

    val intent = Intent(activity, WebViewActivity::class.java)
    intent.putExtra("URL", url)
    intent.putExtra("TITLE", titleRes)
    activity.startActivity(intent)
}


fun openChangeLangDialog(activity: Activity, context: Context, fragment: androidx.fragment.app.Fragment) {
    //create BottomSheetDialog
    val view = activity.layoutInflater.inflate(R.layout.bottom_sheet_language, null)
    val dialog = BottomSheetDialog(activity)
    dialog.setContentView(view)

    var model: SettingViewModel? = null
    if (fragment is SettingsFragment) {
        model = ViewModelProviders.of(fragment).get(SettingViewModel::class.java)
    }



    model?.changeLanguageStatus?.observe(fragment, androidx.lifecycle.Observer {
        if (it == "Success") {
            changeAppLang(context)
            FCMManager.subscribeMainTopic()
            restartApp(activity)
        }
    })
    //init views using dialog.findViewById()
    val englishView = dialog.findViewById<View>(R.id.view_english)
    val tvEnglish = dialog.findViewById<TextView>(R.id.tvEnglish)
    val arabicView = dialog.findViewById<View>(R.id.view_arabic)
    val tvArabic = dialog.findViewById<TextView>(R.id.tvArabic)

    if (getAppLanguage() == "en-US") {
        textColor(tvEnglish!!, tvArabic!!, activity, R.color.yellow_orange, R.color.trolleygrey)

    } else {
        textColor(tvArabic!!, tvEnglish!!, activity, R.color.yellow_orange, R.color.trolleygrey)

    }
    //actions
    englishView!!.setOnClickListener {
        if (Locale.getDefault().language != "en") {
            model?.changeServerLanguage(LanguageRequest("en-US"))
            textColor(tvEnglish, tvArabic, activity, R.color.yellow_orange, R.color.trolleygrey)
            dialog.dismiss()
        } else {
            dialog.dismiss()
        }
    }
    arabicView!!.setOnClickListener {
        if (Locale.getDefault().language != "ar") {
            model?.changeServerLanguage(LanguageRequest("ar-SA"))
            textColor(tvArabic, tvEnglish, activity, R.color.yellow_orange, R.color.trolleygrey)
            dialog.dismiss()
        } else {
            dialog.dismiss()
        }
    }
    dialog.show()
}

fun textColor(activeTxtView: TextView, dimmedTxtView: TextView, activity: Activity, @ColorRes activeColorId: Int, @ColorRes dimmedColorId: Int) {
    activeTxtView.setTextColor(ContextCompat.getColor(activity, activeColorId))
    dimmedTxtView.setTextColor(ContextCompat.getColor(activity, dimmedColorId))
}

fun textColor(activeTxtView: RadioButton, dimmedTxtView: RadioButton, activity: Activity, @ColorRes activeColorId: Int, @ColorRes dimmedColorId: Int) {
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

fun hideKeyboardFromActivity(activity: Activity) {
    activity.window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
}

fun doToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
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

fun restartApp(activity: Application) {
    val restartApp = Intent(activity, LoginActivity::class.java)
    restartApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    restartApp.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
    restartApp.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
    FastSave.getInstance().clearSession()
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
        restartApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
    }
    activity.startActivity(restartApp)
}


fun makeCall(activity: Activity, phoneNumber: String?) {

    if (hasCallPermission(activity)) {
        val intent = Intent(Intent.ACTION_CALL)
        intent.data = Uri.parse("tel:$phoneNumber")
        activity.startActivity(intent)
    } else {
        return
    }
}

fun makeCallInFragment(activity: Activity, phoneNumber: String?, fragment: Fragment) {

    if (checkCallPermissionInFragment(activity, fragment)) {
        val intent = Intent(Intent.ACTION_CALL)
        intent.data = Uri.parse("tel:$phoneNumber")
        activity.startActivity(intent)
    } else {
        return
    }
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


fun disableBackButton(rootView: View, isDisable: Boolean, activity: Activity) {
    rootView.isFocusableInTouchMode = true
    rootView.requestFocus()
    rootView.setOnKeyListener(View.OnKeyListener { v, keyCode, event ->
        if (event.action == KeyEvent.ACTION_DOWN) {
            if (keyCode == KeyEvent.KEYCODE_BACK) {

                if (isDisable)
                    return@OnKeyListener isDisable
                else {
                    activity.onBackPressed()
                    return@OnKeyListener false
                }
            }
        }
        false
    })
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