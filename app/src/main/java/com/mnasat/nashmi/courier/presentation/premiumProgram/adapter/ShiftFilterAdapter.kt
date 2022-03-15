package com.mnasat.nashmi.courier.presentation.premiumProgram.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemShiftFilterBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.ShiftFilter

class ShiftFilterAdapter(
    private val context: Context?,
    private val items: List<ShiftFilter>?,
    private val mCallback: ((ShiftFilter?) -> Unit)? = null,
) : RecyclerView.Adapter<ShiftFilterAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_shift_filter,
                parent,
                false
            )
        )
    }


    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {

        viewHolder.binding.apply {
            item=items?.get(position)
        }

        viewHolder.binding.root.setOnClickListener {
            mCallback?.invoke(items?.get(position))
        }
    }

    override fun getItemCount(): Int {
        return items?.size ?: 0
    }


    class ViewHolder(val binding: ItemShiftFilterBinding) :
        RecyclerView.ViewHolder(binding.root)


}