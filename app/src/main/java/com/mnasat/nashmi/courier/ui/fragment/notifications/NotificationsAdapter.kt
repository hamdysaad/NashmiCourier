package com.mnasat.nashmi.courier.ui.fragment.notifications

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.notifications.NotificationsItem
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

    override fun getItemCount(): Int {
        return notifications.size
    }


    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {

        fun setNotificationsItem(notifications: NotificationsItem) {
            itemView.iv_notification_item_icon.setImageResource(R.drawable.ic_current_location)
        }


    }

    interface NotificationsItemClickListener {
        fun onNotificationsItemItemClick(position: Int, notifications: NotificationsItem)
    }

}