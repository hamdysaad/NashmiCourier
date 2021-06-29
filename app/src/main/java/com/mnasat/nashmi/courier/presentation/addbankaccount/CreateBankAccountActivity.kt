package com.mnasat.nashmi.courier.presentation.addbankaccount

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.lifecycle.Observer
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.Status.*
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.requests.CreateBankAccountRequest
import com.mnasat.nashmi.courier.domain.models.responses.BanksList
import com.mnasat.nashmi.courier.domain.models.responses.CurrenciesResponse
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.banklist.BanksListDialog
import com.mnasat.nashmi.courier.presentation.bankaccountlist.CREATE_BANK_ACCOUNT_REQUEST_CODE
import com.mnasat.nashmi.courier.presentation.currency.SelectCurrencyDialog
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.presentation.currency.CurrencyViewModel
import com.mnasat.nashmi.courier.presentation.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.presentation.utiles.*
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.activity_create_bank_account.*
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class CreateBankAccountActivity : BaseActivity(), View.OnClickListener,
    BanksListDialog.OnBanksListInteractListener {
    //private var currencies = ArrayList<CurrenciesResponse>()

    override fun onBankListInteraction(bankName: String?, bankId: String?) {
        etBankName.setText(bankName)
        this.bankId = bankId.toString()
    }

    private val currencyViewModel: CurrencyViewModel by viewModel()
    private val bankAccountViewModel: BankAccountViewModel by viewModel()

    private var banksList: ArrayList<BanksList> = ArrayList()
    private var bankId = ""
    var selectedItemInAdapter = ""
    private var dialog: AlertDialog? = null
    private var selectedCurrencyItem = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_bank_account)

        mainContainerBank.layoutDirection = setAppViewDirection()
        dialog = SpotsDialog.Builder().setCancelable(false).setTheme(R.style.CustomSpotDialog)
            .setContext(this).build()

        etBankName.inputType = InputType.TYPE_NULL

        getCurrencies()
        if (NetworkingUtils.isNetworkConnected) {
            bankAccountViewModel.getBanksList()
        }

        observeBanksList()
        observeCreateBankAccountResponse()

        ivBack.setOnClickListener(this)
        btnSave.setOnClickListener(this)
        etBankNameLayout.setOnClickListener(this)

        llShowCurrency.setOnClickListener {
            currencyViewModel.getAvailableCurrencies()
        }

    }

    private fun getCurrencies() {
        currencyViewModel.currenciesLiveData.observe(this, {
            when (it.status) {
                Status.SUCCESS ->
                    showCurrenciesDialog(it.data)
                ERROR ->
                    it.message?.let { it1 -> doToast(baseContext, it1, Toast.LENGTH_SHORT) }
                LOADING -> TODO()
                EMPTY -> TODO()
            }

        })
    }

    private fun showCurrenciesDialog(currencies: List<CurrenciesResponse>?) {
        SelectCurrencyDialog().showDialog(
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
                    etBanCurrency.setText(currency.name)
                    selectedCurrencyItem = currency.id
                }
            },
            selectedItemInAdapter
        )
    }


    override fun onClick(v: View?) {
        when (v) {
            ivBack -> {
                finish()
            }

            btnSave -> {
                if (validate()) {
                    createBankAccount()
                }
            }
            etBankNameLayout -> {
                val dialog = BanksListDialog()
                dialog.showBanksDialog(banksList, this, this)
            }
        }
    }


    private fun observeBanksList() {
        bankAccountViewModel.getBankListLiveData.observe(this, Observer {
            when (it.status) {
                Status.SUCCESS ->
                    banksList.addAll(it.data!!)
                ERROR ->
                    it.message?.let { it1 -> doToast(baseContext, it1, Toast.LENGTH_SHORT) }
                LOADING -> TODO()
                EMPTY -> TODO()
            }
        })
    }

    private fun observeCreateBankAccountResponse() {

        bankAccountViewModel.createBankAccountLiveData.observe(this, {
            when (it.status) {
                Status.SUCCESS ->
                    handleCreateBankAccountSuccessfully()
                ERROR -> {
                    hideDialogLoading()
                    it.message?.let { it1 -> doToast(baseContext, it1, Toast.LENGTH_SHORT) }
                }
                LOADING ->
                    showDialogLoading()
                EMPTY -> TODO()
            }
        })

    }

    private fun handleCreateBankAccountSuccessfully() {
        dialog?.dismiss()
        hideDialogLoading()
        setResult(RESULT_OK,intent)
        finish()
    }

    private fun createBankAccount() {
        val request =
            CreateBankAccountRequest()
        request.let {

            it.name = etFullName.text.toString()
            it.currencyId = selectedCurrencyItem
            it.number = etAccountNumber.text.toString()
            it.iban = etIBAN.text.toString()
            it.bankId = bankId

        }.apply {
            if (NetworkingUtils.isNetworkConnected) {
                dialog?.show()
                bankAccountViewModel.createBankAccount(request)
            } else
                startActivity(Intent(baseContext, NoInternetConnection::class.java))
        }
    }


    private fun validate(): Boolean {
        if (!isInternetConnected(this)) {
            showErrorToast(this, getString(R.string.no_internet_connection))
            return false
        }

        if (etFullName.text.toString().trim().length < 10) {
            etFullName.error = getString(R.string.min_10)
            return false
        }
        if (etFullName.text.toString().trim().length > 100) {
            etFullName.error = getString(R.string.max)
            return false
        }
        if (etBankName.text.toString().trim().isEmpty()) {
            etBankName.error = getString(R.string.bank_name_not_empty)
            return false
        }

        if (etIBAN.text.toString().trim().length < 10) {
            etIBAN.error = getString(R.string.min_10)
            return false
        }

        if (!checkIsLetterOrDigit(etIBAN.text)) {
            etIBAN.error = getString(R.string.i_ban_must_be_letters_or_numbers)
            return false
        }

        if (etAccountNumber.text.toString().trim().length < 10) {
            etAccountNumber.error = getString(R.string.min_10)
            return false
        }

        if (etAccountNumber.text.toString().trim().length > 60) {
            etAccountNumber.error = getString(R.string.max_60)
            return false
        }

        if (selectedCurrencyItem.isEmpty()) {
            Timber.d("currency validation%s", selectedCurrencyItem)
            doToast(this@CreateBankAccountActivity, getString(R.string.please_select_currency))
            etBanCurrency.requestFocus()
            etBanCurrency.error = getString(R.string.please_select_currency)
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

    companion object{

        fun startActivityForResult(context: Context, startForResult: ActivityResultLauncher<Intent>?) {
            startForResult?.launch(Intent(context, CreateBankAccountActivity::class.java))
        }
    }


}
