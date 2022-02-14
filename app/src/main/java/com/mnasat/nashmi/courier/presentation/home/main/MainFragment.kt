package com.mnasat.nashmi.courier.presentation.home.main

import android.os.Bundle
import android.view.Gravity
import android.view.View
import androidx.fragment.app.FragmentManager
import androidx.navigation.Navigation
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.utils.ClickUtils
import com.google.android.gms.maps.MapFragment
import com.google.android.material.tabs.TabLayout
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.CustomTabLayoutBinding
import com.mnasat.nashmi.courier.databinding.FragmentMainBinding
import com.mnasat.nashmi.courier.databinding.MainToolbarBinding
import com.mnasat.nashmi.courier.presentation.base.CourierBaseTitleToolbarFragment
import com.mnasat.nashmi.courier.presentation.courierprofile.ProfileViewModel
import com.mnasat.nashmi.courier.presentation.home.map.HeatMapFragment
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelFragment
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrdersFragment
import com.mnasat.nashmi.courier.presentation.utiles.ARG_SPECIFIC_MAIN_TAB
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import kotlinx.android.synthetic.main.fragment_main.*
import okhttp3.internal.notifyAll
import org.koin.android.ext.android.bind
import org.koin.androidx.viewmodel.ext.android.sharedViewModel


class MainFragment : CourierBaseTitleToolbarFragment<FragmentMainBinding>() {


    private var orderPanelTab : CustomTabLayoutBinding?=null
    private var runningOrdersTab : CustomTabLayoutBinding?=null
    private var mapTab : CustomTabLayoutBinding?=null
    private val profileViewModel by sharedViewModel<ProfileViewModel>()
    private val mainFragmentViewModel by sharedViewModel<MainFragmentViewModel>()
    private val runningOrderViewModel by sharedViewModel<RunningOrderViewModel>()


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpTabs()
        initViewPager()
        setSpecificTab()
        listenSocketMethods()
        addObservers()

    }

    private fun setUpTabs() {
        val adapter = MainViewPagerAdapter(requireFragmentManager())
        adapter.addFragment(OrderPanelFragment(), "orderPanel")
        adapter.addFragment(RunningOrdersFragment(), "Running orders")
        adapter.addFragment(HeatMapFragment(), "Map")

        viewPagerMain.adapter = adapter
        tab_layout.setupWithViewPager(viewPagerMain)

        orderPanelTab = CustomTabLayoutBinding.inflate(layoutInflater)
        orderPanelTab?.tabTitle?.setText(R.string.orders_panel)
        binding.tabLayout.getTabAt(0)?.customView = orderPanelTab!!.root
//        tab_layout.getChildAt(0).setBackgroundResource(R.drawable.tabselector)
        orderPanelTab?.backgro?.setBackgroundResource(R.drawable.tabselector)

        runningOrdersTab = CustomTabLayoutBinding.inflate(layoutInflater)
        runningOrdersTab?.tabTitle?.setText(R.string.running_order)
        binding.tabLayout.getTabAt(1)?.customView = runningOrdersTab!!.root
        runningOrdersTab?.backgro?.setBackgroundResource(R.drawable.tab_selector1)

        mapTab = CustomTabLayoutBinding.inflate(layoutInflater)
        mapTab?.tabTitle?.setText(R.string.map)
        binding.tabLayout.getTabAt(2)?.customView = mapTab!!.root
        mapTab?.backgro?.setBackgroundResource(R.drawable.tab_selector2)
    }

    private fun listenSocketMethods() {
        mainFragmentViewModel.listenSocketMethods()
    }

    private fun addObservers() {
        runningOrderViewModel.runningOrdersLiveData.observe(viewLifecycleOwner) {
            if (it.data?.isNullOrEmpty() == true) {
                if (getAppLanguage() == "en-US") {
                    tab_layout.getTabAt(0)?.select()
                } else {
                    tab_layout.getTabAt(2)?.select()
                }
            } else
                tab_layout.getTabAt(1)?.select()
        }
    }

    private fun setSpecificTab() {
        if (arguments == null)
            return

        arguments.let {
            val desiredTab = it?.getInt(ARG_SPECIFIC_MAIN_TAB)
            viewPagerMain.currentItem = desiredTab!!
        }
    }



    private fun initViewPager() {
//
//        viewPagerMain.offscreenPageLimit = 3
//        segmented_control.setOnSegmentSelectRequestListener {
//            if (getAppLanguage() == "en-US") {
//                viewPagerMain.currentItem = it.sectionPosition
//            } else {
//                viewPagerMain.currentItem = 2 - it.sectionPosition
//            }
//            true
//        }
//
//        if (getAppLanguage() == "en-US") {
//            segmented_control.setSelectedSegment(0)
//        } else {
//            segmented_control.setSelectedSegment(2)
//        }
//
//
//        viewPagerAdapter = MainViewPagerAdapter(childFragmentManager, this.requireContext())
//        viewPagerMain?.adapter = viewPagerAdapter
//        viewPagerMain?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
//
//            override fun onPageScrollStateChanged(newPosition: Int) {
//            }
//
//            override fun onPageScrolled(
//                position: Int,
//                positionOffset: Float,
//                positionOffsetPixels: Int
//            ) {
//            }
//
//            override fun onPageSelected(position: Int) {
//                if (getAppLanguage() == "en-US") {
//                    segmented_control.setSelectedSegment(position)
//                } else {
//                    segmented_control.setSelectedSegment(2 - position)
//                }
//            }
//
//        })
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
                activity?.let { it1 -> Navigation.findNavController(it1, R.id.my_nav_host_fragment).navigate(R.id.notificationsFragment, null, navOptions) }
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
