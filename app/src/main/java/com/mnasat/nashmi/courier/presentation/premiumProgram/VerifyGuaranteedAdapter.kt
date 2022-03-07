package com.mnasat.nashmi.courier.presentation.premiumProgram

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemPremiumProgramBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeConfigurationItem
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

class VerifyGuaranteedAdapter(
    private val context: Context?,
    private val items: List<GuaranteeConfigurationItem>,
) : RecyclerView.Adapter<VerifyGuaranteedAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_premium_program,
                parent,
                false
            )
        )
    }


    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {

        viewHolder.binding.apply {
//            item = items[position]
//            if (getAppLanguage() == "en") {
//                tvTitle.text = item.name?.en
//                tvTitle.text = item.description?.en
//            } else {
//                tvTitle.text = item.name?.ar
//                tvTitle.text = item.description?.ar
//            }
        }
    }

    override fun getItemCount(): Int {
//        return items.size
        return 4
    }


    class ViewHolder(val binding: ItemPremiumProgramBinding) :
        RecyclerView.ViewHolder(binding.root)


}