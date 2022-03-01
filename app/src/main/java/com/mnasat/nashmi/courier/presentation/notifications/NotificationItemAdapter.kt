package com.mnasat.nashmi.courier.presentation.notifications

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat.getColor
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.NotificationsItem
import com.mnasat.nashmi.courier.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.extractDateToNewFormat
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.getTodayDate
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import kotlinx.android.synthetic.main.item_notifications.view.*
import java.util.*

@Deprecated("")
class NotificationItemAdapter(
    private val listener: NotificationsItemClickListener,
    private val notifications: MutableList<NotificationsItem>
) : androidx.recyclerview.widget.RecyclerView.Adapter<NotificationItemAdapter.ViewHolder>() {

    val todaysDate = getTodayDate()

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


    inner class ViewHolder(itemView: View) :
            androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {

        fun setNotificationsItem(notification: NotificationsItem) {

            when {
                Locale.getDefault().language == "ar" -> {
                    itemView.iv_notification_item_icon.rotationY = -180f
                }
            }

            when (notification.pushNotificationType.toString()) {
                NotificationType.ORDER_ACCEPTED, NotificationType.AMOUNT_ADDED_TO_WALLET ->
                    setGreen(notification)

                NotificationType.ORDER_CANCELED, NotificationType.INVOICE_ISSUED, NotificationType.CLOSED_BY_SUPPORT -> setRed(
                        notification
                )
                NotificationType.ORDER_ARRIVED_TO_DROP, NotificationType.ORDER_Confirmed -> setOrange(
                        notification
                )

                NotificationType.ORDER_Completed -> {
                    if (notification.text == "Order status is جار التوصيل")
                        setGreen(notification)
                    else
                        setOrange(notification)
                }
                else -> setOrange(notification)

            }

            itemView.tv_title_notifications_item.text = notification.title
            itemView.tv_text_notifications_item.text = notification.text
            itemView.tv_date_notifications_item.text = notification.createdAt
                    .split("T")[0]
        }

        fun setRed(notification: NotificationsItem) {
            itemView.iv_notification_item_icon.setImageResource(R.drawable.notification_red)
        }

        fun setOrange(notification: NotificationsItem) {
            itemView.iv_notification_item_icon.setImageResource(R.drawable.notification_orange)
        }

        fun setGreen(notification: NotificationsItem) {
            itemView.iv_notification_item_icon.setImageResource(R.drawable.notification_green)
        }
    }
}