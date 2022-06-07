package com.mnasat.nashmi.courier.presentation.banklist

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.EditText
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BanksList
import com.mnasat.nashmi.courier.presentation.addbankaccount.BanksListAdapter

/**
 * Created by Shehab on 10/03/2018.
 */

class BanksListDialog : BanksListAdapter.OnBankListAdapterItemClick {

    override fun onBankListItemClick(bankName: String?, bankId: String?) {
        myListener!!.onBankListInteraction(bankName,bankId)
        dialog?.dismiss()
    }

    interface OnBanksListInteractListener {
        fun onBankListInteraction(bankName: String?,bankId: String?)
    }

    var dialog: Dialog? = null
    private var etSearch: EditText? = null
    private var banksList: androidx.recyclerview.widget.RecyclerView? = null
    var myListener: OnBanksListInteractListener? = null
    var context: Context? = null
    var adapter: BanksListAdapter? = null
    var id: Int = 1
    var banksArrayListData: ArrayList<BanksList> = ArrayList()

    fun showBanksDialog(banksListData: List<BanksList>, activity: Activity, onBanksListInteractListener: OnBanksListInteractListener) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.banks_list_layout)
        dialog?.setCancelable(true)

        etSearch = dialog?.findViewById(R.id.etSearch)
        banksList = dialog?.findViewById(R.id.banksList)
        banksList?.setHasFixedSize(true)
        banksList?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context, RecyclerView.VERTICAL, false)
        this.myListener = onBanksListInteractListener
        adapter = BanksListAdapter(banksArrayListData , this)
        banksList?.adapter = adapter

        banksArrayListData.clear()
        banksArrayListData.addAll(banksListData)
        adapter?.notifyDataSetChanged()
        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog?.show()
    }
}
