package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.dialogs.ui_state

import android.content.Context
import androidx.databinding.Bindable
import androidx.databinding.ObservableField
import base.shgardi.basestructure.BR
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.COUNTRY_CODE_EGYPT
import base.shgardi.basestructure.app_base.COUNTRY_CODE_SAUDI
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.presentation.authentication.AuthenticationValidator

class PhoneDialogUiState : BaseUiState() {
    var phoneNumber: String? = null
    var inputPhonePrefix: String = COUNTRY_CODE_SAUDI
    lateinit var context: Context
    val phoneNumberFormat = ObservableField<String>()

    @Bindable
    var enabledSubmit: Boolean = false

    fun onTextNumberChanged(s: CharSequence, start: Int, before: Int, count: Int) {
        phoneNumber = s.toString()
        if (s.isNotEmpty()) {
            validateNumber()
        }
    }

    private fun validateNumber() {
        if (AuthenticationValidator.validatePhoneNumber(
                if (inputPhonePrefix == COUNTRY_CODE_SAUDI) COUNTRY_CODE_SAUDI else COUNTRY_CODE_EGYPT,
                phoneNumber.toString()
            ).first.isNotValid()
        ) {
            phoneNumberFormat.set(context.getString(R.string.please_enter_a_valid_phone_number))
        } else
            phoneNumberFormat.set(null)
        updateEnableSubmit()
    }

    private fun updateEnableSubmit() {
        enabledSubmit = phoneNumberFormat.get() == null && !phoneNumber.isNullOrEmpty()
        notifyPropertyChanged(BR.enabledSubmit)
    }
}