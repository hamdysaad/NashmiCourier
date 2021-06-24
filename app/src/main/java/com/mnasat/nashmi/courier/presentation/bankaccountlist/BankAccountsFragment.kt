package com.mnasat.nashmi.courier.presentation.bankaccountlist

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.BankAccountsResponse
import com.mnasat.nashmi.courier.domain.models.responses.BankItem
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.addbankaccount.BankAccountViewModel
import com.mnasat.nashmi.courier.presentation.addbankaccount.CreateBankAccountActivity
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.utilis.*
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.fragment_bank_accounts.*
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber


const val CREATE_BANK_ACCOUNT_REQUEST_CODE = 1

class BankAccountsFragment : Fragment(), View.OnClickListener,
    BankAccountsAdapter.OnBankAccountAdapterListener {

    override fun onSetPrimary(position: Int, oldPosition: Int?, accountId: String?) {

    }

    override fun onClick(position: Int) {
    }

    @SuppressLint("NewApi")
    override fun onItemRemoved(position: Int, bankId: String?, isPrimary: Boolean?) {
        if (isPrimary!!) {
            context?.let { doToast(it, getString(R.string.cannot_delete_primary_account)) }
            return
        }

        activity?.let {
            DeleteBankAccountDialog().showDialog(
                it,
                object : DeleteBankAccountDialog.DeleteBankAccountDialogListener {
                    override fun onDialogConfirmed() {
                        dialog?.show()
                        deletedBankItemPosition = position
                        bankAccountViewModel.deleteBankAccount(bankId!!)
                    }
                })
        }

    }

    val bankAccountViewModel by viewModel<BankAccountViewModel>()
    private var bankAccountsAdapter: BankAccountsAdapter? = null
    private var layoutManager: RecyclerView.LayoutManager? = null
    private var bankAccountsList: ArrayList<BankItem> = ArrayList()
    private var deletedBankItemPosition = -1
    private var dialog: AlertDialog? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val rootView = inflater.inflate(R.layout.fragment_bank_accounts, container, false)
        rootView.layoutDirection = setAppViewDirection()
        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog = SpotsDialog.Builder().setCancelable(false).setTheme(R.style.CustomSpotDialog)
            .setContext(activity).build()

        activity?.onBackPressedDispatcher?.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController.popBackStack()
            (activity as MainActivity).navController.navigate(R.id.mainFragment)
        })

        initBankAccountList()
        btnAddAccount.setOnClickListener(this)

    }


    override fun onClick(v: View?) {
        when (v) {
            btnAddAccount -> {
                val intent = Intent(activity, CreateBankAccountActivity::class.java)
                this.startActivityForResult(intent, CREATE_BANK_ACCOUNT_REQUEST_CODE)
            }
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        if (NetworkingUtils.isNetworkConnected) {
            bankAccountViewModel.getBankAccounts()
        }
        observeGetBankAccountsLiveData()
        observeDeleteBankAccount()
    }


    private fun observeDeleteBankAccount() {
        bankAccountViewModel.message.observe(viewLifecycleOwner, Observer {
            if (it == STATUS_Failure) {
                dialog?.dismiss()
                Toast.makeText(activity, it, Toast.LENGTH_SHORT).show()
            }

        })
        bankAccountViewModel.deleteBankLiveData.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            dialog?.dismiss()
            if (it.status == STATUS_SUCCESS) {
                try {
                    if (bankAccountsList.isNotEmpty()) {
                        bankAccountsList.removeAt(deletedBankItemPosition)
                        bankAccountsAdapter!!.notifyItemRemoved(deletedBankItemPosition)
                    }
                } catch (e: IndexOutOfBoundsException) {
                    e.printStackTrace()
                }

            }
        })
    }


    private fun initBankAccountList() {
        layoutManager = LinearLayoutManager(activity)
        bankAccountsAdapter =
            activity?.let { BankAccountsAdapter(true, bankAccountsList, it, this) }
        rvBankAccounts.layoutManager = layoutManager
        rvBankAccounts.setHasFixedSize(true)
        rvBankAccounts.adapter = bankAccountsAdapter
    }

    private fun observeGetBankAccountsLiveData() {
        bankAccountViewModel.getBankAccountsLiveData.observe(viewLifecycleOwner, {
            when(it.status)
            {
                Status.SUCCESS->
                    handleBankAccountsResponse(it.data)
                Status.ERROR ->
                    it.message?.let { it1 -> doToast(requireContext(), it1,Toast.LENGTH_SHORT) }
                Status.LOADING -> TODO()
                Status.EMPTY -> TODO()
            }
        })
    }

    private fun handleBankAccountsResponse(bankAccountsResponse: BankAccountsResponse?) {
        if (bankAccountsResponse?.bankItems?.isEmpty() == true) {
            emptyViewContainer.visibility = View.VISIBLE
            rvBankAccounts.visibility = View.GONE
            Timber.d("items empty ")

        } else {
            Timber.d("items not empty ")
            bankAccountsList.clear()
            bankAccountsList.addAll(bankAccountsResponse?.bankItems!!)
            bankAccountsAdapter?.notifyDataSetChanged()
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CREATE_BANK_ACCOUNT_REQUEST_CODE) {
            try {
                Timber.d("onResult")
                Timber.d("OnActivityResult")
                if (NetworkingUtils.isNetworkConnected) {
                    bankAccountViewModel.getBankAccounts()
                }
            } catch (e: Exception) {

            }

        }
    }


}
