package com.mnasat.nashmi.notifications
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.notifications.NotificationsItem
import com.mnasat.nashmi.courier.utilis.DateUtils.extractDateToNewFormat
import com.mnasat.nashmi.courier.utilis.DateUtils.getTodayDate

class NotificationGroupAdapter(
        private val listener: NotificationItemAdapter.NotificationsItemClickListener,
        val context: Context
) :
        RecyclerView.Adapter<NotificationGroupAdapter.GroupViewHolder>() {
    var items = mutableListOf<NotificationsItem>()
    var dates = mutableListOf<String?>()
    var specificItems = mutableMapOf<String, MutableList<NotificationsItem>>()

    fun setNotifications(items: MutableMap<String, MutableList<NotificationsItem>>){
        specificItems = items
        dates = items.keys.toMutableList()

        notifyDataSetChanged()
    }


    override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
    ): GroupViewHolder {
        val view =
                LayoutInflater.from(parent.context)
                        .inflate(R.layout.item_group_notification, parent, false)
        return GroupViewHolder(view)
    }

    override fun getItemCount(): Int {
        return dates.size
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        if (getTodayDate() == dates[position]) holder.tvName.text =
                "${context.getString(R.string.title_today)} ${dates[position]}" else holder.tvName.text =
                dates[position]

        val adapter = NotificationItemAdapter(listener,  specificItems[dates[position]]!!)
        holder.rvNotify.layoutManager = LinearLayoutManager(context)
        holder.rvNotify.setHasFixedSize(false)
        holder.rvNotify.adapter = adapter
        adapter.notifyDataSetChanged()

    }

    inner class GroupViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName = itemView.findViewById<TextView>(R.id.tvTitleNotify)
        val rvNotify = itemView.findViewById<RecyclerView>(R.id.rv_notify)
    }


}