

package com.mnasat.nashmi.courier.presentation.wallet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.wallet.WalletVM
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.addMyCustomTextChangedListener
import com.mnasat.nashmi.courier.domain.models.requests.UserClaimRequest
import com.mnasat.nashmi.courier.domain.models.responses.ClaimResponse
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.dialog.CLAIM_FAILED
import com.mnasat.nashmi.courier.presentation.dialog.CLAIM_SUCCESS
import com.mnasat.nashmi.courier.presentation.dialog.ClaimResponseDialog
import com.mnasat.nashmi.courier.presentation.dialog.NewStcConfirmationDialog
import com.mnasat.nashmi.courier.presentation.models.ClaimType
import com.mnasat.nashmi.courier.presentation.models.CommisionModel
import com.mnasat.nashmi.courier.presentation.models.SharedViewModel
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import kotlinx.android.synthetic.main.fragment_stc_transfer.*
import kotlinx.android.synthetic.main.fragment_stc_transfer.view.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class StcFragment : BaseFragment() {
    var stc: ClaimResponse? = null

    val model by viewModel<CourierWalletViewModel>()

    private val commisionViewModel by viewModels<ComisionViewModel>()

    private val claimResponseDialog = ClaimResponseDialog()
    private val walletViewModel by viewModel<CourierWalletViewModel>()
    private lateinit var rootview: View
    lateinit var request: UserClaimRequest
    var showDialog = false
    var phoneNumber = ""
    var comfirmPhoneNumber = ""

    val sharedViewModel by viewModel<SharedViewModel>()

    val profilePref by inject<ProfilePref>()
    val walletVM by sharedViewModel<WalletVM>()


    var commisionModel: CommisionModel? = null

    private var walletValue: Double = 0.0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        rootview = inflater.inflate(R.layout.fragment_stc_transfer, container, false)
        return rootview
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        getStc()

        initView()

        observeCommission()

        observeWalletValueUpdate()

        observeClaimResponse()

        addEditTextWatcher()

        onClicks()
    }

    private fun observeCommission() {
        commisionViewModel.commisionFlow.observe(viewLifecycleOwner, Observer {
            Timber.e("Observing Commission ${it}")

            commisionModel = it
            rootview.etAmountStc.hint = String.format(
                getString(R.string.max_transaction_value),
                it.minTransaction,
                it.maxTransaction,
            )

            if (it.transactionValue ?: 0.0 == 0.0) {
                rootview.transfer_fee.text = "(".plus(
                    String.format(
                        getString(R.string.withdrawal_fee),
                        it.commision.toString()
                    ).plus(" % )")
                )
                return@Observer
            }

            if (!it.allowTransaction) {
                rootview.etAmountStc.error = String.format(
                    getString(R.string.max_transaction_value),
                    commisionModel?.minTransaction?.toString().orEmpty(),
                    commisionModel?.maxTransaction?.toString().orEmpty()
                )

//                rootview.etAmountStc.sett = String.format(
//                    getString(R.string.max_transaction_value),
//                    commisionModel?.minTransaction?.toString().orEmpty(),
//                    commisionModel?.maxTransaction?.toString().orEmpty()
//                )

//                Handler(Looper.getMainLooper()).postDelayed({
//                    rootview.etAmountStc.error = null
//                }, 1000)
//                rootview.transfer_fee.text = String.format(
//                    getString(R.string.withdrawal_fee),
//                    commisionModel?.maxFeesValue?.toString() + " ${getString(R.string.sar)}"
//                )
                return@Observer
            }
            rootview.transfer_fee.text = String.format(
                getString(R.string.the_transaction_fee_amount_is_1_15),
                "${it.transactionAmountFees} ${getString(R.string.sar)}"
            )
        })

    }

    private fun onClicks() {

        arrow_back.setOnClickListener {
            findNavController().popBackStack()
        }

        btnTransferStc.setOnClickListener {
            ClickUtills.canClick {
                if (validate()) {
                    activity?.let { activity ->
                        btnTransferStc.isEnabled = false
                        NewStcConfirmationDialog(requireActivity()).showDialog(
                            rootview.etConfirmPhoneNumberStc.text.toString(),
                            commisionModel,
                            {
                                GlobalScope.launch(Dispatchers.Main) {
                                    showDialogLoading()
                                    walletViewModel.claimMoney(request)
                                }
                            },
                            {
                                btnTransferStc.isEnabled = true
                            })
                    }
                }
            }
        }
    }

    private fun addEditTextWatcher() {
        rootview.etAmountStc.addMyCustomTextChangedListener {
            commisionViewModel.transactionAmount.value = it?.toDoubleOrNull()
        }
    }

    fun getStc() {
        model.getAvailableClaims().observe(viewLifecycleOwner, Observer {
            stc = it.response.firstOrNull { it.name == getString(R.string.STC) }
            commisionViewModel.commisionValue.value = stc?.getFinalCommission()
            commisionViewModel.minAmount.value = stc?.getMinTransaction()
            commisionViewModel.maxAmount.value = stc?.getMaxTransaction()
        })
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
                    commisionViewModel.walletValue.value = walletValue
                    tv_wallet_value_wallet_stc?.text = walletValue.toString()

                }

                else -> showErrorMsgDialog(
                    it.message
                        ?: context?.getString(R.string.anErrorOccured)
                )

            }

        })
    }


    private fun observeClaimResponse() {
        walletViewModel.claimResponse.observe(viewLifecycleOwner, Observer {
            hideDialogLoading()
            if (it == null) return@Observer
            showDialog = true
            btnTransferStc.isEnabled = true

            updateWallet()

            try {
                if (showDialog) {
                    claimResponseDialog.showDialog(
                        activity = activity,
                        amount = etAmountStc.text.toString(),
                        remaining = walletValue.toString(),
                        type = CLAIM_SUCCESS,
                        errorString = null
                    ) {
                        navigateToWallet()
                    }
                    showDialog = false
                }
            } catch (e: Exception) {

            }

            //navigateToWallet()
        })


        walletViewModel.claimError.observe(viewLifecycleOwner, Observer {
            hideDialogLoading()
            claimResponseDialog.showDialog(
                activity = activity,
                amount = null,
                remaining = null,
                type = CLAIM_FAILED,
                errorString = it
                    ?: context?.getString(R.string.incorrect_phone_number)
            ) {
                navigateToWallet()
            }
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
                .matches(Regex("^(009665|9665|\\+9665|05|5)(5|0|3|6|4|9|1|8|7)([0-9]{7})\$"))
        ) {
            rootview.etPhoneNumberStc.error = getString(R.string.please_enter_valid_phone_number)
            return false
        }

        if (rootview.etConfirmPhoneNumberStc.text.isEmpty()) {
            rootview.etConfirmPhoneNumberStc.error =
                getString(R.string.please_enter_valid_phone_number)
            return false
        }

        if ((rootview.etConfirmPhoneNumberStc.text.toString() != rootview.etPhoneNumberStc.text.toString())) {
            rootview.etConfirmPhoneNumberStc.error = getString(R.string.phone_number_not_match)
            return false
        }

        if (rootview.etAmountStc.text.isEmpty()) {
            rootview.etAmountStc.error =
                getString(R.string.please_insert_the_amount_to_be_transferred)
            return false
        }
        try {
            if (rootview.etAmountStc?.text?.toString()?.toDoubleOrNull() ?: 0.0 == 0.0) {
                rootview.etAmountStc.error =
                    getString(R.string.please_insert_the_amount_to_be_transferred)
                return false
            }
            if ((etAmountStc.text?.toString()?.toDoubleOrNull() ?: 0.0) > 2000) {
                doToast(requireContext(), getString(R.string.max_value_for_transaction))
                return false
            }
            if ((etAmountStc.text?.toString()?.toDoubleOrNull() ?: 0.0) > walletValue) {
                doToast(requireContext(), getString(R.string.not_enough_balance))
                rootview.etAmountStc.error =
                    getString(R.string.amount_cannot_be_greater_than) + " " + walletValue
                return false
            }
        } catch (e: Exception) {
            return false
        }


        request = UserClaimRequest(
            amount = rootview.etAmountStc.text.toString().toDoubleOrNull(),
            claimType = ClaimType.STCPay.value,
            mobileNumber = rootview.etConfirmPhoneNumberStc.text.toString()
        )
        return true


    }

    private fun navigateToWallet() {
//        (activity as WalletActivity).navController.popBackStack()
////        (activity as WalletActivity).navController.popBackStack()
//          (activity as WalletActivity).navController.navigate(R.id.courierWalletFragment)
        (activity as WalletActivity).navController.popBackStack(R.id.courierWalletFragment,false)

    }


    override fun onResume() {
        super.onResume()
        updateWallet()
    }

    private fun updateWallet() {
        walletVM.updateWalletValue()
    }


}

