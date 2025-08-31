package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.dialogs

import android.view.Gravity
import android.view.Window
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import base.coreresource.BaseColors
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.RedeemWithPhoneDialogBinding
import com.mnasat.nashmi.courier.presentation.dialog.BaseDialog
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.dialogs.ui_state.PhoneDialogUiState
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.LoyaltyPointRedeemViewModel
import com.shgardi.auth.presentation.dialog.SelectCountryCodeDialog
import com.shgardi.basecore.custom_views.country_code.CountryUiState
import com.shgardi.basecore.presentation.extensions.navigateSafe
import com.shgardi.basecore.utils.COUNTRY_CODE_BAHRIN
import com.shgardi.basecore.utils.COUNTRY_CODE_EGYPT
import com.shgardi.basecore.utils.COUNTRY_CODE_SAUDI
import com.shgardi.basecore.utils.COUNTRY_CODE_UAE
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RedeemWithPhoneDialog : BaseDialog<RedeemWithPhoneDialogBinding>() {
    private val viewModel: LoyaltyPointRedeemViewModel by viewModels()
    private val args: RedeemWithPhoneDialogArgs by navArgs()
    var countryUiState: CountryUiState = CountryUiState.createKSAObject()
    lateinit var phoneDialogUiState: PhoneDialogUiState

    private val selectCountryCodeDialog = SelectCountryCodeDialog()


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
                        openRedeemFailureDialog(
                            it.message ?: getString(R.string.redeemed_point_failure)
                        )
                    }

                    else -> {}
                }
            }
        }

    }

    private fun openRedeemSuccessDialog() {
        navigateSafe(
            RedeemWithPhoneDialogDirections.actionRedeemWithPhoneDialogToRedeemDialog(
                Status.SUCCESS.ordinal,
                R.drawable.ic_success_redeem,
                getString(R.string.successfully),
                getString(R.string.redeemed_point_success_cashback),
                R.color.green
            )
        )
    }

    private fun openRedeemFailureDialog(msg: String) {
        navigateSafe(
            RedeemWithPhoneDialogDirections.actionRedeemWithPhoneDialogToRedeemDialog(
                Status.ERROR.ordinal,
                R.drawable.ic_error_redeem,
                getString(R.string.error),
                msg,
                BaseColors.red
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
        selectCountryCodeDialog.showDialog(
            requireActivity(),
            object : SelectCountryCodeDialog.CountryCodeListener {
                override fun onChooseCountry(dialogCountryUiState: CountryUiState) {
                    countryUiState = dialogCountryUiState
                    binding.countryUiState = dialogCountryUiState
                    when (countryUiState.countryCode) {
                        COUNTRY_CODE_EGYPT -> phoneDialogUiState.inputPhonePrefix =
                            binding.countryUiState?.countryCode
                                ?: COUNTRY_CODE_EGYPT

                        COUNTRY_CODE_SAUDI -> phoneDialogUiState.inputPhonePrefix =
                            binding.countryUiState?.countryCode
                                ?: COUNTRY_CODE_SAUDI

                        COUNTRY_CODE_BAHRIN -> phoneDialogUiState.inputPhonePrefix =
                            binding.countryUiState?.countryCode
                                ?: COUNTRY_CODE_EGYPT

                        COUNTRY_CODE_UAE -> phoneDialogUiState.inputPhonePrefix =
                            binding.countryUiState?.countryCode
                                ?: COUNTRY_CODE_UAE
                    }
                }
            },
            countryUiState
        )
    }

}