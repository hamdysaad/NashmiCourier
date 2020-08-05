package com.mnasat.nashmi.courier.revamp.home.main

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.viewpager.widget.ViewPager
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.send_driver_location.Location
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.UPDATE_DRIVER_LOCATION
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.multiple.bean.HomeTabs
import com.mnasat.nashmi.courier.ui.multiple.other.FragmentLifecycle
import com.mnasat.nashmi.courier.ui.multiple.other.MainViewPagerAdapter
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.RunningOrderVM
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.custom_dialog_auth.view.*
import kotlinx.android.synthetic.main.fragment_main.*
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel


class MainFragment : BaseFragment() {

    val model by sharedViewModel<MainFragmentViewModel>()
    val runningOrderVM by viewModel<RunningOrderVM>()

    var currentLatLng: LatLng? = null
    var hasOrder: Boolean = false
    lateinit var viewPagerAdapter: MainViewPagerAdapter

    companion object {
        var instance: MainFragment? = null
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        instance = this

        runningOrderVM.runningOrdersLiveData.value = null

        return inflater.inflate(R.layout.fragment_main, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initUI()

        initViewPager()

        setSpecificTab()

        listenSocketMethods()

        addListeners()

        addObservers()

    }

    private fun listenSocketMethods() {
        model.listenSocketMethods()
    }

    private fun getCurrentLocation() {
        FusedLocationUtils(requireActivity()).requestLocationUpdates()?.observe(this, Observer {
            currentLatLng = LatLng(it.latitude, it.longitude)
            model.getOrderQueue(it.latitude, it.longitude)
            sendCurrentLocation()
        })
    }


    private fun addObservers() {

        runningOrderVM.runningOrdersLiveData.observe(viewLifecycleOwner , Observer {
            hideDialogLoading()
            it ?: return@Observer
            switchConnect(!it.response.isNullOrEmpty())
        })


        model.changeDriverStatusLiveData.observe(viewLifecycleOwner, Observer {
            if (it?.response == null)
                return@Observer

            MainActivity.instance!!.isConnected = it.response.isOnline
            VibrationUtils.playVibrationTick(requireContext(), 75)
            MainActivity.instance?.statusLiveDate?.postValue(it.response.isOnline)

        })

        model.orderReceivedLiveData.observe(viewLifecycleOwner, Observer {
            if (viewPagerMain?.currentItem == HomeTabs.RUNNING_ORDER)
                viewPagerMain?.currentItem = HomeTabs.ORDER_PANEL
        })

    }

    private fun sendCurrentLocation() {
        model.signalRService.sendMessage(UPDATE_DRIVER_LOCATION,
                SendDriverLocationModel().apply {
                    location = Location().apply {
                        latitude = currentLatLng?.latitude
                        longitude = currentLatLng?.longitude
                    }
                    orderId = FastSave.getInstance().getString(ORDER_ID, "")
                })
    }

    private fun addListeners() {
        toggleSwitch?.setOnToggledListener { _, isOn ->

            checkInternetConnection{

                if(isOn){
                  changeDriverState(isOn)
                }else{
                    showDialogLoading()
                    runningOrderVM.getRunningOrders()
                }

            }
        }

    }

    private fun changeDriverState(isOn: Boolean) {
        model.changeDriverStatus(ChangeDriverStatusModel().apply {
            isOnline = isOn
            latitude = currentLatLng?.latitude
            longitude = currentLatLng?.longitude
        })
    }

    private fun switchConnect(hasOrder: Boolean) {

            if (hasOrder) {
                doToast(requireContext(), getString(R.string.you_have_running_order))
                Handler(Looper.getMainLooper()).postDelayed({ toggleSwitch?.isOn = true }, 400)
                if (currentLatLng == null) {
                    doToast(requireContext(), getString(R.string.open_gps))
                    return
                }

            } else {
               changeDriverState(false)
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

    private fun initUI() {
        (activity as MainActivity).showOrHideToolbarButtonsButton(true)
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name))
        MainActivity.instance?.statusLiveDate?.observe(viewLifecycleOwner, Observer { isOnline ->
            toggleSwitch?.isOn = isOnline
            if(isOnline)
                model.getOrderQueue(currentLatLng?.latitude, currentLatLng?.longitude)

        })
    }

    override fun onResume() {
        super.onResume()
        initUI()
        getCurrentLocation()
    }

    private fun initViewPager() {

        model.selectedTab.observe(viewLifecycleOwner, Observer {
            segmented_control.setSelectedSegment(it)
        })

        viewPagerMain.offscreenPageLimit = 3

        if (getAppLanguage() == "en-US") {
           model.setSelectedTab(0)
        } else {
            model.setSelectedTab(2)
        }
        segmented_control.setOnSegmentSelectRequestListener {
            if (getAppLanguage() == "en-US") {
                viewPagerMain.currentItem = it.sectionPosition
            } else {
                viewPagerMain.currentItem = 2 - it.sectionPosition

            }
            true
        }

        viewPagerAdapter = MainViewPagerAdapter(childFragmentManager, this.requireContext())
        viewPagerMain?.adapter = viewPagerAdapter
        viewPagerMain?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            var currentPosition = 0

            override fun onPageScrollStateChanged(newPosition: Int) {

            }

            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
            }

            override fun onPageSelected(position: Int) {
//                (viewPagerAdapter.getItem(position) as FragmentLifecycle).onResumeFragment()
//                (viewPagerAdapter.getItem(currentPosition) as FragmentLifecycle).onPauseFragment()


                if (getAppLanguage() == "en-US") {
                    model.setSelectedTab(position)
//                    segmented_control.setSelectedSegment(currentPosition)
                } else {
                    model.setSelectedTab(2 - position)
//                    segmented_control.setSelectedSegment(2 - currentPosition)
                }

            }

        })
    }

}
