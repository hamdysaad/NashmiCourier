package com.mnasat.nashmi.courier.presentation.home.runningorders

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.NewRunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.models.*
import com.shuhart.stepview.StepView
import kotlinx.android.synthetic.main.item_running_oder.view.*
import kotlinx.android.synthetic.main.order_payment_info.view.*

class RunningOrdersAdapter(
    private var orders: MutableList<NewRunningOrdersResponse>?,
    private var mContext: Context,
    private var chatUnreadMessagesEventSingle: ChatUnreadMessagesEventSingle,
    private var lifecycleOwner: LifecycleOwner,
    private var mListener: OnOrderClickListener
) : androidx.recyclerview.widget.RecyclerView.Adapter<RunningOrdersAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_running_oder, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        //update data
        holder.apply {
            orders?.get(position)?.orderPaymentInfo?.controlVisibilityContainers(
                holder.itemView.cash_from_user_container, holder.itemView.cash_to_store_container,
                holder.itemView.estimated_cost_container, holder.itemView.delimiter2
            )

            tvStoreName.text = orders?.get(position)?.pickup_Details
            tvClientNAme.text = orders?.get(position)?.name

            val statusIndex = orders?.get(position)?.orderStatus!! - 2
            stepView.go(statusIndex, true)
            tvOrderState.text =
                mContext.resources.getStringArray(R.array.arr_order_steps)[statusIndex - 1].toString()

            val options = RequestOptions()
                .override(100, 100)
                .placeholder(R.drawable.profile_default_image)
            Glide
                .with(mContext)
                .load(imageIdentityURL + orders?.get(position)?.profileImageURL)
                .apply(options)
                .into(tvClientImage)

            ibChatRunningOrder.visibility = if (orders?.get(position)?.orderType in listOf(
                    OrderType.SYSTEM_INTEGRATION_CASH_SILENT,
                    OrderType.SYSTEM_INTEGRATION_SILENT
                )
            ) View.GONE else View.VISIBLE

            if (orders?.get(position)?.orderType == OrderType.INTEGRATION)
                ibChatRunningOrder.setImageResource(R.drawable.new_iv_whatsapp)
            else
                ibChatRunningOrder.setImageResource(R.drawable.new_iv_chat)

            holder.itemView.cash_to_store_value.text =
                orders?.get(position)?.orderPaymentInfo?.getToStoreValue(mContext)
            holder.itemView.cash_from_user_value.text =
                orders?.get(position)?.orderPaymentInfo?.getFromUserValue(mContext)
            holder.paymentMethod.text =
                orders?.get(position)?.orderPaymentInfo?.getPaymentType(mContext)
            holder.deliverFee.text =
                orders?.get(position)?.orderPaymentInfo?.deliverFee.toString().plus(" ")
                    .plus(mContext.getText(R.string.sar))
            holder.itemView.estimate_order_price_value.text =
                orders?.get(position)?.orderPaymentInfo?.getOrderPriceRange(mContext)

        }

        //add listeners
        holder.itemView.apply {
//            ibBillRunningOrder.setOnClickListener {
//                mListener.onClickBill(position)
//            }
//
//            ibCallRunningOrder.setOnClickListener {
//                mListener.onClickCall(position)
//
//            }
//            ibChatRunningOrder.setOnClickListener {
//                if (orders?.get(position)?.orderType == OrderType.INTEGRATION)
//                    mListener.onClickWhatsApp(position)
//                else
//                    mListener.onClickChat(position)
//
//            }
//            ivClientImageRunningOrder.setOnClickListener {
//                context.startActivity(
//                    Intent(context!!, PhotoViewActivity::class.java)
//                        .putExtra(
//                            PHOTO_URL,
//                            imageIdentityURL.plus(orders?.get(position)?.profileImageURL)
//                        )
//                )
//            }
        }

        holder.itemView.setOnClickListener {
            mListener.onClick(position)
        }

        //addChatMessage badges
        chatUnreadMessagesEventSingle.registerUnReadMessages(
            orders?.get(position)?.id,
            lifecycleOwner
        ) {
            if (it > 0) {
                holder.chatBadgeTV.visibility = View.VISIBLE
                holder.chatBadgeTV.text = it.toString()
            } else {
                holder.chatBadgeTV.visibility = View.GONE
                holder.chatBadgeTV.text = null
            }
        }
    }

    override fun getItemCount(): Int {
        return orders?.size ?: 0
    }

    inner class ViewHolder(itemView: View) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {

        internal var tvStoreName: TextView = itemView.findViewById(R.id.tvStoreNameRunningOrder)
        internal var tvOrderState: TextView = itemView.findViewById(R.id.tvOrderStateRunningOrder)
        internal var tvClientNAme: TextView = itemView.findViewById(R.id.tvClientNameRunningOrder)
        internal var paymentMethod: TextView = itemView.findViewById(R.id.payment_type_value)
        internal var cashFromUser: TextView = itemView.findViewById(R.id.cash_from_user_value)
        internal var cashToStore: TextView = itemView.findViewById(R.id.cash_to_store_value)
        internal var deliverFee: TextView = itemView.findViewById(R.id.order_deliver_value)
        internal var ibChatRunningOrder: ImageView = itemView.findViewById(R.id.ibChatRunningOrder)
        internal var tvClientImage: ImageView =itemView.findViewById(R.id.ivClientImageRunningOrder)
        internal var tvUserProfile: TextView = itemView.findViewById(R.id.tvUserProfile)
        internal var tvUserCall : ImageView = itemView.findViewById(R.id.ibCallRunningOrder)
        internal var iVChatWithUser : ImageView = itemView.findViewById(R.id.ibChatRunningOrder)
        internal var stepView: StepView = itemView.findViewById(R.id.stepViewRunningOrder)
        internal var chatBadgeTV: TextView =
            itemView.findViewById(R.id.tv_number_of_messages_chat_order_process)

        fun setCustomColor(colorId: Int, headerBg: Int) {
            itemView.clFrameRunningOrder.background = ContextCompat.getDrawable(mContext, headerBg)
            itemView.stepViewRunningOrder.state
                .selectedStepNumberColor(ContextCompat.getColor(mContext, R.color.white))
                .selectedCircleColor(ContextCompat.getColor(mContext, colorId))
                .selectedTextColor(ContextCompat.getColor(mContext, R.color.white))
                .nextStepLineColor(ContextCompat.getColor(mContext, colorId))
                .nextTextColor(ContextCompat.getColor(mContext, R.color.darkgray))
                .doneStepLineColor(ContextCompat.getColor(mContext, colorId))
                .doneCircleColor(ContextCompat.getColor(mContext, colorId))
                .commit()
        }
    }

    interface OnOrderClickListener {
        fun onClick(pos: Int)
        fun onClickCall(pos: Int)
        fun onClickBill(pos: Int)
        fun onClickChat(pos: Int)
        fun onClickWhatsApp(pos: Int)
    }

}
