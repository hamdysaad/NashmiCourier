package com.mnasat.nashmi.courier.presentation.utiles

import android.Manifest
import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.InputType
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
import android.widget.*
import androidx.annotation.ColorRes
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProviders
import base.shgardi.basestructure.data_layer.Status
import com.appizona.yehiahd.fastsave.FastSave
import com.firebase.ui.auth.AuthUI
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginWithPhoneActivity
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.domain.models.requests.LanguageRequest
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.generalwebview.WebViewActivity
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.settings.SettingsFragment
import com.mnasat.nashmi.courier.presentation.utiles.PermissionsUtils.checkCallPermissionInFragment
import com.mnasat.nashmi.courier.presentation.utiles.PermissionsUtils.hasCallPermission
import com.mnasat.nashmi.courier.presentation.utiles.state.ResourceState
import java.io.ByteArrayOutputStream
import java.util.*
import java.util.concurrent.TimeUnit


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

fun goToWhatsapp(context: Context, number: String, text: String) {
    try {
        val uri = Uri.parse("smsto:$number")
        val i = Intent(Intent.ACTION_SENDTO, uri)
        i.putExtra("sms_body", text)
        i.setPackage("com.whatsapp")
        context.startActivity(i)
    } catch (e: Exception) {
        doToast(context, "Whatsapp not installed")
    }

}

fun goToWhatsappIfNotInContacts(context: Context, phoneNumber: String?) {
    val url = "https://api.whatsapp.com/send?phone=$phoneNumber"
    val i = Intent(Intent.ACTION_VIEW)
    i.data = Uri.parse(url)
    context.startActivity(i)
//    try {
//        val i = Intent(Intent.ACTION_SEND)
//        i.setType("text/plain")
//        i.putExtra(Intent.EXTRA_TEXT, text)
//        i.putExtra("jid", number + "@s.whatsapp.net")
//        i.setPackage("com.whatsapp")
//        context.startActivity(i)
//
//    } catch (e: Exception) {
//        doToast(context, "Whatsapp not installed")
//    }
}


fun restartToActivity(context: Context) {
//    val mStartActivity = Intent(context, LoginActivity::class.java)
//    val mPendingIntentId = 123456
//    val mPendingIntent = PendingIntent.getActivity(context, mPendingIntentId, mStartActivity, PendingIntent.FLAG_CANCEL_CURRENT)
//    val mgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
//    mgr[AlarmManager.RTC, System.currentTimeMillis() + 100] = mPendingIntent
//    exitProcess(0)

    val intent = Intent(context, CourierLoginWithPhoneActivity::class.java)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    context.startActivity(intent)
}

fun disableFullScreen(activity: androidx.fragment.app.FragmentActivity?) {
    //hide system UI
    activity!!.window!!.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)

    //hide navigation bar
    activity.window!!.decorView.systemUiVisibility =
        View.SYSTEM_UI_FLAG_VISIBLE or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY


}


/*concatenate text view to in inject it with clickable links*/
fun customTextView(
    view: TextView,
    activity: Activity,
    remoteConfig: FirebaseRemoteConfig,
    driverTerms: String,
    driverPrivacy: String
) {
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
            openWebViewActivity(
                driverTerms,
                activity.getString(R.string.terms_and_conditions),
                activity
            )
            remoteConfig.fetch(cacheExpiration!!)
            remoteConfig.activate()
        }
    }, spanTxt.length - txt2.length, spanTxt.length, 0)
    spanTxt.append(" ")
    spanTxt.append(txt3)
    spanTxt.append(" ")
    spanTxt.append(txt4)
    spanTxt.setSpan(object : ClickableSpan() {
        override fun onClick(widget: View) {
            openWebViewActivity(
                driverPrivacy,
                activity.getString(R.string.policy_of_privacy),
                activity
            )
            remoteConfig.fetch(cacheExpiration!!)
            remoteConfig.activate()
        }
    }, spanTxt.length - txt4.length, spanTxt.length, 0)
    view.movementMethod = LinkMovementMethod.getInstance()
    view.setText(spanTxt, TextView.BufferType.SPANNABLE)
}

