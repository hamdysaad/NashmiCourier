package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.fragment.app.Fragment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.model.langauge.LanguageRequest
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingViewModel
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingsFragment
import com.mnasat.nashmi.courier.utilis.changeAppLang
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import com.mnasat.nashmi.courier.utilis.restartApp
import com.mnasat.nashmi.courier.utilis.textColor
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


        var model: SettingViewModel? = null
        if (fragment is SettingsFragment) {
            model = ViewModelProviders.of(fragment).get(SettingViewModel::class.java)
        }

        model?.changeLanguageStatus?.observe(fragment, androidx.lifecycle.Observer {
            if (it == "Success") {
                changeAppLang(activity)
                FCMManager.subscribeMainTopic()
                restartApp(activity)
                dialog?.dismiss()
            }
        })

        ivClose?.setOnClickListener(this)

        radioGroup?.setOnCheckedChangeListener { group, checkedId ->

            if (rbEnglish!!.isChecked) {
                when {
                    Locale.getDefault().language != "en" -> {
                        model?.changeServerLanguage(LanguageRequest("en-US"))
                        textColor(rbEnglish!!, rbArabic!!, activity, R.color.yellow_orange, R.color.trolleygrey)
                    }
                    else -> dialog?.dismiss()
                }
            } else {
                when {
                    Locale.getDefault().language != "ar" -> {
                        model?.changeServerLanguage(LanguageRequest("ar-EG"))
                        textColor(rbArabic!!, rbEnglish!!, activity, R.color.yellow_orange, R.color.trolleygrey)
                    }
                    else -> dialog?.dismiss()
                }
            }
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


