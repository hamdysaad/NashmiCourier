package com.mnasat.nashmi.courier.presentation.selectBankAccount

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
import androidx.core.os.bundleOf
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import atownsend.swipeopenhelper.SwipeOpenItemTouchHelper
import base.shgardi.basestructure.data_layer.Status.*
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.BankAccountsResponse
import com.mnasat.nashmi.courier.domain.models.responses.BankItem
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.addbankaccount.BankAccountViewModel
import com.mnasat.nashmi.courier.presentation.addbankaccount.CreateBankAccountActivity
import com.mnasat.nashmi.courier.presentation.bankaccountlist.BankAccountsAdapter
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.utiles.BANK_ALAHLI_ID
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import kotlinx.android.synthetic.main.fragment_bank_accounts.*
import org.koin.androidx.viewmodel.ext.android.viewModel


class SelectAccountFragment : BaseFragment(), BankAccountsAdapter.OnBankAccountAdapterListener {
    private var bankAccountsAdapter: BankAccountsAdapter? = null
    private var layoutManager: RecyclerView.LayoutManager? = null
    private var bankAccountsList: ArrayList<BankItem> = ArrayList()
    private val bankAccountViewModel: BankAccountViewModel by viewModel()
    private var helper: SwipeOpenItemTouchHelper? = null

    private var oldPrimaryAccountPosition = -1
    private var newPrimaryAccountPosition = -1

    val resultLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == Activity.RESULT_OK) {
                // There are no request codes
                if (NetworkingUtils.isNetworkConnected) {
                    bankAccountViewModel.getBankAccounts()
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_select_account, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initBankAccountList()
        observeGetBankAccountsLiveData()
        observeSetPrimaryBankAccount()
        btnAddAccount.setOnClickListener {
            CreateBankAccountActivity.startActivityForResult(
                this.requireActivity(),
                resultLauncher
            )

//            requireActivity().startActivity(
//                Intent(
//                    requireContext(),
//                    CreateBankAccountActivity::class.java
//                )
//            )
        }

    }

    private fun initBankAccountList() {
        layoutManager = LinearLayoutManager(activity)
        bankAccountsAdapter = BankAccountsAdapter(false, bankAccountsList, requireActivity(), this)
        rvBankAccounts.layoutManager = layoutManager
        rvBankAccounts.setHasFixedSize(true)
        rvBankAccounts.adapter = bankAccountsAdapter
        helper = SwipeOpenItemTouchHelper(
            SwipeOpenItemTouchHelper.SimpleCallback(
                SwipeOpenItemTouchHelper.END or SwipeOpenItemTouchHelper.START
            )
        )
        helper?.attachToRecyclerView(rvBankAccounts)
        helper?.setCloseOnAction(false)

    }

    private fun observeSetPrimaryBankAccount() {
        bankAccountViewModel.setBankAccountAsPrimaryLiveData.observe(viewLifecycleOwner, {
            when (it.status) {
                SUCCESS ->
                    changeAddressAsPrimary()
                ERROR -> {
                    hideDialogLoading()
                    it.message?.let { it1 -> doToast(requireContext(), it1, Toast.LENGTH_SHORT) }
                }
                LOADING ->
                    showDialogLoading()
                EMPTY -> TODO()
            }
        })
    }

    private fun changeAddressAsPrimary() {
        hideDialogLoading()
        if (oldPrimaryAccountPosition == bankAccountsList.size) return
        if (oldPrimaryAccountPosition != -1) {
            bankAccountsList[oldPrimaryAccountPosition].isPrimary = false
            bankAccountsAdapter!!.notifyItemChanged(oldPrimaryAccountPosition)
            bankAccountsAdapter!!.notifyDataSetChanged()
        }
        bankAccountsList[newPrimaryAccountPosition].isPrimary = true
        bankAccountsAdapter!!.notifyItemChanged(newPrimaryAccountPosition)
        bankAccountsAdapter!!.notifyDataSetChanged()

    }

    private fun observeGetBankAccountsLiveData() {
        bankAccountViewModel.getBankAccounts()
        bankAccountViewModel.getBankAccountsLiveData.observe(viewLifecycleOwner, {
            hideDialogLoading()
            when (it.status) {
                LOADING -> showDialogLoading()
                SUCCESS -> handleBankAccountsResponse(it.data)
                else -> {
                    it.message?.let { it1 -> doToast(requireContext(), it1, Toast.LENGTH_SHORT) }
                }
            }

        })
    }

    private fun handleBankAccountsResponse(bankAccounts: BankAccountsResponse?) {
        if (bankAccounts?.bankItems?.isEmpty() == true) {
            emptyViewContainer.visibility = View.VISIBLE
            rvBankAccounts.visibility = View.GONE
        } else {
            bankAccountsList.clear()
            bankAccounts!!.bankItems?.let { it1 -> bankAccountsList.addAll(it1) }
            bankAccountsAdapter?.notifyDataSetChanged()
        }
    }

    override fun onItemRemoved(position: Int, bankId: String?, isPrimary: Boolean?) {

    }

    override fun onSetPrimary(position: Int, oldPosition: Int?, accountId: String?) {
        oldPrimaryAccountPosition = oldPosition!!
        newPrimaryAccountPosition = position
        bankAccountViewModel.setPrimaryBankAccount(accountId!!)
    }


    override fun onClick(position: Int) {
        try {
            if (bankAccountsList.isNotEmpty()) {
                if (bankAccountsList[position].bankId != BANK_ALAHLI_ID) {
                    doToast(requireContext(), getString(R.string.only_alahli_supported))
                    return
                }
                val bundle = bundleOf("chosenBank" to bankAccountsList[position])
                (activity as MainActivity).navController.navigate(
                    R.id.confirmTransactionFragment,
                    bundle
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (e: IndexOutOfBoundsException) {
            e.printStackTrace()
        }

    }

    @SuppressLint("MissingSuperCall")
    override fun onResume() {
        super.onResume()
        bankAccountViewModel.getBankAccounts()
    }

}
