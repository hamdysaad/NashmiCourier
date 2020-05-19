package com.mnasat.nashmi.courier.ui.activity.bank

import android.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.BankAccountModel
import kotlinx.android.synthetic.main.activity_create_bank_account.*
import android.content.Intent
import android.text.InputType
import com.mnasat.nashmi.courier.model.banks_list.Response
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.dialogs.BanksListDialog
import com.mnasat.nashmi.courier.ui.fragment.bank_accounts.CREATE_BANK_ACCOUNT_REQUEST_CODE
import com.mnasat.nashmi.courier.ui.fragment.hegazy.dialogs.DialogFragmentDeleteAccount
import com.mnasat.nashmi.courier.ui.fragment.hegazy.dialogs.DialogFragmentTransferStatus
import com.mnasat.nashmi.courier.utilis.*
import dmax.dialog.SpotsDialog


class CreateBankAccount : BaseActivity(), View.OnClickListener, BanksListDialog.OnBanksListInteractListener {

    override fun onBankListInteraction(bankName: String, bankId: String) {
        etBankName.setText(bankName)
        this.bankId = bankId
    }

    lateinit var model: BankAccountViewModel
    private var banksList: ArrayList<Response> = ArrayList()
    private var bankId = ""
    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_bank_account)
        dialog = SpotsDialog.Builder().setCancelable(false).setTheme(R.style.CustomSpotDialog).setContext(this).build()

        model = ViewModelProviders.of(this).get(BankAccountViewModel::class.java)
        etBankName.inputType = InputType.TYPE_NULL




        if (NetworkingUtils.isNetworkConnected){
            model.getBanksList()
        }

        observeBanksList()
        observeCreateBankAccountResponse()

        ivBack.setOnClickListener(this)
        btnSave.setOnClickListener(this)
        etBankName.setOnClickListener(this)


        //fot testing showing dialogFragmentTransferStatus dialog
        val dialogFragmentTransferStatus =
                DialogFragmentTransferStatus.newInstance();
        val bundle: Bundle =  Bundle()
//        bundle.putString(TRANSFER_STATUS, TRANSFER_DONE)
        bundle.putString(TRANSFER_STATUS, TRANSFER_FAILED)
        dialogFragmentTransferStatus.arguments = bundle
        dialogFragmentTransferStatus.show(supportFragmentManager,
                DialogFragmentTransferStatus::javaClass.name)

        //fot testing showing dialogFragmentDeleteAccount dialog
//        val dialogFragmentDeleteAccount =
//                DialogFragmentDeleteAccount.newInstance();
//        dialogFragmentDeleteAccount.show(supportFragmentManager,
//                DialogFragmentDeleteAccount::javaClass.name)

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
            etBankName -> {
                val dialog = BanksListDialog()
                dialog.showBanksDialog(banksList, this, this)
            }
        }
    }


    private fun observeBanksList() {
        model.banksLitsLiveData.observe(this, Observer {
            if (it == null || it.response == null) return@Observer
            banksList.addAll(it.response)
        })
    }

    private fun observeCreateBankAccountResponse() {
        model.bankAccountLiveData.observe(this, Observer {
            if (it != null) {
                dialog?.dismiss()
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
//            it.bankName = etBankName.text.toString()
            it.number = etAccountNumber.text.toString()
            it.iban = etIBAN.text.toString()
            it.bankId = bankId

        }.apply {
            if (NetworkingUtils.isNetworkConnected) {
                dialog?.show()
                model.createBankAccount(request)
            }else
                Toast.makeText(this@CreateBankAccount, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }
    }

    private fun validate(): Boolean {
        if (!isInternetConnected(this)) {
            showErrorToast(this, getString(R.string.no_internet_connection))
            return false
        }

        if (etFullName.text.toString().trim().length < 15) {
            etFullName.error = getString(R.string.min)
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



        if (etIBAN.text.toString().trim().length < 15) {
            etIBAN.error = getString(R.string.min)
            return false
        }

        if (etIBAN.text.toString().trim().length > 30) {
            etIBAN.error = getString(R.string.max_30)
            return false
        }

        if (etAccountNumber.text.toString().trim().length < 8) {
            etAccountNumber.error = getString(R.string.min_8)
            return false
        }

        if (etAccountNumber.text.toString().trim().length > 60) {
            etAccountNumber.error = getString(R.string.max_60)
            return false
        }

        return true
    }

}
