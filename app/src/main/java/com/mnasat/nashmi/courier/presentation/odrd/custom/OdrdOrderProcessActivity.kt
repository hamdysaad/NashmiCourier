//package com.mnasat.nashmi.courier.presentation.odrd.custom
//
//import android.content.res.Resources
//import android.os.Build
//import android.os.Bundle
//import android.view.View
//import android.view.ViewGroup
//import android.widget.FrameLayout
//import androidx.coordinatorlayout.widget.CoordinatorLayout
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.clean.presentation.order_process.NewOrderProcessActivity
//import com.mnasat.nashmi.courier.gone
//import com.mnasat.nashmi.courier.presentation.models.OrderModel
//import com.mnasat.nashmi.courier.presentation.models.OrderStatus
//import com.mnasat.nashmi.courier.presentation.utiles.getScreenHeight
//import com.shgardi.shgardimap.ShgardiMapLatLng
//
//class OdrdOrderProcessActivity : NewOrderProcessActivity() {
//    private lateinit var odrdNavFragment: OdrdNavFragment
//    private var destination = OdrdDestination.NONE
//
//    override fun initUI(savedInstanceState: Bundle?) {
//        super.initUI(savedInstanceState)
//        setHeightOfNavigationFrame()
//    }
//
//    private fun setHeightOfNavigationFrame() {
//        binding.includeFinalActivityLayout.root.post {
//            val layout: FrameLayout = binding.navFragment
//            val params = layout.layoutParams as ViewGroup.MarginLayoutParams
//            params.setMargins(0, 0, 0, getScrollHeight())
//        }
//    }
//
//
//    override fun onOrderModelFetched(it: OrderModel?) {
//        super.onOrderModelFetched(it)
//
//        navigateToNextDestination(it ?: return)
//    }
//
//
//    private fun navigateToNextDestination(it: OrderModel) {
//        if (it.nextDestination() == destination) {
//            return
//        }
//
//        destination = it.nextDestination()
//
//        when (it.orderStatus) {
//            in OrderStatus.DRIVER_ASSIGNED..OrderStatus.PICKING_UP -> {
//                val storeLatLng =
//                    ShgardiMapLatLng(
//                        it.pickupLocation?.latitude ?: return,
//                        it.pickupLocation?.longitude ?: return
//                    )
//                navigateTo(storeLatLng)
//            }
//            in OrderStatus.DELIVERING..OrderStatus.DELIVERED -> {
//                val userLatLng =
//                    ShgardiMapLatLng(
//                        it.dropOffLocation?.latitude ?: return,
//                        it.dropOffLocation?.longitude ?: return
//                    )
//                navigateTo(userLatLng)
//            }
//            else -> {}
//
//        }
//    }
//
//    override fun getToolBarVisibility(): Int {
//        if (orderModel?.nextDestination() == OdrdDestination.NONE)
//            return View.VISIBLE
//
//        return View.GONE
//    }
//
//    override fun navigateTo(latLng: ShgardiMapLatLng) {
//        odrdNavFragment = OdrdNavFragment()
//        odrdNavFragment.arguments = Bundle().apply {
//            putParcelable(NavArguments.key, NavArguments(latLng))
//        }
//
//        supportFragmentManager
//            .beginTransaction()
//            .replace(R.id.navFragment, odrdNavFragment, null)
//            .setReorderingAllowed(true)
//            .commit()
//
//        collapseScroll()
//        hideToolBar()
//
//    }
//
//
//    fun onNavigationArrived() {
//        expandScroll()
//    }
//
//
//}