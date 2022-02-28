package com.mnasat.nashmi.courier.presentation.home.main

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.view.isVisible
import androidx.navigation.Navigation
import androidx.viewpager.widget.ViewPager
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.presentation.notifications.AbstractNotificationsActivity
import base.shgardi.basestructure.presentation.notifications.NotificationsPagerAdapter.Companion.INBOX_TAB_POSITION
import base.shgardi.basestructure.presentation.notifications.NotificationsPagerAdapter.Companion.NOTIFICATIONS_TAB_POSITION
import base.shgardi.basestructure.utils.ClickUtils
import base.shgardi.basestructure.utils.Timber
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentMainBinding
import com.mnasat.nashmi.courier.databinding.MainToolbarBinding
import com.mnasat.nashmi.courier.presentation.HomeViewModel
import com.mnasat.nashmi.courier.presentation.base.CourierBaseTitleToolbarFragment
import com.mnasat.nashmi.courier.presentation.courierprofile.ProfileViewModel
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.notifications.NotificationsActivity
import com.mnasat.nashmi.courier.presentation.utiles.ARG_SPECIFIC_MAIN_TAB
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import org.koin.androidx.viewmodel.ext.android.sharedViewModel


class MainFragment : CourierBaseTitleToolbarFragment<FragmentMainBinding>() {


    private val profileViewModel by sharedViewModel<ProfileViewModel>()
    private val mainFragmentViewModel by sharedViewModel<MainFragmentViewModel>()
    private val runningOrderViewModel by sharedViewModel<RunningOrderViewModel>()
    private val homeViewModel by sharedViewModel<HomeViewModel>()

    private lateinit var viewPagerAdapter: MainViewPagerAdapter


    //We adding this flag here, as we need to reset every time the main fragment will be created
    private var lastUnreadInboxCount: Int = 0

