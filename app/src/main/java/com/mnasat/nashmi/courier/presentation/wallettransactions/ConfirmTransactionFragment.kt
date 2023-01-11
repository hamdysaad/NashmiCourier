package com.mnasat.nashmi.courier.presentation.wallettransactions

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.shgardi.network.Status
import base.shgardi.basestructure.wallet.WalletVM
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentConfirmTransactionBinding
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.domain.models.requests.UserClaimRequest
import com.mnasat.nashmi.courier.domain.models.responses.ClaimResponse
import com.mnasat.nashmi.courier.presentation.dialog.CLAIM_FAILED
import com.mnasat.nashmi.courier.presentation.dialog.CLAIM_SUCCESS
import com.mnasat.nashmi.courier.presentation.dialog.ClaimResponseDialog
import com.mnasat.nashmi.courier.presentation.models.ClaimType
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.hideBankAccountNumber
import com.mnasat.nashmi.courier.presentation.wallet.CourierWalletViewModel
import com.mnasat.nashmi.courier.presentation.wallet.WalletActivity
import com.shgardi.basecore.presentation.bases.toolbar.BackToolbarFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ConfirmTransactionFragment :
    BackToolbarFragment<FragmentConfirmTransactionBinding>() {

    private lateinit var etAmount: EditText
    private lateinit var tvAccountNumber: TextView
    private lateinit var ivShowBank: ImageView
    private lateinit var btnTransfer: Button
    private var isClicked = false
    var claimResponse: ClaimResponse? = null

    lateinit var request: UserClaimRequest
    private var walletValue: Double = 0.0
    var amount = ""
    var chosenBank: BankAccountModel? = null
    private val walletViewModel by viewModels<CourierWalletViewModel>()
    var showDialog = false

    val walletVM by viewModels<WalletVM>()


    override fun initUI(savedInstanceState: Bundle?) {
        btnTransfer = binding.btnTransfer
        ivShowBank = binding.ivShowBank
        tvAccountNumber = binding.tvAccountNumber
        etAmount = binding.etAmount
        getPassedArgs()
        observeClaimResponse()
        getWithdrawSettings()
        observeWalletValueUpdate()

    }


    @SuppressLint("NewApi")
    private fun observeClaimResponse() {
        walletViewModel.claimResponse.observe(viewLifecycleOwner, Observer {
            hideDialogLoading()
            if (it == null) return@Observer
            btnTransfer.isEnabled = true

            showDialog = true

            observeWalletValueUpdate()

            try {
                if (showDialog) {
                    activity?.let { it1 ->
                        ClaimResponseDialog().showDialog(
                            activity = it1,
                            amount = amount,
                            remaining = walletValue.toString(),
                            type = CLAIM_SUCCESS,
                            errorString = null
                        ) {
                            navigateToWallet()
                        }
                    }
                    showDialog = false
                }
            } catch (e: Exception) {

            }

            //navigateToWallet()
        })
        walletViewModel.claimError.observe(viewLifecycleOwner, Observer {
            hideDialogLoading()
            btnTransfer.isEnabled = true
            activity?.let { it1 ->
                ClaimResponseDialog().showDialog(
                    activity = it1,
                    amount = null,
                    remaining = null,
                    type = CLAIM_FAILED,
                    errorString = it
                ) {
                    navigateToWallet()
                }
            }

        })
    }

    fun getWithdrawSettings() {
        walletViewModel.getAvailableClaims().observe(viewLifecycleOwner) {
            claimResponse = it.response.firstOrNull { it.name == getString(R.string.NCB) }
            binding.etAmount.hint = String.format(
                getString(R.string.max_transaction_value),
                claimResponse?.getMinTransaction(),
                claimResponse?.getMaxTransaction(),
            )
        }
    }

    private fun navigateToWallet() {
        (activity as? WalletActivity)?.navController?.popBackStack(R.id.courierWalletFragment, false)
    }

    @SuppressLint("NewApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (chosenBank != null) {
            binding.tvBankName.text = chosenBank?.bankName.toString()
            binding.tvAccountNumber.text = hideBankAccountNumber(chosenBank?.number.toString())
        }
        binding.btnTransfer.setOnClickListener {
            ClickUtills.canClick {
                lifecycleScope.launchWhenResumed {
                    if (validate()) {
                        btnTransfer.isEnabled = false
                        showDialogLoading()
                        walletViewModel.claimMoney(request)

                    }
                }
            }
        }

        ivShowBank.setOnClickListener {
            if (isClicked) {
                isClicked = false
                ivShowBank.setImageResource(R.drawable.ic_password_visible)
                tvAccountNumber.text = hideBankAccountNumber(chosenBank?.number.toString())
            } else {
                isClicked = true
                ivShowBank.setImageResource(R.drawable.ic_password_invisible)
                tvAccountNumber.text = chosenBank?.number.toString()
            }
        }

    }

    private fun observeWalletValueUpdate() {
        walletVM.onWalletValueRes.observe(requireActivity()) {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    walletValue = it.data?.response?.balance?.toDouble() ?: 0.0

                    binding.tvWalletValueWalletMain.text = walletValue.toString()
                }

                else -> showErrorMsgDialog(
                    it.message ?: context?.getString(R.string.anErrorOccured)
                )

            }

        }
    }


    private fun validate(): Boolean {
        if (walletValue <= 0.0) {
            doToast(requireContext(), getString(R.string.not_enough_balance))
            return false
        }
        if (binding.etAmount.text.isEmpty()) {
            binding.etAmount.error =
                context?.getString(R.string.please_insert_the_amount_to_be_transferred)
            return false
        }

        val minTransaction = claimResponse?.getMinTransaction()?.toFloat()?: 0f
        val maxTransaction = claimResponse?.getMaxTransaction()?.toFloat() ?: 100f

        if (binding.etAmount.text.toString().toFloat() !in minTransaction..maxTransaction) {
            binding.etAmount.error = String.format(
                getString(R.string.max_transaction_value),
                minTransaction,
                maxTransaction,
            )
            return false
        }
        if (Integer.parseInt(binding.etAmount.text.toString()) == 0) {
            binding.etAmount.error =
                context?.getString(R.string.please_insert_the_amount_to_be_transferred)
            return false
        }

        if (Integer.parseInt(etAmount.text.toString()) > walletValue) {
            context?.let { doToast(it, getString(R.string.not_enough_balance)) }
            binding.etAmount.error =
                context?.getString(R.string.amount_cannot_be_greater_than) + " " + walletValue
            return false
        }

        if (chosenBank == null) {
            context?.let { doToast(it, "Error choosing bank, please try again!") }
            return false
        }
        amount = binding.etAmount.text.toString()
        request = UserClaimRequest(
            amount = amount.toDoubleOrNull(),
            bankAccountId = chosenBank!!.id,
            claimType = ClaimType.NCBBank.value
        )
        return true


    }

    private fun getPassedArgs() {
        chosenBank = try {
            arguments?.getParcelable("chosenBank")
        } catch (e: Exception) {
            BankAccountModel()
        }
    }

    override val title: String
        get() = getString(R.string.withdraw)
    override val layoutRes: Int
        get() = R.layout.fragment_confirm_transaction

    override fun onStartIconClick() {
        findNavController().popBackStack()
    }


}
