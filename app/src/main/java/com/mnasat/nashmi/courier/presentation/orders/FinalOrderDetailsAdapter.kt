package com.mnasat.nashmi.courier.presentation.orders

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.image_url.imageCatalogUrl
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemPremiumShiftBinding
import com.mnasat.nashmi.courier.databinding.LayoutNewOrderItemBinding
import com.mnasat.nashmi.courier.presentation.models.CustomOrderItemHandler
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.AllShiftsPremiumAdapter
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import kotlinx.android.synthetic.main.layout_new_order_item.view.*

class FinalOrderDetailsAdapter(
    var orderItems: MutableList<CustomOrderItemHandler>,
    var mContext: Context,
    var isAccepted: Boolean = true
) : RecyclerView.Adapter<FinalOrderDetailsAdapter.ViewHolder>() {

    companion object {
        val TAG = FinalOrderDetailsAdapter::class.simpleName
    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.layout_new_order_item,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = orderItems[position]
        holder.binding.model = item

    }

    override fun getItemCount(): Int {
        return orderItems.size
    }


    class ViewHolder(val binding: LayoutNewOrderItemBinding) :
        RecyclerView.ViewHolder(binding.root)


}