package com.mnasat.nashmi.courier.presentation.bankaccountlist

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.Status.ERROR
import base.shgardi.basestructure.data_layer.Status.LOADING
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.BankAccountsResponse
import com.mnasat.nashmi.courier.domain.models.responses.BankItem
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.addbankaccount.BankAccountViewModel
import com.mnasat.nashmi.courier.presentation.addbankaccount.CreateBankAccountActivity
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.setAppViewDirection
import kotlinx.android.synthetic.main.bank_accounts_toolbar.*
import kotlinx.android.synthetic.main.fragment_bank_accounts.*
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber


const val CREATE_BANK_ACCOUNT_REQUEST_CODE = 1

class BankAccountsFragment : Fragment(), View.OnClickListener, BankAccountsAdapter.OnBankAccountAdapterListener {


    val resultLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // There are no request codes
                if (NetworkingUtils.isNetworkConnected) {
                    bankAccountViewModel.getBankAccounts()
                }
            }
        }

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
                        bankAccountViewModel.deleteBankAccount(bankId!!, position)
                    }
                })
        }

    }

    val bankAccountViewModel by viewModel<BankAccountViewModel>()
    private var bankAccountsAdapter: BankAccountsAdapter? = null
    private var layoutManager: RecyclerView.LayoutManager? = null
    private var bankAccountsList: ArrayList<BankItem> = ArrayList()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val rootView = inflater.inflate(R.layout.fragment_bank_accounts, container, false)
        rootView.layoutDirection = setAppViewDirection()
        return rootView
    }


    override fun onResume() {
        super.onResume()
        if (NetworkingUtils.isNetworkConnected) {
            bankAccountViewModel.getBankAccounts()
        }
      //  (activity as MainActivity).showOrHideToolbar(false)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        activity?.onBackPressedDispatcher?.addCallback(this, onBackPressed = {
//            (activity as MainActivity).navController.popBackStack()
////            (activity as MainActivity).navController.navigate(R.id.mainFragment)
//        })

        initBankAccountList()
        btnAddAccount.setOnClickListener(this)
        ibBack.setOnClickListener(this)
        ibAddAccount.setOnClickListener(this)
        if (NetworkingUtils.isNetworkConnected) {
            bankAccountViewModel.getBankAccounts()
        }
        observeGetBankAccountsLiveData()
        observeDeleteBankAccount()
    }


    override fun onClick(v: View?) {
        when (v) {
            btnAddAccount -> {
                CreateBankAccountActivity.startActivityForResult(
                    this.requireActivity(),
                    resultLauncher
                )
            }
            ibBack-> findNavController().popBackStack()
            ibAddAccount-> startActivity(Intent(requireContext(), CreateBankAccountActivity::class.java))
        }
    }



    private fun observeDeleteBankAccount() {

        bankAccountViewModel.deleteBankLiveData.observe(viewLifecycleOwner, {
            when (it.status) {
                Status.SUCCESS ->
                    deleteAccountFromAdapter(it.data!!)
                ERROR -> {
                    progress.visibility = View.GONE
                    if (it.message != null)
                        doToast(requireContext(), it.message!!, Toast.LENGTH_SHORT)
                    else
                        doToast(
                            requireContext(),
                            getText(R.string.anErrorOccured).toString(),
                            Toast.LENGTH_SHORT
                        )

                }
                LOADING -> progress.visibility = View.VISIBLE
            }
        })
    }

    private fun deleteAccountFromAdapter(position: Int) {
        progress.visibility = View.GONE
        if (bankAccountsList.isNotEmpty()) {
            bankAccountsList.removeAt(position)
            bankAccountsAdapter!!.notifyItemRemoved(position)
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        bank_accounts_toolbar.visibility = View.GONE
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
            when (it.status) {
                Status.SUCCESS ->
                    handleBankAccountsResponse(it.data)
                ERROR -> {
                    progress.visibility = View.GONE
                    it.message?.let { it1 -> doToast(requireContext(), it1, Toast.LENGTH_SHORT) }
                }
                LOADING -> progress.visibility = View.VISIBLE

            }
        })
    }

    private fun handleBankAccountsResponse(bankAccountsResponse: BankAccountsResponse?) {
        progress.visibility = View.GONE
        if (bankAccountsResponse?.bankItems?.isEmpty() == true) {
            emptyViewContainer.visibility = View.VISIBLE
            rvBankAccounts.visibility = View.GONE
            Timber.d("items empty ")

        } else {
            Timber.d("items not empty ")
            emptyViewContainer.visibility = View.GONE
            rvBankAccounts.visibility = View.VISIBLE
            bankAccountsList.clear()
            bankAccountsList.addAll(bankAccountsResponse?.bankItems!!)
            bankAccountsAdapter?.notifyDataSetChanged()
        }

    }


}
