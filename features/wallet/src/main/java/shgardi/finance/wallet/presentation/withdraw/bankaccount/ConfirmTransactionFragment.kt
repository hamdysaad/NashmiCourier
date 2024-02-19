package shgardi.finance.wallet.presentation.withdraw.bankaccount

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.navArgs
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.basecore.presentation.extensions.navigateSafe
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import shgardi.finance.wallet.hideBankAccountNumber
import shgardi.finance.wallet.R
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.databinding.FragmentWithdrawConfirmTransactionBinding
import shgardi.finance.wallet.domain.models.BankAccountModel
import shgardi.finance.wallet.domain.models.ClaimMoneyResult
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.finance.wallet.presentation.withdraw.stc.view_model.WithDrawViewModel

@AndroidEntryPoint
class ConfirmTransactionFragment :
    BaseFragment<FragmentWithdrawConfirmTransactionBinding>() {

    private lateinit var etAmount: EditText
    private lateinit var tvAccountNumber: TextView
    private lateinit var btnTransfer: Button
    private lateinit var transactionFee: TextView
    private var isClicked = false
    var claimResponse: ClaimResponse? = null
    var profilePref: ProfilePref? = null

    lateinit var request: UserClaimRequest
    private var currentWalletValue: Double = 0.0
    var amount = ""
    val ncbId = "047a9707-8bd5-40ad-be8d-0ca5263609d1"
    var chosenBankAccount: BankAccountModel? = null
    var showDialog = false

    private val withDrawViewModel by viewModels<WithDrawViewModel>()

    override fun initUI(savedInstanceState: Bundle?) {
        btnTransfer = binding.btnTransfer
        tvAccountNumber = binding.tvAccountNumber
        etAmount = binding.etAmount
        transactionFee = binding.tvTransactionFee
        getPassedArgs()
        observeClaimResponse()

        setFragmentResultListener("action") { _: String, bundle: Bundle ->
            val action: String? = bundle.getString("action")
            if (action != null && action == "wallet")
                requireActivity().finish()
        }
    }


    private fun observeClaimResponse() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED){
                withDrawViewModel.claimMoneyResponse.collectLatest {
                    when (it) {
                        is ClaimMoneyResult.Loading ->  showDialogLoading()
                        is ClaimMoneyResult.Error -> {
                            hideDialogLoading()
                            showClaimDialogStatus(Status.ERROR.ordinal, it.resource.message ?: getString(R.string.check_account_number))
                        }
                        is ClaimMoneyResult.Success -> {
                            hideDialogLoading()
                            showClaimDialogStatus(Status.SUCCESS.ordinal, "")
                        }
                        is ClaimMoneyResult.CantWithdraw -> {
                            hideDialogLoading()
                            showClaimDialogStatus(Status.ERROR.ordinal, getString(R.string.cant_withdraw_you_have_running_orders))
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private fun showClaimDialogStatus(type: Int, errorString: String) {
        navigateSafe(
          ConfirmTransactionFragmentDirections.actionConfirmToClaimSuccessDialog(
                type,
                currentWalletValue.toString(),
                request.amount?.toFloat() ?: 0f,
                errorString
            )
        )
    }


    @SuppressLint("NewApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (chosenBankAccount != null) {
            binding.tvBankName.text = chosenBankAccount?.bankName.toString()
            binding.tvAccountNumber.text =
                hideBankAccountNumber(chosenBankAccount?.number.toString())
        }

        binding.tvWalletValueWalletMain.text = currentWalletValue.toString()
        binding.tvTransactionFee.text = if (chosenBankAccount?.bankId == ncbId){
            context?.getString(R.string.transaction_fee)?.let {
                String.format(
                    it,
                    "0")
            }
        }else {
            claimResponse?.getTypeTips(requireContext())
        }

        binding.btnTransfer.setOnClickListener {
            lifecycleScope.launchWhenResumed {
                if (validate()) {
                    btnTransfer.isEnabled = false
                    showDialogLoading()
                    withDrawViewModel.claimMoney(request)
                }
            }
        }

    }

    private fun validate(): Boolean {
        if (currentWalletValue <= 0.0) {
            showErrorMsgDialog(getString(R.string.not_enough_balance))
            return false
        }
        if (binding.etAmount.text.isEmpty()) {
            binding.etAmount.error =
                context?.getString(R.string.please_insert_the_amount_to_be_transferred)
            return false
        }

        if (binding.etAmount.text.toString()
                .toFloat() !in claimResponse?.getMinTransaction()!!..claimResponse?.getMaxTransaction()!!
        ) {
            binding.etAmount.error = String.format(
                getString(R.string.max_transaction_value),
                claimResponse?.getMinTransaction(),
                claimResponse?.getMaxTransaction(),
            )
            return false
        }
        if (Integer.parseInt(binding.etAmount.text.toString()) == 0) {
            binding.etAmount.error =
                context?.getString(R.string.please_insert_the_amount_to_be_transferred)
            return false
        }

        if (Integer.parseInt(etAmount.text.toString()) > currentWalletValue) {
            showErrorMsgDialog(getString(R.string.not_enough_balance))
            binding.etAmount.error =
                context?.getString(R.string.amount_cannot_be_greater_than) + " " + currentWalletValue
            return false
        }

        if (chosenBankAccount == null) {
            showErrorMsgDialog("Error choosing bank, please try again!")
            return false
        }
        amount = binding.etAmount.text.toString()
        request = UserClaimRequest(
            amount = amount.toDoubleOrNull(),
            bankAccountId = chosenBankAccount!!.id,
            claimType = ClaimType.NCBBank.value
        )
        return true
    }

    private fun getPassedArgs() {
        val args: ConfirmTransactionFragmentArgs by navArgs()
        args.apply {
            currentWalletValue = walletValue.toDouble()
            chosenBankAccount = chosenBank
            claimResponse = claimData
        }
    }

    override val layoutRes: Int
        get() = R.layout.fragment_withdraw_confirm_transaction

}
