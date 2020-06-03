package com.mnasat.nashmi.courier.ui.fragment.bank_accounts

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import atownsend.swipeopenhelper.SwipeOpenItemTouchHelper
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.bank_account.get_bank_account.Item
import com.mnasat.nashmi.courier.ui.activity.bank.BankAccountViewModel
import com.mnasat.nashmi.courier.ui.activity.bank.CreateBankAccount
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.dialogs.DeleteBankAccountDialog
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.STATUS_Failure
import com.mnasat.nashmi.courier.utilis.STATUS_SUCCESS
import com.mnasat.nashmi.courier.utilis.doToast
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.fragment_bank_accounts.*


const val CREATE_BANK_ACCOUNT_REQUEST_CODE = 1

class BankAccountsFragment : Fragment(), View.OnClickListener, BankAccountsAdapter.OnBankAccountAdapterListener {

    override fun onSetPrimary(position: Int, oldPosition: Int?, accountId: String?) {

        oldPrimaryAccountPosition = oldPosition!!
        newPrimaryAccountPosition = position
        model.setPrimaryBankAccount(accountId!!)
    }

    override fun onClick(position: Int) {
    }

    @SuppressLint("NewApi")
    override fun onItemRemoved(position: Int, bankId: String?, isPrimary: Boolean?) {
        if (isPrimary!!) {
            doToast(context!!, getString(R.string.cannot_delete_primary_account))
            return
        }
        DeleteBankAccountDialog().showDialog(activity!!, object : DeleteBankAccountDialog.DeleteBankAccountDialogListener {
            override fun onDialogConfirmed() {
                dialog?.show()
                deletedBankItemPosition = position
                model.deleteBankAccount(bankId!!)
            }
        })

    }


    private val TAG = BankAccountsFragment::class.java.simpleName
    private var listener: OnBankAccountsFragmentInteractionListener? = null
    lateinit var model: BankAccountViewModel
    private var bankAccountsAdapter: BankAccountsAdapter? = null
    private var layoutManager: RecyclerView.LayoutManager? = null
    private var helper: SwipeOpenItemTouchHelper? = null
    private var bankAccountsList: ArrayList<Item> = ArrayList()
    private var deletedBankItemPosition = -1
    private var dialog: AlertDialog? = null
    private var oldPrimaryAccountPosition = -1
    private var newPrimaryAccountPosition = -1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_bank_accounts, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog = SpotsDialog.Builder().setCancelable(false).setTheme(R.style.CustomSpotDialog).setContext(activity).build()

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
        })


        initBankAccountList()
        btnAddAccount.setOnClickListener(this)


        //fot testing showing dialogFragmentTransferStatus dialog
//        val dialogFragmentTransferStatus =
//                DialogFragmentTransferStatus.newInstance();
//        val bundle: Bundle =  Bundle()
//        bundle.putString(TRANSFER_STATUS, TRANSFER_DONE)
////        bundle.putString(TRANSFER_STATUS, TRANSFER_FAILED)
//        dialogFragmentTransferStatus.arguments = bundle
//        dialogFragmentTransferStatus.show(childFragmentManager,
//                DialogFragmentTransferStatus::javaClass.name)

//        fot testing showing dialogFragmentDeleteAccount dialog
//        val dialogFragmentDeleteAccount =
//                DialogFragmentDeleteAccount.newInstance();
//        dialogFragmentDeleteAccount.show(childFragmentManager,
//                DialogFragmentDeleteAccount::javaClass.name)


    }


    override fun onClick(v: View?) {
        when (v) {
            btnAddAccount -> {
                val intent = Intent(activity, CreateBankAccount::class.java)
                this.startActivityForResult(intent, CREATE_BANK_ACCOUNT_REQUEST_CODE)
            }
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        model = ViewModelProviders.of(this).get(BankAccountViewModel::class.java)


        observeGetBankAccountsLiveData()
        observeDeleteBankAccount()
        observeSetPrimaryBankAccount()


    }


    private fun observeDeleteBankAccount() {
        model.message.observe(viewLifecycleOwner, Observer {
            if (it == STATUS_Failure) {
                dialog?.dismiss()
                Toast.makeText(activity, it, Toast.LENGTH_SHORT).show()
            }

        })
        model.deleteBankLiveData.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            dialog?.dismiss()
            if (it.status == STATUS_SUCCESS) {
                try {
                    bankAccountsList.removeAt(deletedBankItemPosition)
                    bankAccountsAdapter!!.notifyItemRemoved(deletedBankItemPosition)
                } catch (e: java.lang.Exception) {
                }

            }
        })
    }


    private fun observeSetPrimaryBankAccount() {
        model.primaryLiveData.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            if (oldPrimaryAccountPosition == bankAccountsList.size) return@Observer

            if (it.status == STATUS_SUCCESS) {
                if (oldPrimaryAccountPosition != -1) {
                    bankAccountsList[oldPrimaryAccountPosition].isPrimary = false
                    bankAccountsAdapter!!.notifyItemChanged(oldPrimaryAccountPosition)
                }
                bankAccountsList[newPrimaryAccountPosition].isPrimary = true
                bankAccountsAdapter!!.notifyItemChanged(newPrimaryAccountPosition)
            }
        })
    }

    private fun initBankAccountList() {
        layoutManager = LinearLayoutManager(activity)
        bankAccountsAdapter = BankAccountsAdapter(true, bankAccountsList, activity!!, this)
        rvBankAccounts.layoutManager = layoutManager
        rvBankAccounts.setHasFixedSize(true)
        rvBankAccounts.adapter = bankAccountsAdapter
        helper = SwipeOpenItemTouchHelper(SwipeOpenItemTouchHelper.SimpleCallback(
                SwipeOpenItemTouchHelper.END or SwipeOpenItemTouchHelper.START))
        helper?.attachToRecyclerView(rvBankAccounts)
        helper?.setCloseOnAction(false)
    }

    private fun observeGetBankAccountsLiveData() {
        model.getBankAccountsLiveData.observe(viewLifecycleOwner, Observer {
            if (it != null && it.response != null) {
                if (it.response.items.isEmpty()) {
                    emptyViewContainer.visibility = View.VISIBLE
                    rvBankAccounts.visibility = View.GONE
                } else {
                    bankAccountsList.clear()
                    bankAccountsList.addAll(it.response.items)
                    bankAccountsAdapter?.notifyDataSetChanged()
                }
            }
        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CREATE_BANK_ACCOUNT_REQUEST_CODE) {
            try {
                Log.d(TAG, "OnActivityResult")
                if (NetworkingUtils.isNetworkConnected) {
                    model.getBankAccounts()
                }
            } catch (e: Exception) {

            }

        }
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setMarginBetweenToolbarAndFrag()
        (activity as MainActivity).setToolbarTitle(getString(R.string.bank_account))
        (activity as MainActivity).setNotificationIcon(R.drawable.ic_add_bank_account)
        MainActivity.isBankAccountFragment = true
        if (NetworkingUtils.isNetworkConnected) {
            model.getBankAccounts()
        }
    }

    override fun onStop() {
        super.onStop()
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
        (activity as MainActivity).setNotificationIcon(R.drawable.ic_nav_bell)

        MainActivity.isBankAccountFragment = false
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnBankAccountsFragmentInteractionListener) {
            listener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }


    interface OnBankAccountsFragmentInteractionListener {
        fun onBankAccountsFragmentInteraction()
    }

}
