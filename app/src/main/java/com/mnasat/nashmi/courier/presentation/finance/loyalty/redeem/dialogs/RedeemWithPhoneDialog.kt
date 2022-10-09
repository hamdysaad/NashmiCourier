package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.dialogs

import android.view.Gravity
import android.view.Window
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.app_base.COUNTRY_CODE_SAUDI
import base.shgardi.basestructure.base.authentication.login.dialog.SelectCountryCodeDialog
import base.shgardi.basestructure.presentation.authentication.verifyaccount.CountryUiState
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.RedeemWithPhoneDialogBinding
import com.mnasat.nashmi.courier.presentation.dialog.BaseDialog

class RedeemWithPhoneDialog : BaseDialog<RedeemWithPhoneDialogBinding>() {

    private val args: RedeemDialogArgs by navArgs()
    var selectedCountry  : String = COUNTRY_CODE_SAUDI


    override fun setUpViews() {
        binding.tvCountryCodeNumber.setOnClickListener {
            showCountrySelectedCountry()
        }
    }

    override fun getLayoutId(): Int = R.layout.redeem_with_phone_dialog

    override fun updateLayoutParams() {
        val params = dialog!!.window!!.attributes
        params.gravity = Gravity.BOTTOM
        dialog!!.window!!.attributes = params
        dialog!!.window!!.requestFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setCanceledOnTouchOutside(true)

    }

    override fun getTheme(): Int = R.style.PauseBottomDialog


    private  fun showCountrySelectedCountry(){

        SelectCountryCodeDialog().showDialogFragment(
            this.requireContext(),
            object : SelectCountryCodeDialog.CountryCodeListener {
                override fun onChooseKSA() {
                    selectedCountry = CountryUiState.createKSAObject().countryCode
                }

                override fun onChooseEG() {
                    selectedCountry = CountryUiState.createEGObject().countryCode
                }
            },
         ""
        )
    }

}