package com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.reasonslist

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ListItemReassignReasonBinding
import com.shgardi.basecore.utils.setSafeOnClickListener

class ReassignAdapter(
    private val mContext: Context,
    private var list: List<ReassignReasonUiState.Reason>,
    private val whenItemSelected: () -> Unit
) : RecyclerView.Adapter<ReassignAdapter.Holder>() {


    inner class Holder(private val binding: ListItemReassignReasonBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val reason = list[position]
            binding.rb.apply {
                isChecked = reason.selected
                val colorRes = if (isChecked) R.color.yellow_orange else R.color.taupe
                buttonTintList = ContextCompat.getColorStateList(mContext, colorRes)
                setSafeOnClickListener {
                    selectReason(position)
                }
            }

            binding.title.text = reason.name

            binding.root.setSafeOnClickListener {
                selectReason(position)
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Synchronized
    private fun selectReason(position: Int) {
        list.forEachIndexed { index, reason ->
            reason.selected = index == position
        }
        notifyDataSetChanged()
        whenItemSelected.invoke()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ListItemReassignReasonBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(position)
    }

    fun getSelectedReasonId(): String? {
        return list.firstOrNull { it.selected }?.id
    }
}