/*Use firebaseUI to Authenticate with phone*/
fun loginWithFirebaseUI(fragmentActivity: androidx.fragment.app.FragmentActivity) {

    //Choose authentication providers
    val providers = arrayListOf(
        AuthUI.IdpConfig.PhoneBuilder().build()
    )

    // login by mobile number
    fragmentActivity.startActivityForResult(
        AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setTheme(R.style.AppTheme)
            .setIsSmartLockEnabled(!BuildConfig.DEBUG /* credentials */, true /* hints */)
            .setAvailableProviders(providers)
            .build(),
        RC_FIREBASE_SIGN_IN
    )

}


fun loginWithFirebase(
    fragmentActivity: androidx.fragment.app.FragmentActivity,
    phoneNumber: String,
    callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks
) {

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
            callbacks
        )
    } else {
        Toast.makeText(
            fragmentActivity,
            fragmentActivity.getString(R.string.write_your_phone_number),
            Toast.LENGTH_LONG
        ).show()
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


fun openChangeLangDialog(
    activity: Activity,
    context: Context,
    fragment: androidx.fragment.app.Fragment
) {
    //create BottomSheetDialog
    val view = activity.layoutInflater.inflate(R.layout.bottom_sheet_language, null)
    val dialog = BottomSheetDialog(activity)
    dialog.setContentView(view)

    var settingViewModel: SettingViewModel? = null
    if (fragment is SettingsFragment) {
        settingViewModel = ViewModelProviders.of(fragment).get(SettingViewModel::class.java)
    }


    settingViewModel?.changeLanguageLiveData?.observe(fragment, {
        when (it.status) {
            Status.SUCCESS -> {
                changeAppLang(context)
                FCMManager.subscribeMainTopic()
                restartApp(activity)
            }
            Status.ERROR -> {
            }
            else -> {
                // TODO: 6/23/2021  add loading
            }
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
            settingViewModel?.changeServerLanguage(LanguageRequest("en-US"))
            textColor(tvEnglish, tvArabic, activity, R.color.yellow_orange, R.color.trolleygrey)
            dialog.dismiss()
        } else {
            dialog.dismiss()
        }
    }
    arabicView!!.setOnClickListener {
        if (Locale.getDefault().language != "ar") {
            settingViewModel?.changeServerLanguage(LanguageRequest("ar-SA"))
            textColor(tvArabic, tvEnglish, activity, R.color.yellow_orange, R.color.trolleygrey)
            dialog.dismiss()
        } else {
            dialog.dismiss()
        }
    }
    dialog.show()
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

fun hideKeyboardFromActivity(activity: Activity) {
    activity.window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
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

fun restartApp(activity: Application) {
    val restartApp = Intent(activity, CourierLoginWithPhoneActivity::class.java)
    restartApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    restartApp.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
    restartApp.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
    FastSave.getInstance().clearSession()
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
        restartApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
    }
    activity.startActivity(restartApp)
}


fun makeCall(activity: Activity, phoneNumber: String) {

    if (hasCallPermission(activity)) {
        call(activity, phoneNumber)
    } else {
        return
    }
}


private fun startSupportTelegram(activity: Activity) {
    try {
        val telegramIntent = Intent(Intent.ACTION_VIEW)
        telegramIntent.data = Uri.parse("http://telegram.me/shgardibot")
        activity.startActivity(telegramIntent)
    } catch (e: java.lang.Exception) {
        // show error message
        showErrorToast(activity, activity.getString(R.string.cantOpenTelegram))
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

fun setPassVisib(et: EditText?, iv: ImageView?) {
    if (et?.text?.toString()?.isNullOrEmpty() == true)
        return

    if (et?.inputType == InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD) {
        et.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        iv?.setImageResource(R.drawable.ic_auth_eye_off)
    } else {
        et?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        iv?.setImageResource(R.drawable.ic_auth_eye)
    }
}