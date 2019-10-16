package com.mnasat.nashmi.courier.ui.fragment.bank_accounts

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.NonNull
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import atownsend.swipeopenhelper.SwipeOpenViewHolder
import com.makeramen.roundedimageview.RoundedImageView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.bank_account.get_bank_account.Item
import kotlinx.android.synthetic.main.item_bank_accounts.view.*
import java.util.ArrayList

class BankAccountsAdapter (var bankAccountsList: ArrayList<Item>, var mListener: OnBankAccountAdapterListener) : RecyclerView.Adapter<BankAccountsAdapter.ViewHolder>(){

    interface OnBankAccountAdapterListener {
        fun onItemRemoved(position: Int,bankId: String)
//        fun onBankTextItemClick(holder: ViewHolder,position: Int)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_bank_accounts, parent, false)

        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvBankName.text = bankAccountsList[position].bankName
        holder.tvAccountNumber.text = bankAccountsList[position].number

        holder.itemView.setOnClickListener {
            mListener.onItemRemoved(position,bankAccountsList[position].id)
        }


    }

    override fun getItemCount(): Int {
        return bankAccountsList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView), SwipeOpenViewHolder {

        val tvBankName: TextView = itemView.tvBankName
        val tvAccountNumber: TextView = itemView.tvAccountNumber
        val bankDetailsContainer: ConstraintLayout = itemView.bankDetailsContainer
        val deleteButton: ConstraintLayout = itemView.constraint_delete_btn_container

        @NonNull
        override fun getSwipeView(): View {
            return bankDetailsContainer
        }

        @NonNull
        override fun getViewHolder(): RecyclerView.ViewHolder {
            return this
        }

        override fun getEndHiddenViewSize(): Float {

            return deleteButton.measuredWidth.toFloat()
        }

        override fun getStartHiddenViewSize(): Float {
            return 0f
        }

        override fun notifyStartOpen() {
            deleteButton.visibility = View.GONE
        }

        override fun notifyEndOpen() {
            deleteButton.visibility = View.VISIBLE
        }
    }
}