package com.mnasat.nashmi.courier.presentation.premiumProgram

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemPremiumProgramBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.GuaranteeConfigurationType
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeConfigurationItem
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import com.mnasat.nashmi.courier.presentation.utiles.identityURL
import com.mnasat.nashmi.courier.presentation.utiles.setImage

class VerifyGuaranteedAdapter(
    private val context: Context?,
    private val items: List<GuaranteeConfigurationItem>?,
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
            val item = items?.get(position)
            if (item?.meetRequired == true) {
                btnAchieved.visibility = View.VISIBLE
            } else
                btnFailed.visibility = View.VISIBLE

            tvTitle.text = item?.getName()
            tvDescription.text = item?.getDescription()

            when (item?.guaranteeConfigurationType) {
                GuaranteeConfigurationType.CompletedOrder.type ->
                    context?.let {
                        Glide
                            .with(it)
                            .load(item.iconUrl)
                            .placeholder(GuaranteeConfigurationType.CompletedOrder.placeHolder)
                            .into(ivIcon)
                    }

                GuaranteeConfigurationType.ORDER.type ->
                    context?.let {
                        Glide
                            .with(it)
                            .load(item.iconUrl)
                            .placeholder(GuaranteeConfigurationType.ORDER.placeHolder)
                            .into(ivIcon)
                    }
            }
        }
    }

    override fun getItemCount(): Int {
        return items?.size!!
    }


    class ViewHolder(val binding: ItemPremiumProgramBinding) :
        RecyclerView.ViewHolder(binding.root)


}