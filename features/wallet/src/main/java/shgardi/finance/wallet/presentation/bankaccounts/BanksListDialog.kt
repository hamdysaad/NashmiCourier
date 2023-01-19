package shgardi.finance.wallet.presentation.bankaccounts

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import androidx.recyclerview.widget.RecyclerView
import shgardi.finance.wallet.R
import shgardi.finance.wallet.domain.models.ActiveBankItem

class BanksListDialog : BanksListAdapter.OnBankListAdapterItemClick {

    override fun onBankListItemClick(bankName: String?, bankId: String?) {
        myListener!!.onBankListInteraction(bankName, bankId)
        dialog?.dismiss()
    }

    interface OnBanksListInteractListener {
        fun onBankListInteraction(bankName: String?, bankId: String?)
    }

    var dialog: Dialog? = null
    private var banksList: RecyclerView? = null
    var myListener: OnBanksListInteractListener? = null
    var context: Context? = null
    var adapter: BanksListAdapter? = null
    var id: Int = 1
    var banksArrayListData: ArrayList<ActiveBankItem> = ArrayList()

    fun showBanksDialog(
        activeBankItemData: List<ActiveBankItem>,
        activity: Activity,
        onBanksListInteractListener: OnBanksListInteractListener
    ) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.banks_list_layout)
        dialog?.setCancelable(true)

        banksList = dialog?.findViewById(R.id.banksList)
        banksList?.setHasFixedSize(true)
        banksList?.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(context, RecyclerView.VERTICAL, false)
        this.myListener = onBanksListInteractListener
        adapter = BanksListAdapter(banksArrayListData, this)
        banksList?.adapter = adapter

        banksArrayListData.clear()
        banksArrayListData.addAll(activeBankItemData)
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
