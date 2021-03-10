package com.mnasat.nashmi.courier.revamp.home.order_panel


import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.addCallback
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.observe
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ToastUtils
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentOrderPanelBinding
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.revamp.base_integration.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.revamp.base_integration.ListItemsUtils
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter.NEARBY
import com.mnasat.nashmi.courier.ui.multiple.other.ListQueueAdapter
import com.mnasat.nashmi.courier.ui.multiple.other.setTapsBackground
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.RunningOrderVM
import com.mnasat.nashmi.courier.utilis.VibrationUtils
import com.mnasat.nashmi.courier.utilis.checkInternet
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.android.synthetic.main.fragment_order_panel.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber


class OrderPanelFragment : CourierAppBaseAFragment<FragmentOrderPanelBinding>(), ListQueueAdapter.OnListQueueOrdersItemClickListener {

    val profilePref by inject<ProfilePref>()
    private var currentLatLng: LatLng? = null

    val runningOrderVM by sharedViewModel<RunningOrderVM>()

    private val orderPanelVM by sharedViewModel<OrderPanelViewModel>()

    private var orderQueuelistItemsUtils: ListItemsUtils? = null

    override val layoutRes: Int
        get() = R.layout.fragment_order_panel


    private lateinit var mAdapter: OrderPanelAdapterV1
    private var queue = ArrayList<QueueItem>()
    private var filterType = NEARBY

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        getCurrentLocation {
            it ?: return@getCurrentLocation
            currentLatLng = LatLng(it.latitude, it.longitude)
        }

        initSwitchBtn()

        addListeners()

        addObservers()

