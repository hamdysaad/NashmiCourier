package shgardi.finance.wallet.presentation.withdraw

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
import com.shgardi.basecore.presentation.bases.toolbar.BackToolbarFragment
import com.shgardi.basecore.presentation.extensions.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import shgardi.finance.hideBankAccountNumber
import shgardi.finance.wallet.R
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.databinding.FragmentConfirmTransactionBinding
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.finance.wallet.presentation.withdraw.stc.StcWithDrawFragmentDirections
import shgardi.finance.wallet.presentation.withdraw.stc.view_model.StcViewModel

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
    var showDialog = false

    private val stcViewModel by viewModels<StcViewModel>()

    override fun initUI(savedInstanceState: Bundle?) {
        btnTransfer = binding.btnTransfer
        ivShowBank = binding.ivShowBank
        tvAccountNumber = binding.tvAccountNumber
        etAmount = binding.etAmount
        getPassedArgs()
        observeClaimResponse()
    }


    @SuppressLint("NewApi")
    private fun observeClaimResponse() {

        lifecycleScope.launchWhenResumed {
            stcViewModel.claimMoneyResponse.collectLatest {
                when (it.status) {
                    Status.LOADING -> {
                        showDialogLoading()
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showClaimDialogStatus(
                            Status.ERROR.ordinal,
                            it.message ?: getString(R.string.check_account_number)
                        )
                    }
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        showClaimDialogStatus(Status.SUCCESS.ordinal, "")
                    }
                    else -> {}
                }
            }
        }

    }

    private fun showClaimDialogStatus(type: Int, errorString: String) {
        navigateSafe(
            StcWithDrawFragmentDirections.actionStcWithDrawFragmentToClaimSuccessDialog(
                type,
                stcViewModel.withDrawStcUiState.walletValue.toString(),
                stcViewModel.withDrawStcUiState.transactionValue.toFloat(),
                errorString
            )
        )
    }


    private fun navigateToWallet() {
      //  (activity as WalletActivity).navController.popBackStack(R.id.courierWalletFragment, false)
    }

    @SuppressLint("NewApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (chosenBank != null) {
            binding.tvBankName.text = chosenBank?.bankName.toString()
            binding.tvAccountNumber.text = hideBankAccountNumber(chosenBank?.number.toString())
        }

        binding.btnTransfer.setOnClickListener {
                lifecycleScope.launchWhenResumed {
                    if (validate()) {
                        btnTransfer.isEnabled = false
                        showDialogLoading()
                     //   stcViewModel.claimMoney(request)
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

    private fun validate(): Boolean {
        if (walletValue <= 0.0) {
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

        if (Integer.parseInt(etAmount.text.toString()) > walletValue) {
             showErrorMsgDialog( getString(R.string.not_enough_balance))
            binding.etAmount.error =
                context?.getString(R.string.amount_cannot_be_greater_than) + " " + walletValue
            return false
        }

        if (chosenBank == null) {
            showErrorMsgDialog( "Error choosing bank, please try again!")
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
