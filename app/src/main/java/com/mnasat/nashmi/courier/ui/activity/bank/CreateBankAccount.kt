package com.mnasat.nashmi.courier.ui.activity.bank

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.BankAccountModel
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.isInternetConnected
import com.mnasat.nashmi.courier.utilis.showErrorToast
import kotlinx.android.synthetic.main.activity_create_bank_account.*
import android.content.Intent
import com.mnasat.nashmi.courier.ui.fragment.bank_accounts.BankAccountsFragment
import com.mnasat.nashmi.courier.ui.fragment.bank_accounts.CREATE_BANK_ACCOUNT_REQUEST_CODE


class CreateBankAccount : AppCompatActivity(), View.OnClickListener {


    lateinit var model: BankAccountViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_bank_account)
        model = ViewModelProviders.of(this).get(BankAccountViewModel::class.java)

        observeCreateBankAccountResponse()

        ivBack.setOnClickListener(this)
        btnSave.setOnClickListener(this)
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
        }
    }

    private fun observeCreateBankAccountResponse(){
        model.bankAccountLiveData.observe(this, Observer {
            if (it!= null){
                val intent = Intent()
                setResult(CREATE_BANK_ACCOUNT_REQUEST_CODE, intent) // You can also send result without any data using setResult(int resultCode)
                finish()
            }
        })
    }

    private fun createBankAccount() {
        val request = BankAccountModel()
        request.let {

            it.name = etFullName.text.toString()
            it.bankName = etBankName.text.toString()
            it.number = etAccountNumber.text.toString()
            it.iban = etIBAN.text.toString()

        }.apply {
            if (NetworkingUtils.isNetworkConnected)
                model.createBankAccount(request)
            else
                Toast.makeText(this@CreateBankAccount, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }
    }

    private fun validate(): Boolean {
        if (!isInternetConnected(this)) {
            showErrorToast(this, getString(R.string.no_internet_connection))
            return false
        }

        if (etFullName.text.toString().length < 15) {
            etFullName.error = getString(R.string.min)
            return false
        }

        if (etFullName.text.toString().length > 100) {
            etFullName.error = getString(R.string.max)
            return false
        }
        if (etBankName.text.toString().length < 15) {
            etBankName.error = getString(R.string.min)
            return false
        }

        if (etBankName.text.toString().length > 100) {
            etBankName.error = getString(R.string.max)
            return false
        }

        if (etIBAN.text.toString().length < 15) {
            etIBAN.error = getString(R.string.min)
            return false
        }

        if (etIBAN.text.toString().length > 30) {
            etIBAN.error = getString(R.string.max_30)
            return false
        }

        if (etAccountNumber.text.toString().length < 15) {
            etAccountNumber.error = getString(R.string.min)
            return false
        }

        if (etAccountNumber.text.toString().length > 60) {
            etAccountNumber.error = getString(R.string.max_60)
            return false
        }

        return true
    }

}
