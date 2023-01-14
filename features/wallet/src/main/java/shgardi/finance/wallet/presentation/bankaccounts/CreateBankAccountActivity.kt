package shgardi.finance.wallet.presentation.bankaccounts

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.basecore.utils.isInternetConnected
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import shgardi.finance.BANK_ACCOUNTS
import shgardi.finance.wallet.R
import shgardi.finance.wallet.databinding.ActivityCreateBankAccountBinding
import shgardi.finance.wallet.domain.models.ActiveBankItem
import shgardi.finance.wallet.domain.models.responses.CreateBankAccountRequest
import shgardi.finance.wallet.domain.models.CurrenciesResponse

@AndroidEntryPoint
class CreateBankAccountActivity : BaseActivity<ActivityCreateBankAccountBinding>(),
    View.OnClickListener, BanksListDialog.OnBanksListInteractListener {

    private val dialogBankList = BanksListDialog()
    private val dialogCurrency = SelectCurrencyDialog()

    override fun onBankListInteraction(bankName: String?, bankId: String?) {
        binding.etBankName.setText(bankName)
        binding.etBankName.error = null
        this.bankId = bankId.toString()
    }

    private val bankAccountViewModel: BankAccountViewModel by viewModels()

    private var activeBankItems: ArrayList<ActiveBankItem> = ArrayList()
    private var bankId = ""
    var selectedItemInAdapter = ""
    private var selectedCurrencyItem = ""

    override val layoutRes: Int
        get() = R.layout.activity_create_bank_account

    override fun initUI(savedInstanceState: Bundle?) {

        binding.etBankName.inputType = InputType.TYPE_NULL
        bankAccountViewModel.getActiveBanks()
        observeBanksList()
        observeCreateBankAccountResponse()

        binding.ivBack.setOnClickListener(this)
        binding.btnSave.setOnClickListener(this)
        binding.etBankName.setOnClickListener(this)
        binding.etBanCurrency.setOnClickListener(this)
    }


    private fun showCurrenciesDialog(currencies: List<CurrenciesResponse>?) {
        if (dialogCurrency.dialog?.isShowing != true) dialogCurrency.showDialog(
            this,
            currencies as ArrayList<CurrenciesResponse>,
            object : SelectCurrencyDialog.SelectCurrencyListener {
                override fun onSelectCurrency(currency: CurrenciesResponse, pos: Int) {
                    if (!currency.isActive) {
                        showErrorMsgDialog(
                            getString(R.string.currency_is_not_supported)
                        )
                        return
                    }
                    selectedItemInAdapter = currency.id
                    binding.etBanCurrency.setText(currency.name)
                    selectedCurrencyItem = currency.id
                    binding.etBanCurrency.error = null
                }
            },
            selectedItemInAdapter
        )
    }


    override fun onClick(v: View?) {
        when (v) {
            binding.ivBack -> {
                finish()
            }

            binding.btnSave -> {
                if (validate()) {
                    createBankAccount()
                }
            }

            binding.etBankName -> {
                if (dialogBankList.dialog?.isShowing != true) dialogBankList.showBanksDialog(
                    activeBankItems, this, this
                )
            }

            binding.etBanCurrency -> {
                if (bankAccountViewModel.currencyListsFlowState.value.data.isNullOrEmpty())
                    bankAccountViewModel.getAvailableCurrencies()
                else
                    showCurrenciesDialog(bankAccountViewModel.currencyListsFlowState.value.data)
            }
        }
    }


    private fun observeBanksList() {

        lifecycleScope.launchWhenResumed {
            bankAccountViewModel.bankListsFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        activeBankItems.addAll(it.data!!)
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        it.message?.let { it1 -> showErrorMsgDialog(it1) }
                    }
                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }

        lifecycleScope.launchWhenResumed {
            bankAccountViewModel.currencyListsFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        showCurrenciesDialog(it.data)
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        it.message?.let { it1 -> showErrorMsgDialog(it1) }
                    }
                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }
    }

    private fun observeCreateBankAccountResponse() {
        lifecycleScope.launchWhenResumed {
            bankAccountViewModel.createBankAccountsFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> handleCreateBankAccountSuccessfully()
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(
                            it.message ?: getString(R.string.anErrorOccured),
                        )
                    }
                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }
    }

    private fun handleCreateBankAccountSuccessfully() {
        hideDialogLoading()
        setResult(RESULT_OK, intent)
        finish()
    }

    private fun createBankAccount() {
        val request = CreateBankAccountRequest()
        request.let {

            it.name = binding.etFullName.text.toString()
            it.currencyId = selectedCurrencyItem
            it.number = binding.etAccountNumber.text.toString()
            it.iban = binding.etIBAN.text.toString()
            it.bankId = bankId

        }.apply {
            // dialog?.show()
            bankAccountViewModel.createBankAccount(request)

        }
    }


    private fun validate(): Boolean {
        if (!isInternetConnected(this)) {
            showErrorMsgDialog(getString(R.string.no_internet_connection))
            return false
        }

        if (binding.etFullName.text.toString().trim().length < 10) {
            binding.etFullName.error = getString(R.string.min_10)
            return false
        }
        if (binding.etFullName.text.toString().trim().length > 100) {
            binding.etFullName.error = getString(R.string.max)
            return false
        }
        if (binding.etBankName.text.toString().trim().isEmpty()) {
            binding.etBankName.error = getString(R.string.bank_name_not_empty)
            return false
        }

        if (binding.etIBAN.text.toString().trim().length < 10) {
            binding.etIBAN.error = getString(R.string.min_10)
            return false
        }

        if (!checkIsLetterOrDigit(binding.etIBAN.text)) {
            binding.etIBAN.error = getString(R.string.i_ban_must_be_letters_or_numbers)
            return false
        }

        if (binding.etIBAN.text?.length !in 10 ..36) {
            binding.etIBAN.error = getString(R.string.i_ban_must_be_in_range)
            return false
        }

        if (binding.etAccountNumber.text.toString().trim().length < 10) {
            binding.etAccountNumber.error = getString(R.string.min_10)
            return false
        }

        if (binding.etAccountNumber.text.toString().trim().length > 60) {
            binding.etAccountNumber.error = getString(R.string.max_60)
            return false
        }

        if (selectedCurrencyItem.isEmpty()) {
            showErrorMsgDialog(getString(R.string.please_select_currency))
            binding.etBanCurrency.requestFocus()
            binding.etBanCurrency.error = getString(R.string.please_select_currency)
            return false
        }

        return true
    }

    private fun checkIsLetterOrDigit(text: Editable?): Boolean {
        val len = text!!.length
        for (i in 0 until len step 1) {
            // checks whether the character is neither a letter nor a digit
            // if it is neither a letter nor a digit then it will return false
            if ((!Character.isLetterOrDigit(text.toString().toCharArray()[i]))) {
                return false
            }
        }
        return true
    }

    companion object {

        fun startActivityForResult(
            context: Context, startForResult: ActivityResultLauncher<Intent>?
        ) {
            startForResult?.launch(Intent(context, CreateBankAccountActivity::class.java))
        }
    }


}
