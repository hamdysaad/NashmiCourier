package com.mnasat.nashmi.courier.presentation.home.main

import android.os.Bundle
import android.view.View
import androidx.navigation.Navigation
import androidx.viewpager.widget.ViewPager
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.utils.ClickUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentMainBinding
import com.mnasat.nashmi.courier.databinding.MainToolbarBinding
import com.mnasat.nashmi.courier.presentation.base.CourierBaseTitleToolbarFragment
import com.mnasat.nashmi.courier.presentation.courierprofile.ProfileViewModel
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.utiles.ARG_SPECIFIC_MAIN_TAB
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import kotlinx.android.synthetic.main.fragment_main.*
import kotlinx.android.synthetic.main.main_toolbar.*
import org.koin.androidx.viewmodel.ext.android.sharedViewModel


class MainFragment : CourierBaseTitleToolbarFragment<FragmentMainBinding>() {


    private val profileViewModel by sharedViewModel<ProfileViewModel>()
    private val mainFragmentViewModel by sharedViewModel<MainFragmentViewModel>()
    private val runningOrderViewModel by sharedViewModel<RunningOrderViewModel>()

    private lateinit var viewPagerAdapter: MainViewPagerAdapter


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewPager()
        setSpecificTab()
        listenSocketMethods()
       addObservers()

    }

    private fun listenSocketMethods() {
        mainFragmentViewModel.listenSocketMethods()
    }

    private fun addObservers() {
        runningOrderViewModel.runningOrdersLiveData.observe(viewLifecycleOwner) {
            if (it.data?.isNullOrEmpty() == true) {
                if (getAppLanguage() == "en-US") {
                    segmented_control.setSelectedSegment(0)
                } else {
                    segmented_control.setSelectedSegment(2)
                }
            } else
                segmented_control.setSelectedSegment(1)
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

        viewPagerMain.offscreenPageLimit = 3
        segmented_control.setOnSegmentSelectRequestListener {
            if (getAppLanguage() == "en-US") {
                viewPagerMain.currentItem = it.sectionPosition
            } else {
                viewPagerMain.currentItem = 2 - it.sectionPosition
            }
            true
        }

        if (getAppLanguage() == "en-US") {
            segmented_control.setSelectedSegment(0)
        } else {
            segmented_control.setSelectedSegment(2)
        }


        viewPagerAdapter = MainViewPagerAdapter(childFragmentManager, this.requireContext())
        viewPagerMain?.adapter = viewPagerAdapter
        viewPagerMain?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {

            override fun onPageScrollStateChanged(newPosition: Int) {
            }

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                if (getAppLanguage() == "en-US") {
                    segmented_control.setSelectedSegment(position)
                } else {
                    segmented_control.setSelectedSegment(2 - position)
                }
            }

        })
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
                activity?.let { it1 -> Navigation.findNavController(it1, R.id.my_nav_host_fragment).navigate(R.id.notificationsFragment, null, navOptions) }
            }
        }

        profileViewModel.profileDataLiveData.observe(viewLifecycleOwner){
            toolbarBinging.profileImageUrl = imageIdentityURL + it.data?.profilePictureUrl
        }

        toolbarBinging.ibNotification?.setOnClickListener {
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
