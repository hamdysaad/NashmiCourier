package com.mnasat.nashmi.courier.presentation.home.main

import android.os.Bundle
import android.view.View
import androidx.navigation.Navigation
import androidx.viewpager2.widget.ViewPager2
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.utils.ClickUtils
import base.shgardi.basestructure.utils.Timber
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.CustomTabLayoutBinding
import com.mnasat.nashmi.courier.databinding.FragmentMainBinding
import com.mnasat.nashmi.courier.databinding.MainToolbarBinding
import com.mnasat.nashmi.courier.presentation.base.CourierBaseTitleToolbarFragment
import com.mnasat.nashmi.courier.presentation.courierprofile.ProfileViewModel
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import kotlinx.android.synthetic.main.fragment_main.*
import org.koin.androidx.viewmodel.ext.android.sharedViewModel


class MainFragment : CourierBaseTitleToolbarFragment<FragmentMainBinding>() {


    private var orderPanelTab : CustomTabLayoutBinding?=null
    private var runningOrdersTab : CustomTabLayoutBinding?=null
    private var mapTab : CustomTabLayoutBinding?=null
    private val profileViewModel by sharedViewModel<ProfileViewModel>()
    private val mainFragmentViewModel by sharedViewModel<MainFragmentViewModel>()
    private val runningOrderViewModel by sharedViewModel<RunningOrderViewModel>()

    private lateinit var viewPagerAdapter: MainViewPagerAdapter


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        setUpTabs()
        listenSocketMethods()
        setUpTabsWithViewPager2()
    }

    private fun setUpTabsWithViewPager2(){
        val adapter = MainViewPagerAdapter(childFragmentManager, lifecycle)
        viewPagerMain.adapter = adapter

        viewPagerMain.offscreenPageLimit = 3

        orderPanelTab = CustomTabLayoutBinding.inflate(layoutInflater)
        orderPanelTab.let { orderPanelTab->
            orderPanelTab?.tabTitle?.setText(R.string.orders_panel)
            val tab1 = binding.tabLayout.newTab()
            tab1.customView = orderPanelTab?.root
            orderPanelTab?.customTab?.setBackgroundResource(R.drawable.tabselector)
            binding.tabLayout.addTab(tab1)
        }

        runningOrdersTab = CustomTabLayoutBinding.inflate(layoutInflater)
        runningOrdersTab.let { runningOrdersTab->
            runningOrdersTab?.tabTitle?.setText(R.string.running_order)
            val tab2 = binding.tabLayout.newTab()
            tab2.customView = runningOrdersTab?.root
            runningOrdersTab?.customTab?.setBackgroundResource(R.drawable.tab_selector1)
            binding.tabLayout.addTab(tab2)
        }

       mapTab = CustomTabLayoutBinding.inflate(layoutInflater)
        mapTab.let { mapTab->
            mapTab?.tabTitle?.setText(R.string.map)
            val tab3 = binding.tabLayout.newTab()
            tab3.customView = mapTab?.root
            mapTab?.customTab?.setBackgroundResource(R.drawable.tab_selector2)
            binding.tabLayout.addTab(tab3)
        }


        TabLayoutMediator(tab_layout , viewPagerMain){ tab , position->
            when(position){
                0 -> { tab.customView = orderPanelTab?.root
 }
                1 -> { tab.customView = runningOrdersTab?.root
 }
                2 -> { tab.customView = mapTab?.root
 }
            }
        }.attach()

                runningOrderViewModel.startTabPos.observe(viewLifecycleOwner) {
            Timber.e("startTabPos $it")
            tab_layout.getTabAt(it)?.select()
        }


                binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener{
            override fun onTabSelected(tab: TabLayout.Tab?) {
                Timber.e("onTabSelected ${tab?.position}")
                this@MainFragment.onTabSelected(tab?.position ?: 0)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }

        })

        viewPagerMain?.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageScrollStateChanged(newPosition: Int) {}

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {}

            override fun onPageSelected(position: Int) {
                Timber.e("onPageSelected $position")
                onTabSelected(position)
            }
        })
    }