    private val refreshNotificationsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == AbstractNotificationsActivity.REFRESH_UNREAD_NOTIFICATIONS_COUNT_ACTION) {
                homeViewModel.loadUnreadNotificationsCount()
            }
        }
    }
    val notificationsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                it.data?.let { intent ->
                    val updateCountState = NotificationsCountUiState(
                        unreadNotificationsCount = intent.getIntExtra(
                            AbstractNotificationsActivity.RESULT_NOTIFICATIONS_COUNT_TAG,
                            0
                        ),
                        unreadInboxCount = intent.getIntExtra(
                            AbstractNotificationsActivity.RESULT_INBOX_COUNT_TAG,
                            0
                        )
                    )
                    lastUnreadInboxCount = updateCountState.unreadInboxCount
                    homeViewModel.setResultCountState(updateCountState)
                }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewPager()
        setSpecificTab()
        listenSocketMethods()
        homeViewModel.loadUnreadNotificationsCount()
    }

    private fun listenSocketMethods() {
        mainFragmentViewModel.listenSocketMethods()
    }

    private fun addObservers() {
        runningOrderViewModel.startTabPos.observe(viewLifecycleOwner) {
            binding.segmentedControl.setSelectedSegment(it)
        }
    }

    private fun setSpecificTab() {
        if (arguments == null)
            return

        arguments.let {
            val desiredTab = it?.getInt(ARG_SPECIFIC_MAIN_TAB)
            binding.viewPagerMain.currentItem = desiredTab!!
        }
    }


    private fun initViewPager() {

        binding.viewPagerMain.offscreenPageLimit = 3
        binding.segmentedControl.setOnSegmentSelectRequestListener {
            if (getAppLanguage() == "en-US") {
                binding.viewPagerMain.currentItem = it.sectionPosition
            } else {
                binding.viewPagerMain.currentItem = 2 - it.sectionPosition
            }
            true
        }


        viewPagerAdapter = MainViewPagerAdapter(childFragmentManager, this.requireContext())
        binding.viewPagerMain.adapter = viewPagerAdapter
        runningOrderViewModel.startTabPos.observe(viewLifecycleOwner) {
            Timber.e("startTabPos $it")
            binding.segmentedControl.setSelectedSegment(it)
        }

        binding.viewPagerMain?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(newPosition: Int) {}

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                if (getAppLanguage() == "en-US") {
                    onTabSelected(position)
                } else {
                    onTabSelected(2 - position)
                }
            }

        })
    }

    private fun onTabSelected(position: Int) {
        runningOrderViewModel.setSelectedPosition(position)
    }


    override fun createToolbarView(): View? {
        return MainToolbarBinding.inflate(layoutInflater).let {
            initToolbar(it)
            it.root
        }
    }

    private fun initToolbar(toolbarBinging: MainToolbarBinding) {

        toolbarBinging.ibReward.setOnClickListener {
            ClickUtills.canClick {
                activity?.let { it1 ->
                    Navigation.findNavController(it1, R.id.my_nav_host_fragment)
                        .navigate(R.id.courierRewards, null, navOptions)
                }
            }
        }

        profileViewModel.profileDataLiveData.observe(viewLifecycleOwner) {
            toolbarBinging.profileImageUrl = imageIdentityURL + it.data?.profilePictureUrl
        }

        toolbarBinging.ibNotification.setOnClickListener {
            ClickUtils.canClick {
                openNotificationsActivity(NOTIFICATIONS_TAB_POSITION)
            }
        }

        toolbarBinging.profileImageIV.setOnClickListener {
            activity?.let { it1 ->
                Navigation.findNavController(it1, R.id.my_nav_host_fragment)
                    .navigate(R.id.sideMenuFragment)
            }
        }

        registerUnreadCountObserver(toolbarBinging.txtNotificationsCount)

    }

    private fun registerUnreadCountObserver(txtView: AppCompatTextView) {
        homeViewModel.unreadNotificationsCount.observe(viewLifecycleOwner) {

            //Update notification icon count
            val count = it.unreadInboxCount + it.unreadNotificationsCount
            txtView.text = count.toString()
            txtView.isVisible = count > 0

            //Show new message popup
            if (it.unreadInboxCount != lastUnreadInboxCount) {
                showMessagesPopup(it.unreadInboxCount)
            }

        }
    }

    private fun showMessagesPopup(unreadInboxCount: Int) {
        lastUnreadInboxCount = unreadInboxCount
        if (unreadInboxCount > 0) {

            binding.popupContainer.isVisible = true

            with(binding.messagePop) {
                txtMessage.text = getString(
                    R.string.unread_inbox_message_format,
                    unreadInboxCount
                )
                btnClose.setOnClickListener { hideMessagePopup() }
                viewPopup.setOnClickListener { openNotificationsActivity(INBOX_TAB_POSITION) }
            }
            Handler(Looper.getMainLooper()).postDelayed({ hideMessagePopup() }, 5000)

        }
    }

    private fun hideMessagePopup() {
        binding.popupContainer.isVisible = false
    }

    private fun openNotificationsActivity(tabPosition: Int) {

        val count = homeViewModel.unreadNotificationsCount.value
        NotificationsActivity.start(
            context = requireContext(),
            resultLauncher = notificationsLauncher,
            initialNotificationsCount = count?.unreadNotificationsCount ?: 0,
            initialInboxCount = count?.unreadInboxCount ?: 0,
            startOnTab = tabPosition
        )
    }

    private fun registerRefreshNotificationsReceiver() {
        requireContext().registerReceiver(
            refreshNotificationsReceiver,
            IntentFilter(AbstractNotificationsActivity.REFRESH_UNREAD_NOTIFICATIONS_COUNT_ACTION)
        )
    }

    private fun unregisterRefreshNotificationsReceiver() {
        requireContext().unregisterReceiver(refreshNotificationsReceiver)
    }

    override fun onResume() {
        super.onResume()
        registerRefreshNotificationsReceiver()
    }

    override fun onPause() {
        super.onPause()
        unregisterRefreshNotificationsReceiver()
    }

    override val title: String?
        get() = context?.getString(R.string.app_name)

    override val layoutRes: Int
        get() = R.layout.fragment_main

    override fun initUI(savedInstanceState: Bundle?) {}


}
