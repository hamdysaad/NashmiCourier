package com.mnasat.nashmi.courier.ui.fragment.bank_accounts

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.bank.CreateBankAccount
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import kotlinx.android.synthetic.main.fragment_bank_accounts.*
import android.widget.Toast


const val CREATE_BANK_ACCOUNT_REQUEST_CODE = 1
class BankAccountsFragment : Fragment(), View.OnClickListener {


    private var listener: OnBankAccountsFragmentInteractionListener? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_bank_accounts, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as MainActivity).setMarginBetweenToolbarAndFrag()

        btnAddAccount.setOnClickListener(this)
    }



    override fun onClick(v: View?) {
        when(v){
            btnAddAccount ->{
                val intent = Intent(activity,CreateBankAccount::class.java)
                startActivityForResult(intent,CREATE_BANK_ACCOUNT_REQUEST_CODE)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CREATE_BANK_ACCOUNT_REQUEST_CODE) {
           Toast.makeText(activity,"Data Updated",Toast.LENGTH_LONG).show()
        }
    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.bank_account))
    }

    override fun onStop() {
        super.onStop()
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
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