//    private fun setUpTabs() {
//        val adapter = MainViewPagerAdapter(FragmentActivity())
//        adapter.addFragment(OrderPanelFragment(), "orderPanel")
//        adapter.addFragment(RunningOrdersFragment(), "Running orders")
//        adapter.addFragment(HeatMapFragment(), "Map")
//
//        viewPagerMain.offscreenPageLimit = 3
//
//        orderPanelTab = CustomTabLayoutBinding.inflate(layoutInflater)
//        orderPanelTab?.tabTitle?.setText(R.string.orders_panel)
//        val tab1 = binding.tabLayout.newTab()
//        tab1.customView = orderPanelTab!!.root
//        orderPanelTab?.customTab?.setBackgroundResource(R.drawable.tabselector)
//        binding.tabLayout.addTab(tab1)
//
//        runningOrdersTab = CustomTabLayoutBinding.inflate(layoutInflater)
//        runningOrdersTab?.tabTitle?.setText(R.string.running_order)
//        val tab2 = binding.tabLayout.newTab()
//
//        tab2.customView = runningOrdersTab!!.root
//        runningOrdersTab?.customTab?.setBackgroundResource(R.drawable.tab_selector1)
//        binding.tabLayout.addTab(tab2)
//
//        mapTab = CustomTabLayoutBinding.inflate(layoutInflater)
//        mapTab?.let { mapTab ->
//            mapTab.tabTitle.setText(R.string.map)
//            val tab3 = binding.tabLayout.newTab()
//            tab3.customView = mapTab.root
//            mapTab.customTab.setBackgroundResource(R.drawable.tab_selector2)
//            binding.tabLayout.addTab(tab3)
//        }
//
//        viewPagerMain.adapter = adapter
//
//        runningOrderViewModel.startTabPos.observe(viewLifecycleOwner) {
//            Timber.e("startTabPos $it")
//            tab_layout.getTabAt(it)?.select()
//        }
//
//        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener{
//            override fun onTabSelected(tab: TabLayout.Tab?) {
//                Timber.e("onTabSelected ${tab?.position}")
//                this@MainFragment.onTabSelected(tab?.position ?: 0)
//            }
//
//            override fun onTabUnselected(tab: TabLayout.Tab?) {
//            }
//
//            override fun onTabReselected(tab: TabLayout.Tab?) {
//            }
//
//        })
//        viewPagerMain?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
//            override fun onPageScrollStateChanged(newPosition: Int) {}
//
//            override fun onPageScrolled(
//                position: Int,
//                positionOffset: Float,
//                positionOffsetPixels: Int
//            ) {}
//
//            override fun onPageSelected(position: Int) {
//                Timber.e("onPageSelected $position")
//                onTabSelected(position)
//            }
//        })
//
//
//    }

    private fun listenSocketMethods() {
        mainFragmentViewModel.listenSocketMethods()
    }

    private fun onTabSelected(position: Int) {
        runningOrderViewModel.setSelectedPosition(position)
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
                activity?.let { it1 -> Navigation.findNavController(it1, R.id.my_nav_host_fragment).navigate(R.id.courierRewards, null, navOptions) }
            }
        }

        profileViewModel.profileDataLiveData.observe(viewLifecycleOwner){
            toolbarBinging.profileImageUrl = imageIdentityURL + it.data?.profilePictureUrl
        }

        toolbarBinging.ibNotification.setOnClickListener {
            ClickUtils.canClick {
                activity?.let { it1 -> Navigation.findNavController(it1, R.id.my_nav_host_fragment).navigate(R.id.notificationsFragment, null, navOptions) }
            }
        }

        toolbarBinging.profileImageIV.setOnClickListener {
            activity?.let { it1 -> Navigation.findNavController(it1, R.id.my_nav_host_fragment).navigate(R.id.sideMenuFragment) }
        }
    }

    override val title: String?
        get() = context?.getString(R.string.app_name)

    override val layoutRes: Int
        get() = R.layout.fragment_main

    override fun initUI(savedInstanceState: Bundle?) {}


}
