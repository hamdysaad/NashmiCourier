package com.mnasat.nashmi.courier.ui.fragment.bank_accounts

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.NonNull
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import atownsend.swipeopenhelper.SwipeOpenViewHolder
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.bank_account.get_bank_account.Item
import com.mnasat.nashmi.courier.utilis.hideBankAccountNumber
//import io.sentry.core.Sentry
import kotlinx.android.synthetic.main.item_bank_accounts.view.*
import java.util.*

class BankAccountsAdapter(var showDelete: Boolean, var bankAccountsList: ArrayList<Item>, var mContext: Context, var mListener: OnBankAccountAdapterListener) : RecyclerView.Adapter<BankAccountsAdapter.ViewHolder>() {


    interface OnBankAccountAdapterListener {
        fun onItemRemoved(position: Int, bankId: String?, isPrimary: Boolean?)
        fun onSetPrimary(position: Int, oldPosition: Int?, accountId: String?)
        fun onClick(position: Int)

    }

    var primaryAccountPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_bank_accounts, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvBankName.text = bankAccountsList[position].bankName
        holder.tvAccountNumber.text = hideBankAccountNumber(bankAccountsList[position].number!!)
        var isClicked = false

        if (showDelete) {
            holder.ivDelete.visibility = View.VISIBLE
            holder.ivPrimary.visibility = View.GONE
            holder.tvDeleteBank.visibility = View.VISIBLE

        } else {
            holder.ivDelete.visibility = View.GONE
            holder.ivPrimary.visibility = View.VISIBLE
            holder.tvDeleteBank.visibility = View.GONE
            if (bankAccountsList[position].isPrimary!!) {
                primaryAccountPosition = position
                holder.ivPrimary.setImageResource(R.drawable.ic_primary_active)
            } else {
                holder.ivPrimary.setImageResource(R.drawable.ic_primary_dimmed)
            }
        }


        holder.deleteButton.setOnClickListener {
            try {
                mListener.onItemRemoved(position, bankAccountsList[position].id!!, bankAccountsList[position].isPrimary)
                notifyDataSetChanged()
            } catch (e: IndexOutOfBoundsException) {
                e.printStackTrace()
            }
        }
        holder.ivDelete.setOnClickListener {
            var newPosition = 0
            newPosition = if (position == bankAccountsList.size) (position - 1) else position
            try {
                mListener.onItemRemoved(newPosition, bankAccountsList[newPosition].id, bankAccountsList[newPosition].isPrimary)
                notifyItemRemoved(newPosition)
                notifyDataSetChanged()
                Log.d("TestingDelete ", "Delete complete " + newPosition.toString())


            } catch (e: IndexOutOfBoundsException) {
                Log.d("TestingDelete ", "Delete catch " + newPosition.toString())

                e.printStackTrace()
            }
        }

        holder.setPrimaryBtn.setOnClickListener {
            var newPosition = 0
            newPosition = if (position == bankAccountsList.size) (position - 1) else position
            try {
                mListener.onSetPrimary(newPosition, primaryAccountPosition, bankAccountsList[newPosition].id!!)
                notifyDataSetChanged()
                Log.d("TestingDelete ", "primary success " + newPosition.toString())

            } catch (e: Exception) {
                Log.d("TestingDelete ", "primary catch " + newPosition.toString())

            }
        }

        holder.bankDetailsContainer.setOnClickListener {
            try {
                mListener.onClick(position)
            } catch (e: Exception) {
//                Sentry.captureException(e)
            }
        }

        holder.ivShowBank.setOnClickListener {
            if (isClicked) {
                isClicked = false
                holder.ivShowBank.setImageResource(R.drawable.ic_password_visible)
                holder.tvAccountNumber.text = hideBankAccountNumber(bankAccountsList[position].number!!)
            } else {
                isClicked = true
                holder.ivShowBank.setImageResource(R.drawable.ic_password_invisible)
                holder.tvAccountNumber.text = bankAccountsList[position].number
            }
        }
    }

    override fun getItemCount(): Int {
        return bankAccountsList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView), SwipeOpenViewHolder {

        val tvBankName: TextView = itemView.tvBankName
        val tvAccountNumber: TextView = itemView.tvAccountNumber
        val tvDeleteBank: TextView = itemView.tvDeleteBank

        //        val bankDetailsContainer: ConstraintLayout = itemView.bankDetailsContainer
        val bankDetailsContainer: LinearLayout = itemView.bankDetailsContainer
        val container: LinearLayout = itemView.container
        val setPrimaryBtn: ConstraintLayout = itemView.constraint_set_primary
        val deleteButton: ConstraintLayout = itemView.constraint_delete_btn_container
        val ivPrimary: ImageView = itemView.ivPrimary
        val ivShowBank: ImageView = itemView.ivShowBank
        val ivDelete: ImageView = itemView.ivDeleteAccount

        @NonNull
        override fun getSwipeView(): View {
            return bankDetailsContainer
        }

        @NonNull
        override fun getViewHolder(): RecyclerView.ViewHolder {
            return this
        }

        override fun getEndHiddenViewSize(): Float {
            return container.measuredWidth.toFloat()
        }

        override fun getStartHiddenViewSize(): Float {
            return 0f
        }

        override fun notifyStartOpen() {
            container.visibility = View.VISIBLE
        }

        override fun notifyEndOpen() {
            container.visibility = View.VISIBLE
        }


    }
}