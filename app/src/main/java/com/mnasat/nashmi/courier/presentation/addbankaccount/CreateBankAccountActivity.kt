package com.mnasat.nashmi.courier.presentation.addbankaccount

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.viewModels
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BanksList
import com.mnasat.nashmi.courier.databinding.ActivityCreateBankAccountBinding
import com.mnasat.nashmi.courier.domain.models.requests.CreateBankAccountRequest
import com.mnasat.nashmi.courier.domain.models.responses.CurrenciesResponse
import com.mnasat.nashmi.courier.presentation.banklist.BanksListDialog
import com.mnasat.nashmi.courier.presentation.currency.CurrencyViewModel
import com.mnasat.nashmi.courier.presentation.currency.SelectCurrencyDialog
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.network.Status.*
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CreateBankAccountActivity : BaseActivity<ActivityCreateBankAccountBinding>(),
    View.OnClickListener, BanksListDialog.OnBanksListInteractListener {
    val dialogBankList = BanksListDialog()
    val dialogCurrency = SelectCurrencyDialog()

    override fun onBankListInteraction(bankName: String?, bankId: String?) {
        binding.etBankName.setText(bankName)
        binding.etBankName.error = null
        this.bankId = bankId.toString()
    }

    private val currencyViewModel: CurrencyViewModel by viewModels()
    private val bankAccountViewModel: BankAccountViewModel by viewModels()

    private var banksList: ArrayList<BanksList> = ArrayList()
    private var bankId = ""
    var selectedItemInAdapter = ""
    private var selectedCurrencyItem = ""

    override val layoutRes: Int
        get() = R.layout.activity_create_bank_account

    override fun initUI(savedInstanceState: Bundle?) {
        binding.mainContainerBank.layoutDirection = setAppViewDirection()
        binding.etBankName.inputType = InputType.TYPE_NULL
        getCurrencies()
        if (NetworkingUtils.isNetworkConnected) {
            bankAccountViewModel.getBanksList()
        }

        observeBanksList()
        observeCreateBankAccountResponse()

        binding.ivBack.setOnClickListener(this)
        binding.btnSave.setOnClickListener(this)
        binding.etBankName.setOnClickListener(this)

        binding.etBanCurrency.setOnClickListener {
            currencyViewModel.getAvailableCurrencies()
            showDialogLoading()
        }
    }

    private fun getCurrencies() {
        currencyViewModel.currenciesLiveData.observe(this) {
            when (it.status) {
                SUCCESS -> {
                    hideDialogLoading()
                    showCurrenciesDialog(it.data)
                }
                ERROR -> {
                    hideDialogLoading()
                    it.message?.let { it1 -> doToast(baseContext, it1, Toast.LENGTH_SHORT) }
                }

                LOADING -> TODO()
                EMPTY -> TODO()
            }

        }
    }

    private fun showCurrenciesDialog(currencies: List<CurrenciesResponse>?) {
        if (dialogCurrency.dialog?.isShowing != true) dialogCurrency.showDialog(
            this,
            currencies as ArrayList<CurrenciesResponse>,
            object : SelectCurrencyDialog.SelectCurrencyListener {
                override fun onSelectCurrency(currency: CurrenciesResponse, pos: Int) {
                    if (!currency.isActive) {
                        doToast(
                            this@CreateBankAccountActivity,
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
                    banksList, this, this
                )
            }
        }
    }


    private fun observeBanksList() {
        bankAccountViewModel.getBankListLiveData.observe(this) {
            when (it.status) {
                SUCCESS -> banksList.addAll(it.data!!)
                ERROR -> it.message?.let { it1 -> doToast(baseContext, it1, Toast.LENGTH_SHORT) }
                LOADING -> {
                }
                EMPTY -> {
                }
            }
        }
    }

    private fun observeCreateBankAccountResponse() {
        bankAccountViewModel.createBankAccountLiveData.observe(this) {
            when (it.status) {
                SUCCESS -> handleCreateBankAccountSuccessfully()
                ERROR -> {
                    hideDialogLoading()
                    doToast(
                        baseContext,
                        it.message ?: getString(R.string.anErrorOccured),
                        Toast.LENGTH_LONG
                    )
                }
                LOADING -> showDialogLoading()
                EMPTY -> TODO()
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
            if (NetworkingUtils.isNetworkConnected) {
                // dialog?.show()
                bankAccountViewModel.createBankAccount(request)
            }
        }
    }


    private fun validate(): Boolean {
        if (!isInternetConnected(this)) {
            showErrorToast(this, getString(R.string.no_internet_connection))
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

        if (binding.etAccountNumber.text.toString().trim().length < 10) {
            binding.etAccountNumber.error = getString(R.string.min_10)
            return false
        }

        if (binding.etAccountNumber.text.toString().trim().length > 60) {
            binding.etAccountNumber.error = getString(R.string.max_60)
            return false
        }

        if (selectedCurrencyItem.isEmpty()) {
            doToast(this@CreateBankAccountActivity, getString(R.string.please_select_currency))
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
