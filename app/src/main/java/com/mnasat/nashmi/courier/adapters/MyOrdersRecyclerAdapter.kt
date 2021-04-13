package com.mnasat.nashmi.courier.adapters

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.constraintlayout.widget.ConstraintLayout
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.model.my_orders.Item
import com.mnasat.nashmi.courier.model.my_orders.Response
import com.mnasat.nashmi.courier.utilis.DateUtils.convertDateToDay
import com.mnasat.nashmi.courier.utilis.DateUtils.convertDateToMonth
import kotlinx.android.synthetic.main.my_orders_list_item.view.*
import kotlinx.android.synthetic.main.my_wallet_list_item.view.tvPrice
import java.util.ArrayList

/**
 * Created by shehab on 1/29/2018.
 */
const val ORDER_SUBMITTED = "1"
const val ORDER_ASSIGNING = "2"
const val ORDER_ACCEPTED = "3"
const val ORDER_PICKING_UP = "4"
const val ORDER_DELIVERING = "5"
const val ORDER_DELIVERED = "6"
const val ORDER_CANCELLED = "7"
const val ORDER_CANCELLED_BY_SYSTEM = "8"
const val ORDER_CANCELLED_BY_SUPPORT = "9"
const val EXTRA_FEES = 3
const val ORDER_PACKAGE = 2


class MyOrdersRecyclerAdapter(var myOrderList: ArrayList<Item>, var mContext: Context, var mListener: OnItemClickListener) : RecyclerView.Adapter<MyOrdersRecyclerAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.my_orders_list_item, parent, false)

        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        when (myOrderList[position].orderType) {
            ORDER_PACKAGE -> setRootAndDateBackground(holder,R.drawable.my_orders_cell_international_yellow_bg,R.drawable.date_rounded_orange_corners)
            EXTRA_FEES -> setRootAndDateBackground(holder,R.drawable.my_orders_cell_darkpink_bg,R.drawable.date_rounded_darkpink_corners)
            OrderType.MERCHANT -> setRootAndDateBackground(holder,R.drawable.my_orders_cell_merchant_bg,R.drawable.date_rounded_merchant_corners)
            OrderType.FOOD -> setRootAndDateBackground(holder,R.drawable.my_orders_cell_food_bg,R.drawable.date_rounded_food_corners)
            OrderType.PHARMACY -> setRootAndDateBackground(holder,R.drawable.my_orders_cell_pharmacy_bg,R.drawable.date_rounded_pharmacy_corners)
            OrderType.GROCERY -> setRootAndDateBackground(holder,R.drawable.my_orders_cell_grocery_bg,R.drawable.date_rounded_grocery_corners)
            else -> setRootAndDateBackground(holder,R.drawable.my_orders_cell_yellow_bg,R.drawable.date_rounded_corners)
        }

        holder.tvName.text = myOrderList[position].orderNumber
        holder.tvPrice.text = myOrderList[position].finalTotal.toString().plus(" ").plus(mContext.getString(R.string.sar))
        holder.tvPickUp.text = when(myOrderList[position].orderType){
            OrderType.PHARMACY -> mContext.getString(R.string.nearest_pharmacy)
            OrderType.GROCERY -> mContext.getString(R.string.nearest_pharmacy)
            else -> myOrderList[position].pickupDetails
        }
        holder.tvDistination.text = myOrderList[position].handleDropOffDetails()
        holder.tvRecived.text = setOrderStatusText(myOrderList[position].orderStatus.toString(), mContext)

        val ORDER_STATUS = myOrderList[position].orderStatus.toString()
        if (ORDER_STATUS == ORDER_CANCELLED || ORDER_STATUS == ORDER_CANCELLED_BY_SYSTEM || ORDER_STATUS == ORDER_CANCELLED_BY_SUPPORT)
            holder.ivStatusIcon.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_cancel))
        else
            holder.ivStatusIcon.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_recived))

        if (myOrderList[position].createdAt != null) {
            holder.tvDateDay.text = convertDateToDay(myOrderList[position].createdAt)
            holder.tvDateMonth.text = convertDateToMonth(myOrderList[position].createdAt)
        }

        holder.itemView.setOnClickListener {
            mListener.onMyOrderItemClick(position)
        }
    }


    override fun getItemCount(): Int {
        return myOrderList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDateDay: TextView = itemView.tvDateDay
        val tvDateMonth: TextView = itemView.tvDateMonth
        val tvName: TextView = itemView.tvName
        val tvPickUp: TextView = itemView.tvPickUp
        val tvDistination: TextView = itemView.tvDistination
        val tvRecived: TextView = itemView.tvRecived
        val tvPrice: TextView = itemView.tvPrice
        val ivStatusIcon: ImageView = itemView.ivStatusIcon
        val root: ConstraintLayout = itemView.root
        val dateContainer: ConstraintLayout = itemView.dateContainer
    }

    interface OnItemClickListener {
        fun onMyOrderItemClick(position: Int)
    }


    private fun setOrderStatusText(orderStatus: String, mContext: Context): String {
        when (orderStatus) {
            ORDER_SUBMITTED ->
                return mContext.getString(R.string.order_submit)
            ORDER_ASSIGNING ->
                return mContext.getString(R.string.order_assiging)
            ORDER_PICKING_UP ->
                return mContext.getString(R.string.order_picking_up)
            ORDER_ACCEPTED ->
                return mContext.getString(R.string.order_is_accepted)
            ORDER_DELIVERING ->
                return mContext.getString(R.string.order_delivering)
            ORDER_DELIVERED ->
                return mContext.getString(R.string.order_delivered)
            ORDER_CANCELLED ->
                return mContext.getString(R.string.order_cancelled)
            ORDER_CANCELLED_BY_SYSTEM ->
                return mContext.getString(R.string.order_cancelled_by_system)
            ORDER_CANCELLED_BY_SUPPORT ->
                return mContext.getString(R.string.order_cancelled_by_support)
            else ->
                return ""
        }
    }

    private fun setRootAndDateBackground(holder: ViewHolder,@DrawableRes rootDrawableId: Int,@DrawableRes dateDrawableId: Int){
        holder.root.background = ContextCompat.getDrawable(mContext,rootDrawableId)
        holder.dateContainer.background = ContextCompat.getDrawable(mContext,dateDrawableId)
    }
}