        initQueueAdapter()

    }

    override fun initUI(savedInstanceState: Bundle?) {


    }

    private fun initSwitchBtn() {

        Timber.e("initSwitchBtn")

        orderPanelVM.statusLiveDate.observe(viewLifecycleOwner, Observer {

            it ?: return@Observer


            when (it.status) {

                Status.SUCCESS -> {
                    onToggleSwitchChecked(it.data ?: false)
                }

                else -> {}
            }
        })

        toggleSwitch?.setOnClickListener {

            Timber.e(" toggleSwitch?.setOnClickListener  %s", toggleSwitch?.isOn)

            val isOn = !(toggleSwitch?.isOn ?: false)

            onChangeDriverState(isOn)
        }

        toggleSwitch?.setOnToggledListener { _, isOn ->
            Timber.e(" toggleSwitch?.setOnToggledListener  %s", isOn)
            onToggleSwitchChecked(isOn )
        }


        /*toggleSwitch?.setOnToggledListener { _, isOn ->
            activity?.runOnUiThread {
                checkInternetConnection {
                    getCurrentLocation {
                        it ?: return@getCurrentLocation
                        currentLatLng = LatLng(it.latitude, it.longitude)
                        if (isOn) {
                            if (profilePref.getUserInfo().isActivated == false) {
                                MainActivity.instance?.showWaitingForReviewDialog()
                                Handler(Looper.getMainLooper()).postDelayed({ toggleSwitch?.isOn = false }, 400)
                                return@getCurrentLocation
                            }
                            changeDriverState(isOn)
                        } else {

                            runningOrderVM.getRunningOrdersLd().observe(viewLifecycleOwner) {

                                hideDialogLoading()

                                when (it.status) {


                                    Status.LOADING -> showDialogLoading()

                                    Status.SUCCESS -> {
                                        switchConnect(!it.data?.response.isNullOrEmpty())
                                    }

                                    else -> ToastUtils.showErrorToast(requireActivity(), it.message
                                            ?: getString(R.string.anErrorOccured))
                                }

                            }
                        }
                    }
                }
            }
        }*/
    }

    private fun onChangeDriverState(isOn: Boolean) {

        //toggleSwitch?.isOn = isOn

        if (!isOn) {

            runningOrderVM.getRunningOrdersLd().observe(viewLifecycleOwner) {

                //hideDialogLoading()

                when (it.status) {


                    Status.LOADING -> {}

                    Status.SUCCESS -> {
                        switchConnect(!it.data?.response.isNullOrEmpty(), isOn)
                    }

                    else -> ToastUtils.showErrorToast(requireActivity(), it.message
                            ?: getString(R.string.anErrorOccured))
                }
            }
        }

        else if (profilePref.getUserInfo().isActivated == false || profilePref.newUserWaitForReview == true) {

            MainActivity.instance?.showWaitingForReviewDialog()
            Handler(Looper.getMainLooper()).postDelayed({ onToggleSwitchChecked(false)}, 1000)

        } else
            switchConnect(false, isOn)
    }

    private fun onToggleSwitchChecked(isOn: Boolean) {
        checkOnlineStatus(isOn)
        VibrationUtils.playVibrationTick(requireContext(), 75)
        toggleSwitch?.isOn = isOn
    }

    private fun updateViewBasedConnected(isOnline: Boolean) {
        Timber.e("isOnline $isOnline")
        checkOnlineStatus(isOnline)

        if (toggleSwitch?.isOn != isOnline)
            toggleSwitch?.isOn = isOnline
    }

    private fun checkOnlineStatus(isOnline: Boolean) {
        when (isOnline) {
            false -> showNotConnected()
            else -> visibleOrderList()
        }

    }

    private fun changeDriverState(isOn: Boolean) {
        orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
            isOnline = isOn
            latitude = currentLatLng?.latitude
            longitude = currentLatLng?.longitude
        })
    }

    private fun switchConnect(hasOrder: Boolean, isOn: Boolean) {

        if (hasOrder) {
            doToast(requireContext(), getString(R.string.you_have_running_order))
            Handler(Looper.getMainLooper()).postDelayed({ onToggleSwitchChecked(true)}, 400)
            if (currentLatLng == null) {
                doToast(requireContext(), getString(R.string.open_gps))
                return
            }



        } else {
            changeDriverState(isOn)
        }
    }

    private fun initQueueAdapter() {

        orderQueuelistItemsUtils = ListItemsUtils(context, binding.rvListQueue, binding.swiperefreshOrderPanel)

        mAdapter = OrderPanelAdapterV1(
                mContext = requireContext(),
                currentLatLng = orderPanelVM.currentLocaton,
                refresh = { refresh() }) { onOrderItemClick(it) }


        binding.rvListQueue.apply {
            layoutManager = LinearLayoutManager(activity)
        }

        orderQueuelistItemsUtils?.listAdapter = mAdapter

        orderQueuelistItemsUtils?.refresh = { refresh() }

    }

    private fun onOrderItemClick(it: OrderModel?) {
        Timber.e("order id ${it?.id}")


        if (it == null) {
            doToast(requireContext(), getString(R.string.orderNotFound))
            return
        }

        it.id?.let { it1 -> navigateToMapOrderDetails(it1, it.deliveryFee) }
    }

    private fun refresh() {
        MainActivity.sendRefreshOrderPanelBoradCast(context, filterType)
    }

    private fun addObservers() {

        orderPanelVM.orderQueueRes.observe(viewLifecycleOwner, Observer {

            hideSwipeToRefresh()

            when (it.status) {

                Status.LOADING -> showSwipeToRefresh()

                Status.EMPTY, Status.SUCCESS -> {

                    if (it.data != null) {
                        mAdapter.currentLatLng = orderPanelVM.currentLocaton
                        orderQueuelistItemsUtils?.updateData(it)
                    }

                }

                else -> {
                }
            }

            it ?: return@Observer
        })

        orderPanelVM.addOrderToQueueFromSocket.observe(viewLifecycleOwner, Observer {
            Timber.e("$it")
            it ?: return@Observer
            orderQueuelistItemsUtils?.updateData(Resource.success(it))
        })

        orderPanelVM.removeOrderFromListQueueSocket.observe(viewLifecycleOwner, Observer {
            Timber.e("$it")
            it ?: return@Observer
            orderQueuelistItemsUtils?.updateData(Resource.success(it))
        })

        orderPanelVM.orderedCanceledSocket.observe(viewLifecycleOwner, Observer {
            orderPanelVM.refresh()
        })

    }

    private fun hideSwipeToRefresh() {
        binding.swiperefreshOrderPanel.isRefreshing = false
    }

    private fun showSwipeToRefresh() {
        binding.swiperefreshOrderPanel.isRefreshing = true
    }

    private fun visibleOrderList() {
        try {

            binding.orderPanelCotainer.let {
                it.removeAllViews()
                it.addView(binding.orderPanelContent)
            }
        } catch (e: Exception) {

        }
    }

    private fun showNotConnected() {
        try {

            binding.orderPanelCotainer.let {
                it.removeAllViews()
                it.addView(inflateLayout(R.layout.layout_not_connected))
            }
        } catch (e: Exception) {

        }
    }


    private fun addListeners() {
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            requireActivity().moveTaskToBack(true)
        })


        binding.tvNearby.setOnClickListener {
            if (filterType != NEARBY) {
                filterType = NEARBY
                setTapsBackground(tvNearby, tvHighestPrice, NEARBY, requireActivity())
                refresh()
            }
        }

        binding.tvHighestPrice.setOnClickListener {
            if (filterType != HIGHEST_PRICE) {
                filterType = HIGHEST_PRICE
                setTapsBackground(tvHighestPrice, tvNearby, HIGHEST_PRICE, requireActivity())
                refresh()
            }
        }

    }

    override fun onListQueueOrdersItemClick(position: Int) {


        checkInternetConnection {

        }

        if (!checkInternet(requireContext())) {
            return
        }

        if (queue.isEmpty())
            return

        if (position >= queue.size)
            return

        navigateToMapOrderDetails(queue[position].id, queue[position].deliveryFee)


    }

    private fun navigateToMapOrderDetails(orderId: String, integrationDeliveryFee: Double?) {
        if (activity is MainActivity) {
            (activity as MainActivity).navigateToMapOrderDetailsFragment(orderId, integrationDeliveryFee)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        Timber.e("onRequestPermissionsResult")
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        Timber.e("onAttach")

        if (context is MainActivity)
            context.orderPanelFragment = this
    }

    fun getDriverState(): LiveData<Resource<Boolean?>> {
        return orderPanelVM.statusLiveDate
    }

}
