package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.dialogs

import android.view.Gravity
import android.view.Window
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.app_base.COUNTRY_CODE_EGYPT
import base.shgardi.basestructure.app_base.COUNTRY_CODE_SAUDI
import base.shgardi.basestructure.base.authentication.login.dialog.SelectCountryCodeDialog
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.presentation.authentication.verifyaccount.CountryUiState
import base.shgardi.basestructure.utils.navigateSafe
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.RedeemWithPhoneDialogBinding
import com.mnasat.nashmi.courier.presentation.dialog.BaseDialog
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.dialogs.ui_state.PhoneDialogUiState
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.LoyaltyPointRedeemViewModel
import com.mnasat.nashmi.courier.presentation.utiles.REDEEM_DIALOG_SUCCESS
import com.mnasat.nashmi.courier.presentation.utiles.showErrorToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RedeemWithPhoneDialog : BaseDialog<RedeemWithPhoneDialogBinding>() {
    private val viewModel: LoyaltyPointRedeemViewModel by viewModels()
    private val args: RedeemWithPhoneDialogArgs by navArgs()
    var countryUiState: CountryUiState = CountryUiState.createKSAObject()
    lateinit var phoneDialogUiState: PhoneDialogUiState
    override fun setUpViews() {
        phoneDialogUiState = PhoneDialogUiState()
        phoneDialogUiState.context = requireContext()
        binding.dialogUiState = phoneDialogUiState
        binding.countryUiState = countryUiState

        binding.tvCountryCodeNumber.setOnClickListener {
            showCountrySelectedCountry()
        }

        binding.close.setOnClickListener {
            dismiss()
        }
        binding.confirm.setOnClickListener {
            viewModel.redeemPoints(
                args.segmentId,
                countryUiState.countryCode.plus(phoneDialogUiState.phoneNumber)
            )
        }
    }

    override fun setupObserver() {
        lifecycleScope.launchWhenResumed {
            viewModel.redeemFlowState.collect {
                when (it.status) {
                    Status.LOADING -> showDialogLoading()
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        openRedeemSuccessDialog()
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        openRedeemFailureDialog()
                    }
                    else -> {}
                }
            }
        }

    }

    private fun openRedeemSuccessDialog() {
        navigateSafe(
            RedeemWithPhoneDialogDirections.actionRedeemWithPhoneDialogToRedeemDialog(
                type = Status.SUCCESS.ordinal,
                icon = R.drawable.ic_success_redeem,
                title = getString(R.string.successfully),
                body = getString(R.string.redeemed_point_success_cashback),
                titleColor = R.color.green
            )
        )
    }

    private fun openRedeemFailureDialog() {
        navigateSafe(
            RedeemWithPhoneDialogDirections.actionRedeemWithPhoneDialogToRedeemDialog(
                type = Status.ERROR.ordinal,
                icon = R.drawable.ic_error_redeem,
                title = getString(R.string.error),
                body = getString(R.string.redeemed_point_failure_cashback),
                titleColor = R.color.red
            )
        )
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


    private fun showCountrySelectedCountry() {

        SelectCountryCodeDialog().showDialogFragment(
            this.requireContext(),
            object : SelectCountryCodeDialog.CountryCodeListener {
                override fun onChooseKSA() {
                    countryUiState = CountryUiState.createKSAObject()
                    binding.countryUiState = countryUiState
                    phoneDialogUiState.inputPhonePrefix = binding.countryUiState?.countryCode
                        ?: COUNTRY_CODE_SAUDI
                }

                override fun onChooseEG() {
                    countryUiState = CountryUiState.createEGObject()
                    binding.countryUiState = countryUiState
                    phoneDialogUiState.inputPhonePrefix = binding.countryUiState?.countryCode
                        ?: COUNTRY_CODE_EGYPT
                }
            },
            countryUiState.countryCode
        )
    }

}