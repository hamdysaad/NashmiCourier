package com.mnasat.nashmi.courier.presentation.base

import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import base.shgardi.basestructure.base.authentication.login.base.AbstractBaseLoginActivity
import base.shgardi.basestructure.localization.LocaleHelper

abstract class CourierBaseLoginActivity() : AbstractBaseLoginActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        LocaleHelper.onAttach(this)

        super.onCreate(savedInstanceState)
    }

}