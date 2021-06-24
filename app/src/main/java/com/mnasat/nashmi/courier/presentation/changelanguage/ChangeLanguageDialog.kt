package com.mnasat.nashmi.courier.presentation.changelanguage

import android.app.Activity
import android.app.Dialog
import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.*
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.domain.models.requests.LanguageRequest
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.settings.SettingsFragment
import com.mnasat.nashmi.courier.presentation.utiles.*
import java.util.*

/**
 * Created by Shehab on 10/03/2018.
 */

class ChangeLanguageDialog : View.OnClickListener {

    internal var context: Context? = null
    var dialog: Dialog? = null
    var ivClose: ImageView? = null
    var radioGroup: RadioGroup? = null
    var rbEnglish: RadioButton? = null
    var rbArabic: RadioButton? = null


    fun showDialog(activity: Activity, fragment: androidx.fragment.app.Fragment) {
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false);
        dialog?.setContentView(R.layout.change_language_dialog)

        radioGroup = dialog?.findViewById(R.id.radioGroup)
        rbArabic = dialog?.findViewById(R.id.rbArabic)
        rbEnglish = dialog?.findViewById(R.id.rbEnglish)
        ivClose = dialog?.findViewById(R.id.ivClose)

        if (getAppLanguage() == "en-US") {
            rbEnglish?.isChecked = true
            textColor(rbEnglish!!, rbArabic!!, activity, R.color.yellow_orange, R.color.trolleygrey)
        } else {
            rbArabic?.isChecked = true
            textColor(rbArabic!!, rbEnglish!!, activity, R.color.yellow_orange, R.color.trolleygrey)
        }


        var settingViewModel: SettingViewModel? = null
        if (fragment is SettingsFragment) {
            settingViewModel = ViewModelProviders.of(fragment).get(SettingViewModel::class.java)
        }

        settingViewModel?.changeLanguageLiveData?.observe(fragment, {
            when (it.status) {
                Status.SUCCESS -> {
                    dialog?.dismiss()
                    changeAppLang(activity)
                    FCMManager.subscribeMainTopic()
                    restartApp(activity)
                }
                Status.ERROR -> {
                    doToast(activity,context?.getText(R.string.anErrorOccured).toString(),Toast.LENGTH_SHORT)
                }
                else->{
                    // TODO: 6/23/2021  add loading
                }
            }

        })


        ivClose?.setOnClickListener(this)

        radioGroup?.setOnCheckedChangeListener { group, checkedId ->

            if (NetworkingUtils.isNetworkConnected) {
                if (rbEnglish!!.isChecked) {
                    when {
                        Locale.getDefault().language != "en" -> {
                            settingViewModel?.changeServerLanguage(LanguageRequest("en-US"))
                            textColor(rbEnglish!!, rbArabic!!, activity, R.color.yellow_orange, R.color.trolleygrey)
                        }
                        else -> dialog?.dismiss()
                    }
                } else {
                    when {
                        Locale.getDefault().language != "ar" -> {
                            settingViewModel?.changeServerLanguage(LanguageRequest("ar-SA"))
                            textColor(rbArabic!!, rbEnglish!!, activity, R.color.yellow_orange, R.color.trolleygrey)
                        }
                        else -> dialog?.dismiss()
                    }
                }
            }else
                Toast.makeText(activity, activity.getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }

        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog?.show()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.ivClose -> {
                dialog?.dismiss()
            }
        }
    }
}


