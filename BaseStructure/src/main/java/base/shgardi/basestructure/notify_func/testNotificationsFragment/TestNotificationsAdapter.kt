package base.shgardi.basestructure.notify_func.testNotificationsFragment

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.ItemTestNotificationsBinding

class TestNotificationsAdapter(
    val mContext: Context,
    val callback: (TestNotificationType) -> Unit

) : RecyclerView.Adapter<TestNotificationsAdapter.TestNotificationVH>() {

    var items: MutableList<TestNotificationCustomItem> = mutableListOf()

    fun updateItems(items: MutableList<TestNotificationCustomItem>) {
        this.items = items
        notifyDataSetChanged()
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = TestNotificationVH(
        DataBindingUtil.inflate(
            LayoutInflater.from(parent.context),
            R.layout.item_test_notifications,
            parent,
            false
        )
    )

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: TestNotificationVH, position: Int) {

        val item = items.get(position)
        holder.itemTestNotifications.apply {
            tvTitle.text = geTitle(item)
            when (item.status) {
                is NotificationStatus.StatusPassed -> {
                    ivStatus.setImageDrawable(ContextCompat.getDrawable(mContext ,  R.drawable.icon_material_check_circle))
                }
                is NotificationStatus.StatusFailed -> {
                    ivStatus.setImageDrawable(ContextCompat.getDrawable(mContext , R.drawable.ic_notification_failed_yellow))
                }
                else -> {

                }
            }

            clAllowAccessFromNotifications.isVisible =
                item.status is NotificationStatus.StatusFailed

            progressNotifications.isVisible = item.status is NotificationStatus.StatusPending
            ivStatus.isVisible = item.status !is NotificationStatus.StatusPending
            btnActivate.setOnClickListener {
                callback(item.type ?: return@setOnClickListener)
            }

        }
    }

    private fun geTitle(item: TestNotificationCustomItem): String? {
        return when (item.type) {
            is TestNotificationType.TokenRegistration -> mContext.getString(R.string.token_registration)
            TestNotificationType.TestNotification -> mContext.getString(R.string.test_notification)
            TestNotificationType.GooglePlayService -> mContext.getString(R.string.google_play_service)
            TestNotificationType.DeviceSettings -> mContext.getString(R.string.device_settings)
            TestNotificationType.BatteryOptimization -> mContext.getString(R.string.battery_optimization)
            TestNotificationType.DontDisturbMode -> mContext.getString(R.string.do_not_disturb)
            else -> ""
        }
    }

    inner class TestNotificationVH(val itemTestNotifications: ItemTestNotificationsBinding) :
        RecyclerView.ViewHolder(itemTestNotifications.root)
}