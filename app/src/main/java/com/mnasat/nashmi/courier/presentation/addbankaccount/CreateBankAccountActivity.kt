package com.mnasat.nashmi.courier.presentation.addbankaccount

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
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
import com.mnasat.nashmi.courier.presentation.utiles.*
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.activity_create_bank_account.*

class CreateBankAccountActivity : BaseActivity(), View.OnClickListener,
    BanksListDialog.OnBanksListInteractListener {
    private var currencies = ArrayList<CurrenciesResponse>()

    override fun onBankListInteraction(bankName: String?, bankId: String?) {
        etBankName.setText(bankName)
        this.bankId = bankId.toString()
    }

    val currecnyViewModel by viewModels<CurrencyViewModel>()

    lateinit var model: BankAccountViewModel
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

        model = ViewModelProviders.of(this).get(BankAccountViewModel::class.java)
        etBankName.inputType = InputType.TYPE_NULL

        getCurrencies()
        if (NetworkingUtils.isNetworkConnected) {
            model.getBanksList()
        }

        observeBanksList()
        observeCreateBankAccountResponse()

        ivBack.setOnClickListener(this)
        btnSave.setOnClickListener(this)
        etBankNameLayout.setOnClickListener(this)

        llShowCurrency.setOnClickListener {
            currecnyViewModel.getAvailableCurrencies()
        }


    }

    private fun getCurrencies() {
        currecnyViewModel.currenciesLiveData.observe(this@CreateBankAccountActivity, Observer {
            if (it == null) return@Observer
            if (it.response == null) return@Observer
            currencies.clear()
            currencies = it.response as ArrayList<CurrenciesResponse>
            SelectCurrencyDialog().showDialog(
                this@CreateBankAccountActivity,
                currencies,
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
                        Log.d("SelectedPosition ", "in activity " + pos.toString())
                        Log.d(
                            "SelectedPosition ",
                            "in activity " + selectedItemInAdapter.toString()
                        )

                    }
                },
                selectedItemInAdapter
            )

        })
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
        model.banksLitsLiveData.observe(this, Observer {
            if (it?.response == null) return@Observer
            banksList.addAll(it.response!!)
        })
    }

    private fun observeCreateBankAccountResponse() {

        model.bankAccountLiveData.observe(this, Observer {
            if (it != null) {
                dialog?.dismiss()
                val intent = Intent()
                setResult(
                    CREATE_BANK_ACCOUNT_REQUEST_CODE,
                    intent
                ) // You can also send result without any data using setResult(int resultCode)
                finish()
            }
        })

        model.bankAccountError.observe(this, Observer {
            doToast(this@CreateBankAccountActivity, it.toString())
        })
    }

    private fun createBankAccount() {
        val request =
            CreateBankAccountRequest()
        request.let {

            it.name = etFullName.text.toString()
//            it.bankName = etBankName.text.toString()
            it.currencyId = selectedCurrencyItem
            it.number = etAccountNumber.text.toString()
            it.iban = etIBAN.text.toString()
            it.bankId = bankId

        }.apply {
            if (NetworkingUtils.isNetworkConnected) {
                dialog?.show()
                model.createBankAccount(request)
            } else
                Toast.makeText(
                    this@CreateBankAccountActivity,
                    getString(R.string.no_internet_connection),
                    Toast.LENGTH_SHORT
                ).show()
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
//        Log.e(TAG, "validate: " + checkIsLetterOrDigit(etIBAN.text))


        if (etAccountNumber.text.toString().trim().length < 10) {
            etAccountNumber.error = getString(R.string.min_10)
            return false
        }

        if (etAccountNumber.text.toString().trim().length > 60) {
            etAccountNumber.error = getString(R.string.max_60)
            return false
        }

        if (selectedCurrencyItem.isEmpty()) {
            Log.d("TestingCurrency", "currency validation" + selectedCurrencyItem.toString())
            doToast(this@CreateBankAccountActivity, getString(R.string.please_select_currency))
            etBanCurrency.requestFocus()
            etBanCurrency.error = getString(R.string.please_select_currency)
            return false
        }

        return true
    }

    private fun checkIsLetterOrDigit(text: Editable?): Boolean {
        if (text.toString() == null) // checks if the String is null {
            return false;
        val len = text!!.length
        for (i in 0 until len step 1) {
            // checks whether the character is neither a letter nor a digit
            // if it is neither a letter nor a digit then it will return false
            if ((!Character.isLetterOrDigit(text.toString().toCharArray()[i]))) {
                return false;
            }
        }
        return true;
    }


}
