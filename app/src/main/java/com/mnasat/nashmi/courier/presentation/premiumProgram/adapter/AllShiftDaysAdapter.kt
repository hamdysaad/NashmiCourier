package com.mnasat.nashmi.courier.presentation.premiumProgram.adapter

import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemShiftDayBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.DayUiState
import com.mnasat.nashmi.courier.presentation.premiumProgram.utils.getNumLocalization

class AllShiftDaysAdapter(
    private val context: Context?,
    private var items: List<DayUiState?>? = emptyList(),
    var mCallback: ((DayUiState?) -> Unit)? = null
) : RecyclerView.Adapter<AllShiftDaysAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_shift_day,
                parent,
                false
            )
        )
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {

        viewHolder.binding.apply {
            item = items?.get(position)

            item?.dayName =
                context?.getString(R.string.day_word).plus("  ${getNumLocalization(position + 1)}")

            tvDayNum.text = item?.dayName ?: ""

            item?.dayNum = position + 1

            root.setOnClickListener { mCallback?.invoke(item) }
        }
    }

    override fun getItemCount(): Int {
        return items?.size ?: 0
    }

    class ViewHolder(val binding: ItemShiftDayBinding) :
        RecyclerView.ViewHolder(binding.root)


}