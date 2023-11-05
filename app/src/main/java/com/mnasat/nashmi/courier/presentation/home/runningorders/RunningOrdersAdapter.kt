package com.mnasat.nashmi.courier.presentation.home.runningorders

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemRunningOderBinding
import com.mnasat.nashmi.courier.domain.models.bindingmodels.OrderTypeTheme
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.presentation.customerProfile.CustomerProfileActivity
import com.mnasat.nashmi.courier.presentation.dialog.DialogTipsHint
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shuhart.stepview.StepView

class RunningOrdersAdapter(
    private var mContext: Context, private var mListener: RunningOrderClickListener
) : ListAdapter<RunningOrdersResponse, RunningOrdersAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemRunningOderBinding.inflate(
                LayoutInflater.from(parent.context),
                parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        //update data
        holder.apply {
            getItem(position)
            getItem(position)?.orderPaymentInfo?.controlVisibilityContainers(
                holder.binding.orderPaymentInfoContainer.cashFromUserContainer2,
                holder.binding.orderPaymentInfoContainer.cashToStoreContainer2,
                holder.binding.orderPaymentInfoContainer.estimatedCostContainer2
            )


            tvStoreName.text = getOrderTitle(
                getItem(position).pickup_Details, getItem(position).orderType ?: 0
            ) ?: getItem(position).pickup_Details

            var statusIndex = 0

            //if (getItem(position).orderType == OrderType.SERVE)


            if (getItem(position).orderType == OrderType.SERVE) {
                stepView.setStepsNumber(3)

                if (getItem(position).orderStatus!! >= OrderStatus.DELIVERING) statusIndex =
                    getItem(position).orderStatus!! - 3
                else statusIndex = getItem(position).orderStatus!! - 2
            } else {
                stepView.setStepsNumber(4)
                statusIndex = getItem(position).orderStatus!! - 2
            }


            stepView.go(statusIndex, true)

            val arr =
                if (getItem(position).orderType == OrderType.SERVE) R.array.arr_order_service_steps else R.array.arr_order_steps
            tvOrderState.text = mContext.resources.getStringArray(arr)[statusIndex - 1].toString()


            val options =
                RequestOptions().override(100, 100).placeholder(R.drawable.ic_avatar_person)
            Glide.with(mContext).load(imageIdentityURL + getItem(position).profileImageURL)
                .apply(options).into(tvClientImage)

            ibChatRunningOrder.visibility = if (getItem(position).orderType in listOf(
                    OrderType.SYSTEM_INTEGRATION_CASH_SILENT, OrderType.SYSTEM_INTEGRATION_SILENT
                )
            ) View.GONE else View.VISIBLE

            if (getItem(position).orderType == OrderType.INTEGRATION) ibChatRunningOrder.setImageResource(
                R.drawable.new_iv_whatsapp
            )
            else ibChatRunningOrder.setImageResource(R.drawable.user_chat)

            val binding = DataBindingUtil.bind<ItemRunningOderBinding>(holder.itemView)
            binding?.orderPaymentInfo = getItem(position).orderPaymentInfo?.apply {
                isOrderRunning = true
            }
            binding?.orderUserInfo = getItem(position).orderUserInfo

            val orderTypeTheme = OrderTypeTheme(getItem(position).orderType ?: OrderType.FOOD)
            binding?.tvOrderType?.text = mContext.getString(orderTypeTheme.stringText)
            binding?.tvOrderType?.background =
                AppCompatResources.getDrawable(mContext, orderTypeTheme.backGround)
            binding?.tvOrderType?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                AppCompatResources.getDrawable(
                    mContext, orderTypeTheme.drawableStart
                ), null, null, null
            )

            binding?.frameDriverInfoOrderProcess?.onChatClickListener = View.OnClickListener {
                if (getItem(position).orderType == OrderType.INTEGRATION) mListener.onClickWhatsApp(
                    position
                )
                else {
                    mListener.onClickChat(position)
                }
            }

            binding?.frameDriverInfoOrderProcess?.onCallClickListener = View.OnClickListener {
                mListener.onClickCall(position)
            }
        }

        //add listeners
        holder.binding.apply {

            frameDriverInfoOrderProcess.ivClientImageRunningOrder.setOnClickListener {
                CustomerProfileActivity.start(root.context, getItem(position).id ?: "0")
            }

            frameDriverInfoOrderProcess.tvUserProfile.setOnClickListener {
                CustomerProfileActivity.start(root.context, getItem(position).id ?: "0")
            }
            frameDriverInfoOrderProcess.tvUserProfile.setOnClickListener {
                CustomerProfileActivity.start(root.context, getItem(position).id ?: "0")
            }

            orderPaymentInfoContainer.diamondContainer.setOnClickListener {
                DialogTipsHint().showDialog(root.context)
            }
        }

        holder.itemView.setOnClickListener {
            mListener.onClick(position)
        }

        //addChatMessage badges
        val unreadCountMessage = getItem(position).unReadMessageCount ?: 0
        holder.chatBadgeTV.isVisible = unreadCountMessage > 0
        holder.chatBadgeTV.text = unreadCountMessage.toString()
    }


    inner class ViewHolder(val binding: ItemRunningOderBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root) {

        internal var tvStoreName: TextView = binding.tvStoreNameRunningOrder
        internal var tvOrderState: TextView = binding.tvOrderStateRunningOrder
        internal var ibChatRunningOrder: ImageView =
            binding.frameDriverInfoOrderProcess.ibChatRunningOrder
        internal var tvClientImage: ImageView =
            binding.frameDriverInfoOrderProcess.ivClientImageRunningOrder
        internal var stepView: StepView = binding.stepViewRunningOrder
        internal var chatBadgeTV: TextView =
            binding.frameDriverInfoOrderProcess.tvNumberOfMessagesChatOrderProcess
    }

    private class DiffCallback : DiffUtil.ItemCallback<RunningOrdersResponse>() {
        override fun areItemsTheSame(
            oldItem: RunningOrdersResponse, newItem: RunningOrdersResponse
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: RunningOrdersResponse, newItem: RunningOrdersResponse
        ): Boolean {
            return oldItem == newItem
        }
    }


    fun getOrderTitle(pickupName: String?, orderType: Int): String? {
        return when (orderType) {
            OrderType.FOOD -> pickupName
            OrderType.PHARMACY -> mContext.getText(R.string.nearest_pharmacy).toString()
            OrderType.GROCERY -> mContext.getText(R.string.nearest_supermarket).toString()
            OrderType.SERVE -> mContext.getText(R.string.serve_you).toString()
            OrderType.PACKAGE -> mContext.getText(R.string.send_package).toString()
            OrderType.NORMAL -> pickupName
            else -> null
        }
    }
}
