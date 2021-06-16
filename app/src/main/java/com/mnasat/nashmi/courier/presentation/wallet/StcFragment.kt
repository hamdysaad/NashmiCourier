package com.mnasat.nashmi.courier.presentation.wallet

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.wallet.WalletVM
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.addMyCustomTextChangedListener
import com.mnasat.nashmi.courier.domain.models.requests.UserClaimRequest
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.dialog.CLAIM_FAILED
import com.mnasat.nashmi.courier.presentation.dialog.CLAIM_SUCCESS
import com.mnasat.nashmi.courier.presentation.dialog.ClaimResponseDialog
import com.mnasat.nashmi.courier.presentation.dialog.NewStcConfirmationDialog
import com.mnasat.nashmi.courier.presentation.models.SharedViewModel
import com.mnasat.nashmi.courier.presentation.models.ClaimType
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.roundDecimal
import kotlinx.android.synthetic.main.fragment_help.*
import kotlinx.android.synthetic.main.fragment_stc_transfer.*
import kotlinx.android.synthetic.main.fragment_stc_transfer.view.*
import kotlinx.coroutines.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class StcFragment : BaseFragment() {
    var amountAdded: Double? = 0.0
    var transactionFees: Double? = 0.0
    val claimResponseDialog = ClaimResponseDialog()
    val mainActivityViewModel by viewModel<MainActivityViewModel>()
    private val walletViewModel by viewModel<WalletViewModel>()
    private lateinit var rootview: View
    lateinit var request: UserClaimRequest
    var showDialog = false
    var phoneNumber = ""
    var comfirmPhoneNumber = ""
    val sharedViewModel by viewModel<SharedViewModel>()

    val profilePref by inject<ProfilePref>()
    val walletVM by sharedViewModel<WalletVM>()

    var maxTransactionValue: Double? = 0.0
    var maxFeesValue: Double? = 0.0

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

        rootview.tvTransactionFees.text = String.format(getString(R.string.the_transaction_fee_amount_is_1_15), "1.15%")

        observeWalletValueUpdate()

        observeClaimResponse()

        addEditTextWatcher()

//        rootview.etPhoneNumberStc.setText(PrefsUtils.getUserInfo(requireContext()).phoneNumber)

        btnTransferStc.setOnClickListener {
            ClickUtills.canClick {
                if (validate()) {

                    activity?.let { activity ->
                        btnTransferStc.isEnabled = false

                        NewStcConfirmationDialog(requireActivity()).showDialog(rootview.etConfirmPhoneNumberStc.text.toString(), amountAdded, transactionFees, {
                            GlobalScope.launch(Dispatchers.Main) {
                                walletViewModel.claimMoney(request)
                            }
                        }, {
                            btnTransferStc.isEnabled = true
                        })


//                    BottomDialogConfirmationDialog.showDialog(
//                            activity = activity,
//                            icon = R.drawable.ic_stc,
//                            title = activity.getString(R.string.withdraw_confirmation_title),
//                            description = String.format(activity.getString(R.string.withdraw_confirmation_desc), rootview.etAmountStc.text.toString(), rootview.etPhoneNumberStc.text.toString()),
//                            onYesClickCallback = {
//
//                            },
//                            onNoClickCallback = {
//                                btnTransferStc.isEnabled = true
//                            }
//                    )
                    }
                }
            }
        }
    }

    private fun addEditTextWatcher() {
        rootview.etAmountStc.addMyCustomTextChangedListener {


            if (it?.toString()?.isEmpty() == true) {
                rootview.tvTransactionFees.text = String.format(getString(R.string.the_transaction_fee_amount_is_1_15), "1.15%")
                return@addMyCustomTextChangedListener
            }

            amountAdded = it?.toString()?.toDoubleOrNull()

            if ((amountAdded ?: 0.0) > (maxTransactionValue ?: 0.0)) {
                rootview.etAmountStc.error = String.format(getString(R.string.max_transaction_value), maxTransactionValue?.toString().orEmpty())
                rootview.etAmountStc.setText(maxTransactionValue?.toString())
                transactionFees = maxFeesValue

                Handler(Looper.getMainLooper()).postDelayed({
                    rootview.etAmountStc.error = null
                }, 1000)
                rootview.tvTransactionFees.text = String.format(getString(R.string.the_transaction_fee_amount_is_1_15),
                        maxFeesValue?.toString() + " ${getString(R.string.sar)}")
                return@addMyCustomTextChangedListener
            }


            transactionFees = amountAdded?.times(.115)?.roundDecimal()



            rootview.tvTransactionFees.text = String.format(getString(R.string.the_transaction_fee_amount_is_1_15),
                    transactionFees?.toString() + " ${getString(R.string.sar)}")


        }
    }

    private fun handleTransactionFees() {
        if (!isAdded) return
        maxFeesValue = walletValue.times(.115).roundDecimal()
        maxTransactionValue = (walletValue - (maxFeesValue ?: 0.0)).roundDecimal()
        rootview.etAmountStc.hint = String.format(getString(R.string.max_transaction_value), maxTransactionValue?.toString().orEmpty())
    }

    private fun initView() {
        etPhoneNumberStc?.setText(profilePref.getUserInfo().phoneNumber)
    }

    private fun observeWalletValueUpdate() {

        walletVM.onWalletValueRes.observe(requireActivity(), Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    walletValue = it.data?.response?.balance?.toDouble() ?: 0.0
                    tv_wallet_value_wallet_stc?.text = walletValue.toString()
                    handleTransactionFees()
                }

                else -> showErrorMsgDialog(it.message
                        ?: context?.getString(R.string.anErrorOccured))

            }

        })
    }


    private fun observeClaimResponse() {
        walletViewModel.claimResponse.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            showDialog = true
            btnTransferStc.isEnabled = true

            updateWallet()

            try {
                if (showDialog) {
                    claimResponseDialog.showDialog(activity = activity, amount = etAmountStc.text.toString(), remaining = walletValue.toString(), type = CLAIM_SUCCESS, errorString = null)
                    showDialog = false
                }
            } catch (e: Exception) {

            }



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
            if (rootview.etAmountStc?.text?.toString()?.toDoubleOrNull() ?: 0.0 == 0.0) {
                rootview.etAmountStc.error = getString(R.string.please_insert_the_amount_to_be_transferred)
                return false
            }
            if ((etAmountStc.text?.toString()?.toDoubleOrNull() ?: 0.0) > 2000) {
                doToast(requireContext(), getString(R.string.max_value_for_transaction))
                return false
            }
            if ((etAmountStc.text?.toString()?.toDoubleOrNull() ?: 0.0) > walletValue) {
                doToast(requireContext(), getString(R.string.not_enough_balance))
                rootview.etAmountStc.error = getString(R.string.amount_cannot_be_greater_than) + " " + walletValue
                return false
            }
        } catch (e: Exception) {
            return false
        }


        request = UserClaimRequest(amount = rootview.etAmountStc.text.toString().toDoubleOrNull(), claimType = ClaimType.STCPay.value, mobileNumber = rootview.etConfirmPhoneNumberStc.text.toString())
        return true


    }

    private fun navigateToWallet() {
        (activity as MainActivity).navController!!.popBackStack()
        (activity as MainActivity).navController!!.navigate(R.id.walletFragment)
    }


    override fun onResume() {
        super.onResume()
        MainActivity.instance?.showOrHideToolbar(false)
        updateWallet()

    }

    private fun updateWallet() {
        walletVM.updateWalletValue()
    }

    override fun onStop() {
        super.onStop()
        MainActivity.instance?.showOrHideToolbar(true)

    }

}