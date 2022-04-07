package com.mnasat.nashmi.courier.presentation.premiumProgram.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemPremiumShiftBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.activity.ShiftDetailsActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShiftUIState
import timber.log.Timber

class AllShiftsPremiumAdapter(
    private val context: Context?,
    private var items: List<PremiumShiftUIState>? = emptyList(),
    var mCallback: ((PremiumShiftUIState?) -> Unit)? = null
) : RecyclerView.Adapter<AllShiftsPremiumAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_premium_shift,
                parent,
                false
            )
        )
    }


    fun filter(newList: List<PremiumShiftUIState>?) {
        items = newList
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {

        viewHolder.binding.apply {
            item = items?.get(position)
            ivInfo.setOnClickListener { mCallback?.invoke(item) }
            btnDetails.setOnClickListener {
                items?.get(position)?.id?.let {
                    Timber.d("ShiftId $it")
                    ShiftDetailsActivity.start(context, it)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items?.size ?: 0
    }


    class ViewHolder(val binding: ItemPremiumShiftBinding) :
        RecyclerView.ViewHolder(binding.root)


}