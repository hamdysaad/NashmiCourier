package com.mnasat.nashmi.courier.ui.fragment.wallet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.userClaimRequest.UserClaimRequest
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.main.SharedViewModel
import com.mnasat.nashmi.courier.ui.dialogs.BottomDialogConfirmationDialog
import com.mnasat.nashmi.courier.ui.dialogs.CLAIM_FAILED
import com.mnasat.nashmi.courier.ui.dialogs.CLAIM_SUCCESS
import com.mnasat.nashmi.courier.ui.dialogs.ClaimResponseDialog
import com.mnasat.nashmi.courier.ui.fragment.wallet.confirmTransaction.ClaimType
import com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory.WalletViewModel
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.PrefsUtils
import com.mnasat.nashmi.courier.utilis.doToast
import com.mnasat.nashmi.courier.utilis.updateWalletValue
import kotlinx.android.synthetic.main.fragment_stc_transfer.*
import kotlinx.android.synthetic.main.fragment_stc_transfer.view.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class StcFragment : BaseFragment() {

    val claimResponseDialog = ClaimResponseDialog()
    val mainActivityViewModel by viewModel<MainActivityViewModel>()
    private val walletViewModel by viewModel<WalletViewModel>()
    private lateinit var rootview: View
    lateinit var request: UserClaimRequest
    var showDialog = false
    var phoneNumber = ""
    var comfirmPhoneNumber = ""
    val sharedViewModel by viewModel<SharedViewModel>()

    private var walletValue: Double = 0.0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootview = inflater.inflate(R.layout.fragment_stc_transfer, container, false)
        MainActivity.instance?.showOrHideToolbar(false)
        return rootview
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        getWalletValue()
        observeClaimResponse()
//        rootview.etPhoneNumberStc.setText(PrefsUtils.getUserInfo(requireContext()).phoneNumber)

        btnTransferStc.setOnClickListener {
            if (validate()) {


                activity?.let { activity ->
                    btnTransferStc.isEnabled = false
                    BottomDialogConfirmationDialog.showDialog(
                            activity = activity,
                            icon = R.drawable.ic_stc,
                            title = activity.getString(R.string.withdraw_confirmation_title),
                            description = String.format(activity.getString(R.string.withdraw_confirmation_desc), rootview.etAmountStc.text.toString(), rootview.etPhoneNumberStc.text.toString()),
                            onYesClickCallback = {
                                GlobalScope.launch(Dispatchers.Main) {
                                    walletViewModel.claimMoney(request)
                                }
                            },
                            onNoClickCallback = {
                                btnTransferStc.isEnabled = true
                            }
                    )
                }
            }
        }
    }

    private fun initView() {
        etPhoneNumberStc?.setText(PrefsUtils.getUserInfo(requireContext()).phoneNumber)
    }

    private fun getWalletValue() {
        mainActivityViewModel.getBalance()
        mainActivityViewModel.balanceResponseLiveData.observe(viewLifecycleOwner, Observer {
            updateWalletValue(it.response.balance)
            walletValue = it.response.balance
            tv_wallet_value_wallet_stc.text = walletValue.toString()
        })
    }

    private fun observeClaimResponse() {
        walletViewModel.claimResponse.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            showDialog = true
            btnTransferStc.isEnabled = true

            getDriverBalance()
            navigateToWallet()
        })
        walletViewModel.claimError.observe(viewLifecycleOwner, Observer {
            claimResponseDialog.showDialog(activity = activity, amount = null, remaining = null, type = CLAIM_FAILED, errorString = it
                    ?: context?.getString(R.string.incorrect_phone_number))
            btnTransferStc.isEnabled = true

        })
    }


    private fun validate(): Boolean {

        if (walletValue <= 0.0) {
            doToast(requireContext(), getString(R.string.not_enough_balance))
            return false
        }

        if (rootview.etPhoneNumberStc.text.isEmpty()) {
            rootview.etPhoneNumberStc.error = getString(R.string.please_enter_valid_phone_number)
            return false
        }
        if (!rootview.etPhoneNumberStc.text.toString()
                        .matches(Regex("^(009665|9665|\\+9665|05|5)(5|0|3|6|4|9|1|8|7)([0-9]{7})\$"))) {
            rootview.etPhoneNumberStc.error = getString(R.string.please_enter_valid_phone_number)
            return false
        }

        if (rootview.etConfirmPhoneNumberStc.text.isEmpty()) {
            rootview.etConfirmPhoneNumberStc.error = getString(R.string.please_enter_valid_phone_number)
            return false
        }

        if ((rootview.etConfirmPhoneNumberStc.text.toString() != rootview.etPhoneNumberStc.text.toString())) {
            rootview.etConfirmPhoneNumberStc.error = getString(R.string.phone_number_not_match)
            return false
        }

        if (rootview.etAmountStc.text.isEmpty()) {
            rootview.etAmountStc.error = getString(R.string.please_insert_the_amount_to_be_transferred)
            return false
        }
        try {
            if (Integer.parseInt(rootview.etAmountStc.text.toString()) == 0) {
                rootview.etAmountStc.error = getString(R.string.please_insert_the_amount_to_be_transferred)
                return false
            }
            if (Integer.parseInt(etAmountStc.text.toString()) > 2000) {
                doToast(requireContext(), getString(R.string.max_value_for_transaction))
                return false
            }
            if (Integer.parseInt(etAmountStc.text.toString()) > walletValue) {
                doToast(requireContext(), getString(R.string.not_enough_balance))
                rootview.etAmountStc.error = getString(R.string.amount_cannot_be_greater_than) + " " + walletValue
                return false
            }
        } catch (e: Exception) {
            return false
        }


        request = UserClaimRequest(amount = Integer.parseInt(rootview.etAmountStc.text.toString()), claimType = ClaimType.STCPay.value, mobileNumber = rootview.etConfirmPhoneNumberStc.text.toString())
        return true


    }

    private fun navigateToWallet() {
        (activity as MainActivity).navController!!.popBackStack()
        (activity as MainActivity).navController!!.navigate(R.id.walletFragment)
    }

    private fun getDriverBalance() {
        if (NetworkingUtils.isNetworkConnected) {
            mainActivityViewModel.getBalance()
            mainActivityViewModel.balanceResponseLiveData.observe(viewLifecycleOwner, Observer {
                if (it.response != null) {
                    updateWalletValue(it.response.balance)
                    rootview.tv_wallet_value_wallet_stc.text = it.response.balance.toString()
                    walletValue = it.response.balance
                }

                try {
                    if (showDialog) {
                        claimResponseDialog.showDialog(activity = activity, amount = etAmountStc.text.toString(), remaining = walletValue.toString(), type = CLAIM_SUCCESS, errorString = null)
                        showDialog = false
                    }
                } catch (e: Exception) {

                }

            })
        }
    }


    override fun onResume() {
        super.onResume()
        MainActivity.instance?.showOrHideToolbar(false)

    }

    override fun onStop() {
        super.onStop()
        MainActivity.instance?.showOrHideToolbar(true)

    }

}