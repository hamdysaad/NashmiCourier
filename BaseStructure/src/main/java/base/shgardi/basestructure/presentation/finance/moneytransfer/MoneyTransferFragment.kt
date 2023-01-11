package base.shgardi.basestructure.presentation.finance.moneytransfer

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.COUNTRY_CODE_EGYPT
import base.shgardi.basestructure.app_base.COUNTRY_CODE_SAUDI
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import base.shgardi.basestructure.base.authentication.login.dialog.SelectCountryCodeDialog
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data.service.response.WalletTransferRequest
import base.shgardi.basestructure.databinding.FragmentMoneyTransferBinding
import base.shgardi.basestructure.presentation.authentication.changephonenumber.changephonenumber.ChangePhoneNumberViewModel
import base.shgardi.basestructure.presentation.authentication.verifyaccount.CountryUiState
import base.shgardi.basestructure.presentation.finance.moneytransfer.listeners.MoneyTransferListener
import base.shgardi.basestructure.utils.navigateSafe
import base.shgardi.basestructure.utils.removeZeroFromStart
import base.shgardi.basestructure.wallet.MoneyTransferViewModel
import base.shgardi.basestructure.wallet.charge_wallet.ChargeWalletListener
import base.shgardi.basestructure.wallet.charge_wallet.adapters.ChargeAmountAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MoneyTransferFragment : BackToolbarFragment<FragmentMoneyTransferBinding>(),
    ChargeWalletListener, MoneyTransferListener {

    private val chargeAmountAdapter = ChargeAmountAdapter(this)
    val arguments: MoneyTransferFragmentArgs by navArgs()
    private val moneyTransferViewModel by viewModels<MoneyTransferViewModel>()
    private val viewModel by viewModels<ChangePhoneNumberViewModel>()

    override fun initUI(savedInstanceState: Bundle?) {
        getCurrentPhoneNumber()
        binding.eventListener = this
        val moneyTransferConfig = arguments.moneyTransferConfig
        moneyTransferViewModel.moneyTransferUiState.updateFromArguments(moneyTransferConfig)
        moneyTransferViewModel.moneyTransferUiState.context = requireContext()
        moneyTransferViewModel.moneyTransferUiState.listener = this
        binding.uiState = moneyTransferViewModel.moneyTransferUiState
        binding.countryUiState =
            if (moneyTransferViewModel.moneyTransferUiState.inputPhonePrefix == COUNTRY_CODE_SAUDI) CountryUiState.createKSAObject() else CountryUiState.createEGObject()
        updateAdapter(
            moneyTransferViewModel.moneyTransferUiState.minAmount,
            moneyTransferViewModel.moneyTransferUiState.maxAmount
        )
    }

    private fun updateAdapter(minAmountToCharge: Float, maxAmountToCharge: Float) {
        var amountList: MutableList<Int> = mutableListOf(25, 50, 100, 150, 250, 500)
        if (minAmountToCharge > 0f && maxAmountToCharge > 0f)
            amountList =
                amountList.filter {
                    it >= minAmountToCharge && it <= maxAmountToCharge
                }.toMutableList()

        chargeAmountAdapter.lastSelectedPosition =
            amountList.indexOf(moneyTransferViewModel.moneyTransferUiState.transferAmount.toInt()) // to make first item unselected
        chargeAmountAdapter.differ.submitList(amountList)
        binding.rcAmounts.adapter = chargeAmountAdapter

    }

    private fun getCurrentPhoneNumber() {
        viewModel.getCurrentUserPhoneNumber(
            onSuccess = {
                hideDialogLoading()
//                    moneyTransferViewModel.moneyTransferUiState.inputPhonePrefix = it.second.countryCode
                moneyTransferViewModel.moneyTransferUiState.userPhoneNumber = it.first
                Log.e(
                    "getCurrentPhoneNumber",
                    "getCurrentPhoneNumber: " + it.second.countryCode + " " + it.first
                )
            },
            onError = {
                //Must never happen
                hideDialogLoading()
                toast(it ?: getString(R.string.anErrorOccured))
                requireActivity().finish()
            }
        )
    }

    override val title: String
        get() = getString(R.string.transfer)


    override val layoutRes: Int
        get() = R.layout.fragment_money_transfer

    override fun clearRBFocus(amount: Float) {
        if (amount != 0F) {
            chargeAmountAdapter.clearCheck()
        }
        if (binding.amountET.isFocused)
            moneyTransferViewModel.moneyTransferUiState.updateWarningText(amount)
    }

    override fun clearETFocus() {
        binding.amountET.clearFocus()
        binding.amountET.text = null
    }

    override fun updateSelectValue(amount: Float) {
        clearETFocus()
        moneyTransferViewModel.moneyTransferUiState.updateWarningText(amount)
    }

    override fun navigateToEmailVerify() {

        navigateSafe(
            MoneyTransferFragmentDirections.actionEmailVerify(
                WalletTransferRequest(
                    phoneNumber = moneyTransferViewModel.moneyTransferUiState.inputPhonePrefix.plus(
                        moneyTransferViewModel.moneyTransferUiState.phoneNumber?.removeZeroFromStart()
                    ),
                    amount = moneyTransferViewModel.moneyTransferUiState.transferAmount,
                    toUserType = UserType.USER.typeId
                )
            )
        )
    }

    override fun selectCountry() {
        SelectCountryCodeDialog().showDialogFragment(
            this.requireContext(),
            object : SelectCountryCodeDialog.CountryCodeListener {
                override fun onChooseKSA() {
                    binding.countryUiState = CountryUiState.createKSAObject()
                    moneyTransferViewModel.moneyTransferUiState.inputPhonePrefix =
                        binding.countryUiState?.countryCode
                            ?: COUNTRY_CODE_SAUDI
                    binding.editPhoneNumber.text = null
                    binding.editPhoneNumberConfirm.text = null

                }

                override fun onChooseEG() {
                    binding.countryUiState = CountryUiState.createEGObject()
                    moneyTransferViewModel.moneyTransferUiState.inputPhonePrefix =
                        binding.countryUiState?.countryCode
                            ?: COUNTRY_CODE_EGYPT
                    binding.editPhoneNumber.text = null
                    binding.editPhoneNumberConfirm.text = null

                }
            },
            moneyTransferViewModel.moneyTransferUiState.inputPhonePrefix
        )
    }
}