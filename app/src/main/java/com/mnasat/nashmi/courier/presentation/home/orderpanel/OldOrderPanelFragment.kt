//package com.mnasat.nashmi.courier.presentation.home.orderpanel
//
//
//import android.content.Context
//import android.location.Location
//import android.os.Bundle
//import android.util.Log
//import android.view.View
//import androidx.activity.addCallback
//import androidx.lifecycle.LiveData
//import androidx.lifecycle.Observer
//import androidx.lifecycle.lifecycleScope
//import androidx.lifecycle.observe
//import androidx.recyclerview.widget.LinearLayoutManager
//import base.shgardi.basestructure.base.authentication.ProfilePref
//import base.shgardi.basestructure.data_layer.Resource
//import base.shgardi.basestructure.data_layer.Status
//import base.shgardi.basestructure.utils.ToastUtils
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.databinding.FragmentOrderPanelBinding
//import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
//import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
//import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
//import com.mnasat.nashmi.courier.presentation.home.main.MainFragmentViewModel
//import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
//import com.mnasat.nashmi.courier.presentation.models.OrderModel
//import com.mnasat.nashmi.courier.presentation.utiles.ListItemsUtils
//import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.HIGHEST_PRICE
//import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.NEARBY
//import com.mnasat.nashmi.courier.presentation.utiles.doToast
//import com.mnasat.nashmi.courier.presentation.waitforreview.WaitingForReviewDialog
//import com.mnasat.nashmi.courier.ui.multiple.other.setActiveAndDimmedViewBackgroundDrawable
//import kotlinx.android.synthetic.main.fragment_order_panel.*
//import kotlinx.coroutines.Job
//import kotlinx.coroutines.delay
//import kotlinx.coroutines.launch
//import org.koin.android.ext.android.inject
//import org.koin.androidx.viewmodel.ext.android.sharedViewModel
//import timber.log.Timber
//
//
//class OldOrderPanelFragment : CourierAppBaseAFragment<FragmentOrderPanelBinding>() {
//
//    private var switchToOnlineJob: Job? = null
//    val profilePref by inject<ProfilePref>()
//    private var currentLatLng: Location? = null
//
//    val runningOrderVM by sharedViewModel<RunningOrderViewModel>()
//
//    private val orderPanelVM by sharedViewModel<OrderPanelViewModel>()
//
//    private val mainFragmentViewModel by sharedViewModel<MainFragmentViewModel>()
//
//    private var orderQueuelistItemsUtils: ListItemsUtils? = null
//
//    override val layoutRes: Int
//        get() = R.layout.fragment_order_panel
//
//
//    private lateinit var mAdapter: OrderPanelAdapter
//    private var filterType = NEARBY
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        orderPanelVM.currentLocation.observe(viewLifecycleOwner) { location ->
//
//            currentLatLng = location
//
//        }
//
//        initSwitchBtn()
//
//        getRunningOrder()
//
//        addListeners()
//
//        addObservers()
//
//        initQueueAdapter()
//
//    }
//
//    private fun getRunningOrder() {
//        runningOrderVM.runningOrdersLiveData.observe(viewLifecycleOwner) {
//
//            when (it.status) {
//
//                Status.LOADING -> {
//                }
//
//                Status.SUCCESS -> {
//                    val canChangeState = it.data.isNullOrEmpty()
//                    binding.toggleSwitch.isEnabled = canChangeState
//                    Log.e("canChangeState=", canChangeState.toString())
//                    updateNotConnectedText()
//                }
//
//                else -> ToastUtils.showErrorToast(
//                    requireActivity(), it.message
//                        ?: getString(R.string.anErrorOccured)
//                )
//            }
//        }
//
//    }
//
//    override fun initUI(savedInstanceState: Bundle?) {
//
//
//    }
//
//    private fun initSwitchBtn() {
//
//        Timber.e("initSwitchBtn")
//
//        orderPanelVM.statusLiveDate.observe(viewLifecycleOwner, Observer {
//
//            it ?: return@Observer
//
//
//            when (it.status) {
//
//                Status.SUCCESS -> {
//                    onToggleSwitchChanged(it.data ?: false)
//                }
//
//                else -> {
//                }
//            }
//        })
//
//        profilePref.profileDataLD.observe(viewLifecycleOwner, {
//            if (it.isActivated == false) {
//                binding.toggleSwitch.isOn = false
//                changeDriverStatus(false)
//            }
//        })
//
//
//        binding.toggleSwitch.setOnToggledListener { _, isOn ->
//            if (profilePref.getUserInfo().isActivated == false) {
//                WaitingForReviewDialog.showDialog(requireActivity())
//                lifecycleScope.launch {
//                    delay(1000)
//                    binding.toggleSwitch.isOn = false
//                }
//                return@setOnToggledListener
//            }
//
//            changeDriverStatus(isOn)
//        }
//
//    }
//
//
//    private fun updateNotConnectedText(
//        isOnline: Boolean = true,
//        isActivated: Boolean? = profilePref.getUserInfo().isActivated
//    ) {
//        if (!isOnline || isActivated == false) {
//            binding.tvNotConnected.text = getString(R.string.you_cant_receive_orders)
//            return
//        }
//
//        binding.tvNotConnected.text = if (binding.toggleSwitch.isEnabled)
//            getString(R.string.ready_for_receive_orders) else
//            getString(R.string.you_cant_do_that)
//    }
//
//    private fun onToggleSwitchChanged(isOn: Boolean) {
//        updateNotConnectedText(isOn)
//        when (isOn) {
//            false -> {
//                showNotConnected()
//            }
//
//            else -> {
//                visibleOrderList()
//            }
//        }
//    }
//
//
//    private fun changeDriverStatus(isOn: Boolean) {
//
//        orderPanelVM.changeDriverStatus(ChangeDriverStatusModel().apply {
//            isOnline = isOn
//            latitude = currentLatLng?.latitude
//            longitude = currentLatLng?.longitude
//        })
//    }
//
//    private fun initQueueAdapter() {
//
//        orderQueuelistItemsUtils =
//            ListItemsUtils(context, binding.rvListQueue, binding.swiperefreshOrderPanel)
//
//        mAdapter = OrderPanelAdapter(
//            mContext = requireContext(),
//            currentLatLng = orderPanelVM.currentLocaton,
//            refresh = { refresh() }) { onOrderItemClick(it) }
//
//
//        binding.rvListQueue.apply {
//            layoutManager = LinearLayoutManager(activity)
//        }
//
//        orderQueuelistItemsUtils?.listAdapter = mAdapter
//
//        orderQueuelistItemsUtils?.refresh = { refresh() }
//
//    }
//
//    private fun onOrderItemClick(it: OrderModel?) {
//        Timber.e("order id ${it?.id}")
//
//
//        if (it == null) {
//            doToast(requireContext(), getString(R.string.orderNotFound))
//            return
//        }
//
//        it.id?.let { it1 -> navigateToMapOrderDetails(it1, it.deliveryFee) }
//    }
//
//    private fun refresh() {
//        MainActivity.sendRefreshOrderPanelBoradCast(context, filterType)
//    }
//
//    private fun addObservers() {
//
//        orderPanelVM.orderQueueRes.observe(viewLifecycleOwner, Observer {
//
//            hideSwipeToRefresh()
//
//            when (it.status) {
//
//                Status.LOADING -> showSwipeToRefresh()
//
//                Status.EMPTY, Status.SUCCESS -> {
//
//                    if (it.data != null) {
//                        mAdapter.currentLatLng = orderPanelVM.currentLocaton
//                        orderQueuelistItemsUtils?.updateData(it)
//                    }
//
//                }
//
//                else -> {
//                }
//            }
//
//            it ?: return@Observer
//        })
//
//        orderPanelVM.addOrderToQueueFromSocket.observe(viewLifecycleOwner, Observer {
//            Timber.e("$it")
//            it ?: return@Observer
//            orderQueuelistItemsUtils?.updateData(Resource.success(it))
//        })
//
//        orderPanelVM.removeOrderFromListQueueSocket.observe(viewLifecycleOwner, Observer {
//            Timber.e("$it")
//            it ?: return@Observer
//            orderQueuelistItemsUtils?.updateData(Resource.success(it))
//        })
//
//        orderPanelVM.orderedCanceledSocket.observe(viewLifecycleOwner, Observer {
//            getRunningOrder()
//            orderPanelVM.refresh()
//        })
//
//        orderPanelVM.orderedUpdatedSocket.observe(viewLifecycleOwner, Observer {
//            getRunningOrder()
//            orderPanelVM.refresh()
//        })
//
//    }
//
//    private fun hideSwipeToRefresh() {
//        binding.swiperefreshOrderPanel.isRefreshing = false
//    }
//
//    private fun showSwipeToRefresh() {
//        binding.swiperefreshOrderPanel.isRefreshing = true
//    }
//
//    private fun visibleOrderList() {
//        if (switchToOnlineJob?.isActive == true)
//            return
//
//        if (!isResumed)
//            return
//
//        switchToOnlineJob = lifecycleScope.launch {
//            binding.orderPanelCotainer.let {
//                it.removeAllViews()
//                it.addView(inflateLayout(R.layout.layout_online_to_offline))
//            }
//
//            delay(1300)
//
//            binding.orderPanelCotainer.let {
//                it.removeAllViews()
//                it.addView(binding.orderPanelContent)
//            }
//        }
//
//
//    }
//
//    private fun showNotConnected() {
//        try {
//
//            binding.orderPanelCotainer.let {
//                it.removeAllViews()
//                it.addView(inflateLayout(R.layout.layout_not_connected))
//            }
//        } catch (e: Exception) {
//
//        }
//    }
//
//    private fun addListeners() {
//        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
//            requireActivity().moveTaskToBack(true)
//        })
//
//
//        binding.tvNearby.setOnClickListener {
//            if (filterType != NEARBY) {
//                filterType = NEARBY
//                setActiveAndDimmedViewBackgroundDrawable(
//                    tvNearby,
//                    tvHighestPrice,
//                    NEARBY,
//                    requireActivity()
//                )
//                //   setTapsBackground(tvNearby, tvHighestPrice, NEARBY, requireActivity())
//                refresh()
//            }
//        }
//
//        binding.tvHighestPrice.setOnClickListener {
//            if (filterType != HIGHEST_PRICE) {
//                filterType = HIGHEST_PRICE
//                setActiveAndDimmedViewBackgroundDrawable(
//                    tvHighestPrice,
//                    tvNearby,
//                    NEARBY,
//                    requireActivity()
//                )
//                //   setTapsBackground(tvHighestPrice, tvNearby, HIGHEST_PRICE, requireActivity())
//                refresh()
//            }
//        }
//
//    }
//
//    private fun navigateToMapOrderDetails(orderId: String, integrationDeliveryFee: Double?) {
//        if (activity is MainActivity) {
//            (activity as MainActivity).navigateToMapOrderDetailsFragment(
//                orderId,
//                integrationDeliveryFee
//            )
//        }
//    }
//
//    override fun onAttach(context: Context) {
//        super.onAttach(context)
//        Timber.e("onAttach")
//
//    }
//
//    fun getDriverState(): LiveData<Resource<Boolean?>> {
//        return orderPanelVM.statusLiveDate
//    }
//
//}
