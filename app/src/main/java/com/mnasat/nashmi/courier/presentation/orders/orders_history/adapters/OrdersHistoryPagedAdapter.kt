package com.mnasat.nashmi.courier.presentation.orders.orders_history.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.OrderItem
import com.mnasat.nashmi.courier.presentation.listeners.OnOrderListener
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state.OrderHistoryItemUiState
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.convertDateToDay
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.convertDateToMonth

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


class MyOrdersRecyclerAdapter(var mContext: Context, var mListener: OnOrderListener) :
    PagingDataAdapter<OrderHistoryItemUiState, MyOrdersRecyclerAdapter.MyOrdersViewHolder>(
        REPO_COMPARATOR
    ) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyOrdersViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        return MyOrdersViewHolder(v)
    }

    override fun getItemViewType(position: Int): Int {
        //TODO CHANGE LAYOUT
        return getItem(position)?.getLayoutRes() ?: R.layout.my_orders_list_item_details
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

    private fun setRootAndDateBackground(
        holder: MyOrdersViewHolder,
        @DrawableRes rootDrawableId: Int,
        @DrawableRes dateDrawableId: Int
    ) {
//        holder.root.background = ContextCompat.getDrawable(mContext, rootDrawableId)
//        holder.dateContainer.background = ContextCompat.getDrawable(mContext, dateDrawableId)
    }

    companion object {
        private val REPO_COMPARATOR = object : DiffUtil.ItemCallback<OrderHistoryItemUiState>() {
            override fun areItemsTheSame(
                oldOrderItem: OrderHistoryItemUiState,
                newOrderItem: OrderHistoryItemUiState
            ): Boolean =
                oldOrderItem.getId() == newOrderItem.getId()

            override fun areContentsTheSame(
                oldOrderItem: OrderHistoryItemUiState,
                newOrderItem: OrderHistoryItemUiState
            ): Boolean =
                oldOrderItem.toString() == newOrderItem.toString()
        }
    }

    override fun onBindViewHolder(holder: MyOrdersViewHolder, position: Int) {


        holder.bindItem(getItem(position), position)

//        holder.itemView.setOnClickListener {
//            getItem(position)?.let { it1 -> mListener.onMyOrderItemClick(it1) }
//        }
//
//        getItem(position)?.let { holder.bind(it) }
    }


    inner class MyOrdersViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        //        val tvDateDay: TextView = itemView.tvDateDay
//        val tvDateMonth: TextView = itemView.tvDateMonth
//        val tvName: TextView = itemView.tvName
//        val tvPickUp: TextView = itemView.tvPickUp
//        val tvDistination: TextView = itemView.tvDistination
//        val tvRecived: TextView = itemView.tvRecived
//        val tvPrice: TextView = itemView.tvPrice
//        val ivStatusIcon: ImageView = itemView.ivStatusIcon
//        val root: ConstraintLayout = itemView.root
//        val dateContainer: ConstraintLayout = itemView.dateContainer
        val context = itemView.context
        private lateinit var order: OrderItem

        fun bind(order: OrderItem) {
            try {
                when (order.orderType) {
                    ORDER_PACKAGE -> setRootAndDateBackground(
                        this,
                        R.drawable.my_orders_cell_international_yellow_bg,
                        R.drawable.date_rounded_orange_corners
                    )
                    EXTRA_FEES -> setRootAndDateBackground(
                        this,
                        R.drawable.my_orders_cell_darkpink_bg,
                        R.drawable.date_rounded_darkpink_corners
                    )
                    OrderType.MERCHANT -> setRootAndDateBackground(
                        this,
                        R.drawable.my_orders_cell_merchant_bg,
                        R.drawable.date_rounded_merchant_corners
                    )
                    OrderType.FOOD -> setRootAndDateBackground(
                        this,
                        R.drawable.my_orders_cell_food_bg,
                        R.drawable.date_rounded_food_corners
                    )
                    OrderType.PHARMACY -> setRootAndDateBackground(
                        this,
                        R.drawable.my_orders_cell_pharmacy_bg,
                        R.drawable.date_rounded_pharmacy_corners
                    )
                    OrderType.GROCERY -> setRootAndDateBackground(
                        this,
                        R.drawable.my_orders_cell_grocery_bg,
                        R.drawable.date_rounded_grocery_corners
                    )
                    else -> setRootAndDateBackground(
                        this,
                        R.drawable.my_orders_cell_yellow_bg,
                        R.drawable.date_rounded_corners
                    )
                }
//                tvName.text = order.orderNumber
//                tvPrice.text =
//                    order.finalTotal.toString().plus(" ").plus(mContext.getString(R.string.sar))
//                tvPickUp.text = when (order.orderType) {
//                    OrderType.PHARMACY -> mContext.getString(R.string.nearest_pharmacy)
//                    OrderType.GROCERY -> mContext.getString(R.string.nearest_pharmacy)
//                    else -> order.pickupDetails
//                }
//                tvDistination.text = order.dropOffAddress
//                tvRecived.text = setOrderStatusText(order.orderStatus.toString(), mContext)
//
//                val ORDER_STATUS = order.orderStatus.toString()
//                if (ORDER_STATUS == ORDER_CANCELLED || ORDER_STATUS == ORDER_CANCELLED_BY_SYSTEM || ORDER_STATUS == ORDER_CANCELLED_BY_SUPPORT)
//                    ivStatusIcon.setImageDrawable(
//                        ContextCompat.getDrawable(
//                            mContext,
//                            R.drawable.ic_cancel
//                        )
//                    )
//                else
//                    ivStatusIcon.setImageDrawable(
//                        ContextCompat.getDrawable(
//                            mContext,
//                            R.drawable.ic_recived
//                        )
//                    )
//
//                if (order.createdAt != null) {
//                    tvDateDay.text = convertDateToDay(order.createdAt!!)
//                    tvDateMonth.text = convertDateToMonth(order.createdAt!!)
//                }

            } catch (e: Exception) {
                Log.d("order Bind Exception ", e.toString())
            }
        }

        fun bindItem(item: OrderHistoryItemUiState?, position: Int) {
            item?.bind(itemView, position)

        }
    }


}
