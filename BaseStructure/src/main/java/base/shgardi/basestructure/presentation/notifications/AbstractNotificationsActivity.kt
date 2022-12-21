package base.shgardi.basestructure.presentation.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.data_layer.NotificationType
import base.shgardi.basestructure.databinding.ActivityBaseNotificationsBinding
import base.shgardi.basestructure.databinding.BaseCustomTabLayoutBinding
import base.shgardi.basestructure.presentation.notifications.NotificationsPagerAdapter.Companion.INBOX_TAB_POSITION
import base.shgardi.basestructure.presentation.notifications.NotificationsPagerAdapter.Companion.NOTIFICATIONS_TAB_POSITION
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

abstract class AbstractNotificationsActivity :
    AppBaseActivity<ActivityBaseNotificationsBinding>() {

    open val viewModel: NotificationsActivityViewModel by viewModels()

    abstract val userType: Int

    override val layoutRes: Int
        get() = R.layout.activity_base_notifications

    open val refreshNotificationsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == REFRESH_UNREAD_NOTIFICATIONS_COUNT_ACTION) {
                viewModel.whenNewNotificationReceived(
                    intent.getSerializableExtra(NOTIFICATION_TYPE_TAG) as NotificationType
                )
            }
        }
    }

    private lateinit var notificationsTab: BaseCustomTabLayoutBinding
    private lateinit var inboxTab: BaseCustomTabLayoutBinding

    override fun initUI(savedInstanceState: Bundle?) {
        binding?.notificationsViewModel = viewModel
        setupViewPager()
        observe()
    }

    private fun setupViewPager() {
        with(binding!!) {

            tabLayout.addOnTabSelectedListener(viewModel.onTabSelectedListener)

            //setup viewpager adapter
            val adapter = initPagerAdapter()
            viewpager.adapter = adapter
            viewpager.isUserInputEnabled = false

            //setup tabs
            notificationsTab = BaseCustomTabLayoutBinding.inflate(layoutInflater)
            notificationsTab.tabTitle.text =
                adapter.getTitle(this@AbstractNotificationsActivity, NOTIFICATIONS_TAB_POSITION)
            updateTabBadge(NOTIFICATIONS_TAB_POSITION, intent.getIntExtra(INITIAL_NOTIFICATIONS_COUNT_TAG, 0))

            inboxTab = BaseCustomTabLayoutBinding.inflate(layoutInflater)
            inboxTab.tabTitle.text = adapter.getTitle(this@AbstractNotificationsActivity, INBOX_TAB_POSITION)
            updateTabBadge(INBOX_TAB_POSITION, intent.getIntExtra(INITIAL_INBOX_COUNT_TAG, 0))

            //attach tabs
            TabLayoutMediator(tabLayout, viewpager) { tab, position ->
                when (position) {
                    NOTIFICATIONS_TAB_POSITION -> tab.customView = notificationsTab.root
                    INBOX_TAB_POSITION -> tab.customView = inboxTab.root
                }
            }.attach()

            //set the current tab
            viewpager.currentItem = intent.getIntExtra(START_ON_TAB_POSITION_TAG, 0)

        }
    }

    open fun updateTabBadge(position: Int, count: Int) {
        (when (position) {
            NOTIFICATIONS_TAB_POSITION -> notificationsTab
            INBOX_TAB_POSITION -> inboxTab
            else -> throw throw (IndexOutOfBoundsException("Trying to update page of tab in none existing position"))
        }).let { tab ->
            tab.count = count.toString()
            tab.visibility = if (count > 0) View.VISIBLE else View.GONE
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.reloadUnreadCount()
    }

    override fun onResume() {
        super.onResume()
        registerRefreshNotificationsReceiver()

    }

    override fun onPause() {
        super.onPause()
        unregisterRefreshNotificationsReceiver()
    }

    open fun registerRefreshNotificationsReceiver() {
        registerReceiver(
            refreshNotificationsReceiver,
            IntentFilter(REFRESH_UNREAD_NOTIFICATIONS_COUNT_ACTION)
        )
    }

    open fun unregisterRefreshNotificationsReceiver() {
        unregisterReceiver(refreshNotificationsReceiver)
    }

    private fun observe() {
        observeEvents()
        observeUiState()
    }

    private fun observeUiState() {
        lifecycleScope.launchWhenResumed {
            //repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.uiState.collect {
                    updateTabBadge(NOTIFICATIONS_TAB_POSITION, it.unreadNotificationsCount)
                    updateTabBadge(INBOX_TAB_POSITION, it.unreadInboxCount)
                }
           // }
        }
    }

    private fun observeEvents() {
        viewModel.events.observe(this) {
            it?.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is NotificationsActivityEvents.Back -> onBackPressed()
                    is NotificationsActivityEvents.Error -> toast(event.errorMessage)
                }
            }
        }
    }

    open fun initPagerAdapter(): NotificationsPagerAdapter {
        return NotificationsPagerAdapter(userType, this)
    }

    override fun onBackPressed() {
        viewModel.uiState.value.let {
            setResult(RESULT_OK, Intent().apply {
                putExtra(RESULT_NOTIFICATIONS_COUNT_TAG, it.unreadNotificationsCount)
                putExtra(RESULT_INBOX_COUNT_TAG, it.unreadInboxCount)
            })
        }
        super.onBackPressed()
    }


    companion object {
        /**
         * Tag of initial count of un read notifications until we load the unread count from the backend, pass it to the activity with it value
         */
        const val INITIAL_NOTIFICATIONS_COUNT_TAG = "notificationsCount"

        /**
         * Tag of initial count of un read inbox until we load the unread count from the backend, pass it to the activity with it value
         */
        const val INITIAL_INBOX_COUNT_TAG = "inboxCount"

        /**
         * The position of the tab we should start on, pass it to the activity with it value
         */
        const val START_ON_TAB_POSITION_TAG = "startOnTabPosition"

        /**
         * ACTION for refresh unread notifications count receiver
         */
        const val REFRESH_UNREAD_NOTIFICATIONS_COUNT_ACTION =
            "refresh_unread_notifications_count_action"

        /**
         * Tag for notification type string sent in broadcast
         */
        const val NOTIFICATION_TYPE_TAG = "notificationType"

        /**
         * Tag of result count of un read notifications
         */
        const val RESULT_NOTIFICATIONS_COUNT_TAG = "resultNotificationsCount"

        /**
         * Tag of result count of un read notifications
         */
        const val RESULT_INBOX_COUNT_TAG = "resultInboxCount"


        fun sendRefreshUnreadCountBroadCast(context: Context, type: NotificationType) {
            context.sendBroadcast(Intent(REFRESH_UNREAD_NOTIFICATIONS_COUNT_ACTION).apply {
                putExtra(NOTIFICATION_TYPE_TAG, type)
            })
        }
    }

}