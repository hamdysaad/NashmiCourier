package com.mnasat.nashmi.courier.presentation.home.main

import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.add
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.Navigation
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.CustomTabLayoutBinding
import com.mnasat.nashmi.courier.databinding.FragmentMainBinding
import com.mnasat.nashmi.courier.databinding.MainToolbarBinding
import com.mnasat.nashmi.courier.presentation.base.CourierBaseTitleToolbarFragment
import com.mnasat.nashmi.courier.presentation.courierprofile.ProfileViewModel
import com.mnasat.nashmi.courier.presentation.home.containers.progress.HomeProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.home.containers.progress.ProgressContainerHandler
import com.mnasat.nashmi.courier.presentation.home.containers.progress.ProgressContainerLogger
import com.mnasat.nashmi.courier.presentation.home.orderpanel.driverstatus.DriverStatusFragment
import com.mnasat.nashmi.courier.presentation.notifications.NotificationsActivity
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.shgardi.basecore.data.StackHolderFeature
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shgardi.basecore.presentation.utils.ClickUtils
import com.shgardi.courier.talqa.domain.StackHolderUseCase
import com.shgardi.notifications.AbstractNotificationsActivity
import com.shgardi.notifications.NotificationsPagerAdapter.Companion.INBOX_TAB_POSITION
import com.shgardi.notifications.NotificationsPagerAdapter.Companion.NOTIFICATIONS_TAB_POSITION
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MainFragment : CourierBaseTitleToolbarFragment<FragmentMainBinding>() {


    private var orderPanelTab: CustomTabLayoutBinding? = null
    private var runningOrdersTab: CustomTabLayoutBinding? = null
    private var mapTab: CustomTabLayoutBinding? = null
    private val profileViewModel by activityViewModels<ProfileViewModel>()
    private val mainFragmentViewModel by activityViewModels<MainFragmentViewModel>()
    private val homeViewModel by activityViewModels<HomeViewModel>()

    @Inject
    lateinit var progressContainerHandler: ProgressContainerHandler

    @Inject
    lateinit var stackHolderUseCase: StackHolderUseCase

    //We adding this flag here, as we need to reset every time the main fragment will be created
    private var lastUnreadInboxCount: Int = 0

    private val refreshNotificationsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == AbstractNotificationsActivity.REFRESH_UNREAD_NOTIFICATIONS_COUNT_ACTION) {
                homeViewModel.loadUnreadNotificationsCount()
            }
        }
    }
    private val notificationsLauncher =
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


    override fun initUI(savedInstanceState: Bundle?) {
        setUpTabsWithViewPager2()
        initTabSelected()
        initNavigateToMap()
        initDriverStatusFragment()
        initProgressContainerHandle()
    }

    private fun initNavigateToMap() {
        homeViewModel.navigateToMapLiveData.observe(viewLifecycleOwner) {
            navigateToMap()
        }
    }

    private fun initTabSelected() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                mainFragmentViewModel.startTabPos.collectLatest {
                    Timber.e("startTabPos $it")
                    binding.tabLayout.getTabAt(it)?.select()
                    handleDriverStatusVisibility(it == 0)
                }
            }
        }
    }

    private fun setUpTabsWithViewPager2() {
        binding.viewPagerMain.isUserInputEnabled = false
        val adapter = MainViewPagerAdapter(childFragmentManager, lifecycle)
        binding.viewPagerMain.adapter = adapter

        binding.viewPagerMain.postDelayed({ binding.viewPagerMain.currentItem = 0 }, 100)

        val tab_layout = binding.tabLayout
        binding.viewPagerMain.offscreenPageLimit = 3

        orderPanelTab = CustomTabLayoutBinding.inflate(layoutInflater)
        orderPanelTab.let { orderPanelTab ->
            orderPanelTab?.tabTitle?.setText(R.string.orders_panel)
            val tab1 = binding.tabLayout.newTab()
            tab1.id = R.id.tab_id_one
            tab1.customView = orderPanelTab?.root
            orderPanelTab?.customTab?.setBackgroundResource(R.drawable.tabselector)
            binding.tabLayout.addTab(tab1)
        }

        runningOrdersTab = CustomTabLayoutBinding.inflate(layoutInflater)
        runningOrdersTab.let { runningOrdersTab ->
            runningOrdersTab?.tabTitle?.setText(R.string.running_order)
            val tab2 = binding.tabLayout.newTab()
            tab2.customView = runningOrdersTab?.root
            tab2.id = R.id.tab_id_two
            runningOrdersTab?.customTab?.setBackgroundResource(R.drawable.tab_selector1)
            binding.tabLayout.addTab(tab2)
        }

        mapTab = CustomTabLayoutBinding.inflate(layoutInflater)
        mapTab.let { mapTab ->
            mapTab?.tabTitle?.setText(R.string.map)
            val tab3 = binding.tabLayout.newTab()
            tab3.id = R.id.tab_id_three
            tab3.customView = mapTab?.root
            mapTab?.customTab?.setBackgroundResource(R.drawable.tab_selector2)
            binding.tabLayout.addTab(tab3)
        }


        TabLayoutMediator(
            tab_layout,
            binding.viewPagerMain
        ) { tab, position ->
            when (position) {
                0 -> {
                    tab.customView = orderPanelTab?.root
                }

                1 -> {
                    tab.customView = runningOrdersTab?.root
                }

                2 -> {
                    tab.customView = mapTab?.root
                }
            }
        }.attach()


        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                Timber.e("onTabSelected ${tab?.position}")
                this@MainFragment.onTabSelected(tab?.position ?: 0)
                handleProgressContainerMargin(tab?.position ?: 0)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.viewPagerMain.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageScrollStateChanged(newPosition: Int) {}

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                Timber.e("onPageSelected $position")
//                onTabSelected(position)
            }
        })
    }

    private fun initProgressContainerHandle() {
        lifecycleScope.launchWhenResumed {
            progressContainerHandler.progressContainerVisibility.distinctUntilChanged()
                .collectLatest {
                    ProgressContainerLogger.i("Update visibility $it")
                    binding.progressContainer.isVisible = it
                    if (it) {
                        removeProgressContainerFragmentIfExists()
                        childFragmentManager.commit {
                            setReorderingAllowed(true)
                            add<HomeProgressContainerFragment>(
                                R.id.progressContainer,
                                tag = HomeProgressContainerFragment.TAG
                            )
                        }
                    } else {
                        removeProgressContainerFragmentIfExists()
                    }
                }
        }
    }

    private fun removeProgressContainerFragmentIfExists() {
        lifecycleScope.launchWhenResumed {
            childFragmentManager.commit {
                setReorderingAllowed(true)
                childFragmentManager.findFragmentByTag(HomeProgressContainerFragment.TAG)
                    ?.let { fragment ->
                        remove(fragment)
                    }
            }
        }
    }

    private fun initDriverStatusFragment() {
        childFragmentManager.commit {
            setReorderingAllowed(true)
            add<DriverStatusFragment>(
                R.id.driverStatus,
                tag = "DriverStatusFragment"
            )
        }
    }

    private fun handleDriverStatusVisibility(isVisible: Boolean) {
        binding.driverStatus.isVisible = isVisible
    }

    private fun handleProgressContainerMargin(tabPosition: Int) {
//        binding.progressContainer.updateLayoutParams<ConstraintLayout.LayoutParams> {
//            val margins = if (tabPosition == 0) 80F else 16F
//            bottomMargin = convertDpToPixel(margins, requireContext()).toInt()
//        }
    }

    private fun onTabSelected(position: Int) {
        mainFragmentViewModel.setSelectedPosition(position)
    }

    private fun navigateToMap() {
        binding.tabLayout.getTabAt(2)?.select()
    }


    override fun createToolbarView(): View {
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

        lifecycleScope.launch {
            stackHolderUseCase.stackHolderObservable.collectLatest {
                toolbarBinging.ibReward.isVisible = it == StackHolderFeature.NONE
            }
        }

        profileViewModel.profileDataLiveData.observe(viewLifecycleOwner) {
            toolbarBinging.profileImageUrl = imageIdentityURL + it.data?.profilePictureUrl
            Timber.d("MainFragment profileImageUrl/ ${imageIdentityURL + it.data?.profilePictureUrl}")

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
//            txtView.text = count.toString()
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
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(
                refreshNotificationsReceiver,
                IntentFilter(AbstractNotificationsActivity.REFRESH_UNREAD_NOTIFICATIONS_COUNT_ACTION),
            )
    }

    private fun unregisterRefreshNotificationsReceiver() {
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(refreshNotificationsReceiver)
    }

    override fun onResume() {
        Timber.e("onResume")
        super.onResume()
        registerRefreshNotificationsReceiver()
        homeViewModel.loadUnreadNotificationsCount()
    }

    override fun onPause() {
        super.onPause()
        unregisterRefreshNotificationsReceiver()
    }

    override val title: String?
        get() = context?.getString(R.string.app_name)

    override val layoutRes: Int
        get() = R.layout.fragment_main


    companion object {
        fun getInstance(): MainFragment? {
            return MainFragment()
        }
    }
}
