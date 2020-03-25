package com.mnasat.nashmi.courier.ui.fragment.notifications

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.notifications.NotificationsItem
import com.mnasat.nashmi.courier.utilis.NotificationType
import kotlinx.android.synthetic.main.item_notifications.view.*

class NotificationsAdapter(
        private val listener: NotificationsItemClickListener,
        private val notifications: MutableList<NotificationsItem>) : androidx.recyclerview.widget.RecyclerView.Adapter<NotificationsAdapter.ViewHolder>() {

    override
    fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layout = R.layout.item_notifications

        val v = LayoutInflater
                .from(parent.context)
                .inflate(layout, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val notificationsItem = notifications[position]
        viewHolder.setNotificationsItem(notificationsItem)
        viewHolder.itemView.setOnClickListener {
            listener.onNotificationsItemItemClick(position, notificationsItem)

        }
    }


    interface NotificationsItemClickListener {
        fun onNotificationsItemItemClick(position: Int, notifications: NotificationsItem)
    }

    override fun getItemCount(): Int {
        return notifications.size
    }


    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {

        fun setNotificationsItem(notification: NotificationsItem) {
            when (notification.pushNotificationType.toString()) {
                NotificationType.ORDER_ACCEPTED -> {
                    itemView.iv_notification_item_icon.setImageResource(R.drawable.ic_notify_succed)
                    itemView.iv_notification_item_icon.setBackgroundResource(R.drawable.green_oval)
                }

                NotificationType.NEW_ORDER -> {
                    itemView.iv_notification_item_icon.setImageResource(R.drawable.ic_notify_succed)
                    itemView.iv_notification_item_icon.setBackgroundResource(R.drawable.green_oval)
                }
                NotificationType.ORDER_CANCELED -> {
                    itemView.iv_notification_item_icon.setImageResource(R.drawable.ic_notify_cancel)
                    itemView.iv_notification_item_icon.setBackgroundResource(R.drawable.red_oval)

                }
                NotificationType.ORDER_CANCELED_BY_SYSTEM -> {
                    itemView.iv_notification_item_icon.setImageResource(R.drawable.ic_notify_cancel)
                    itemView.iv_notification_item_icon.setBackgroundResource(R.drawable.red_oval)

                }
                NotificationType.INVOICE_ISSUED -> {
                    itemView.iv_notification_item_icon.setImageResource(R.drawable.ic_notify_cancel_payment)
                    itemView.iv_notification_item_icon.setBackgroundResource(R.drawable.yello_orange_oval)
                }

                NotificationType.PAYMENT -> {
                    itemView.iv_notification_item_icon.setImageResource(R.drawable.icon_material_payment)
                    itemView.iv_notification_item_icon.setBackgroundResource(R.drawable.white_oval)
                }

                NotificationType.COMPENSATION_REQUEST -> {
                    itemView.iv_notification_item_icon.setImageResource(R.drawable.ic_compensation_menu)
                    itemView.iv_notification_item_icon.setBackgroundResource(R.drawable.white_oval)
                }

                NotificationType.ORDER_ARRIVED_TO_DROP -> {
                    itemView.iv_notification_item_icon.setImageResource(R.drawable.ic_action_driver)
                    itemView.iv_notification_item_icon.setBackgroundResource(R.drawable.yello_orange_oval)
                }
                NotificationType.order_status_updated -> {
                    itemView.iv_notification_item_icon.setImageResource(R.drawable.ic_notify_done)
                    itemView.iv_notification_item_icon.setBackgroundResource(R.drawable.yello_orange_oval)
                }
            }

            itemView.tv_title_notifications_item.text = notification.title
            itemView.tv_text_notifications_item.text = notification.text
            itemView.tv_date_notifications_item.text = notification.createdAt
                    .split("T")[0]
        }


    }
}