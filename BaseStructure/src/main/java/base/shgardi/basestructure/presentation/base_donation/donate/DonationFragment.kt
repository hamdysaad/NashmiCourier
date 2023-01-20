package base.shgardi.basestructure.presentation.base_donation.donate


import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.FragmentDonateBinding
import base.shgardi.basestructure.online_payment.PaymentTypeEnum
import base.shgardi.basestructure.presentation.base_donation.donate.dialogs.OnlinePaymentSelectionDialog
import base.shgardi.basestructure.presentation.base_donation.donate.donate_ui_state.DonateUiState
import base.shgardi.basestructure.presentation.base_donation.donate.event_listener.DonateListener
import base.shgardi.basestructure.presentation.base_donation.donate.viewModels.DonateViewModel
import base.shgardi.basestructure.presentation.base_donation.ui_state.DonationPartnerUiState
import base.shgardi.basestructure.utils.to2DigitString
import base.shgardi.basestructure.wallet.WalletVM
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
open class DonationFragment : BackToolbarFragment<FragmentDonateBinding>(), DonateListener {
    private val donateUiState = DonateUiState(this)
    private val walletViewModel: WalletVM by viewModels()
    private var onlinePaymentSelectionDialog: OnlinePaymentSelectionDialog? = null
    private val donationViewModel: DonateViewModel by viewModels()

    private val donateArgs: DonationFragmentArgs by navArgs()
    private var donatePartnerUiState = DonationPartnerUiState()
    private var chargeWalletResult: ActivityResultLauncher<Intent>? = null

    override fun initUI(savedInstanceState: Bundle?) {
        donatePartnerUiState = donateArgs.donateState
        donateUiState.partnerUiState = donatePartnerUiState
        binding.donatePartnerUiState = donatePartnerUiState
        walletViewModel.updateWalletValue()
        initPayment()
        observeWalletValue()
        chargeWalletResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { walletViewModel.updateWalletValue() }
    }

    private fun observeWalletValue() {
        walletViewModel.onWalletValueRes.observe(viewLifecycleOwner) {
            hideDialogLoading()
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    //Save amount
                    hideDialogLoading()
                    donateUiState.walletValue = it.data?.response?.balance?.toDouble() ?: 0.0
                    binding.donateUiState = donateUiState
                }

                else -> showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
            }
        }


        lifecycleScope.launchWhenResumed {
            donationViewModel.donateWithOnlineFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        if (it.data == null)
                            showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                        else
                            (activity as AbstractDonationActivity).openTransaction(
                                it.data!!,
                                donatePartnerUiState.name
                            )
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                    }
                    Status.LOADING -> {
                        showDialogLoading()
                    }
                    else -> {}
                }
            }
        }


        lifecycleScope.launchWhenResumed {
            donationViewModel.donateWithWalletFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        showDonationSuccess()
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                    }
                    Status.LOADING -> {
                        showDialogLoading()
                    }
                    else -> {}
                }
            }
        }
    }

    override val layoutRes: Int
        get() = R.layout.fragment_donate

    override fun donate(isValid: Boolean) {
        if (donateUiState.paymentType.get() == PaymentTypeEnum.NWallet.value)
            donationViewModel.donate(
                donateUiState.paymentType.get()!!,
                donateUiState.donateValue.toFloat(),
                0,
                donatePartnerUiState.partnerId
                    ?: ""
            )
        else
            showOnlinePaymentSelectionPopup(donateUiState.donateValue)
    }

    override fun notValidAmount() {
        showErrorMsgDialog(
            String.format(
                getString(R.string.invalid_donate_amount_range),
                donateUiState.partnerUiState.minAmount,
                donateUiState.partnerUiState.maxAmount
            )
        )
    }

//    override fun navigateToWalletCharge() {
//
//        val activity = activity
//
//        if(activity is AbstractDonationActivity){
//            activity.navigateToChargeWallet()
//        }
//    }

    override fun navigateToWalletCharge() {
//        showErrorMsgDialog(String.format(getString(R.string.invalid_donate_amount)))
        findNavController().navigate(
            DonationFragmentDirections.actionDonationFragmentToWalletNotEnoughDialog(
                donateUiState.walletValue.to2DigitString(),
                donateUiState.donateValue.to2DigitString(),
                View.VISIBLE
            )
        )

        setFragmentResultListener("Result") { _: String, bundle: Bundle ->
            if (bundle.get("onTopUp") == "onTopUp") {
                val activity = activity
                if (activity is AbstractDonationActivity) {
                    lifecycleScope.launchWhenResumed {
                        activity.navigateToChargeWallet(chargeWalletResult)
                    }
                }

            }
        }

    }

    override fun clearRBFocus() {
        runBlocking {
            binding.rbDonation.clearCheck()
        }
    }

    override fun clearETFocus() {
        if (!binding.rbDonation.hasFocus())
            runBlocking {
                binding.inputAmount.editText?.clearFocus()
                binding.inputAmount.editText?.text = null
            }
    }

    private fun showOnlinePaymentSelectionPopup(amount: Double?) {
        activity?.let {
            onlinePaymentSelectionDialog?.showDialog(
                it, amount
                    ?: 0.0,
                false
            ) { methodType ->
                donateUiState.hyperPayMethodType = methodType?.value
                donationViewModel.donate(
                    donateUiState.paymentType.get()!!,
                    donateUiState.donateValue.toFloat(),
                    donateUiState.hyperPayMethodType!!,
                    donatePartnerUiState.partnerId
                        ?: ""
                )
            }
        }
    }

    private fun initPayment() {
        onlinePaymentSelectionDialog = OnlinePaymentSelectionDialog()
    }

    private fun showDonationSuccess() {
        findNavController().navigate(
            DonationFragmentDirections.actionDonationFragmentToDonateSuccessDialog(
                donatePartnerUiState.name
            )
        )
    }

    override val startIcon: Int
        get() = R.drawable.arrow_donate_back
    override val title: String
        get() = getString(R.string.donate_title)
    override val endIcon: Int?
        get() = null

    override fun onStartIconClick() {
        requireActivity().finish()
    }
}
