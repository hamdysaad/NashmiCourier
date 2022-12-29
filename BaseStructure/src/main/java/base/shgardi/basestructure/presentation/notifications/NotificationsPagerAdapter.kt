package base.shgardi.basestructure.presentation.notifications

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.presentation.notifications.inbox.InboxFragment
import base.shgardi.basestructure.presentation.notifications.notifications.courier.CourierNotificationsFragment
import base.shgardi.basestructure.presentation.notifications.notifications.user.UserNotificationsFragment

open class NotificationsPagerAdapter(val userType: Int, activity: FragmentActivity) :
    FragmentStateAdapter(activity) {

    open fun getTitle(context: Context, position: Int): String {
        return when (position) {
            NOTIFICATIONS_TAB_POSITION -> context.getString(R.string.notification_screen_title)
            INBOX_TAB_POSITION -> context.getString(R.string.inbox_screen_title)
            else -> throw (IndexOutOfBoundsException("Trying to find title of tab in un exist position"))
        }
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            NOTIFICATIONS_TAB_POSITION -> createNotificationsFragment(userType)
            INBOX_TAB_POSITION -> InboxFragment.newInstance()
            else -> throw IndexOutOfBoundsException()//Must not happen
        }
    }

    override fun getItemCount(): Int = 2

    private fun createNotificationsFragment(userType: Int): Fragment {
        return if (userType == UserType.USER.typeId)
            UserNotificationsFragment.newInstance()
        else CourierNotificationsFragment.newInstance()
    }

    companion object {
        const val NOTIFICATIONS_TAB_POSITION = 0
        const val INBOX_TAB_POSITION = 1
    }

}