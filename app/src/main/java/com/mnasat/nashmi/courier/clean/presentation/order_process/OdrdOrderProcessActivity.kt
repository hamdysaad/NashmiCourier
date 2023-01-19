package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.presentation.order_process.NewOrderProcessActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.odrd.custom.NavArguments
import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdNavFragment
import com.mnasat.nashmi.courier.presentation.utiles.getScreenHeight

class OdrdOrderProcessActivity : NewOrderProcessActivity() {


    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        setHeightOfNavigationFrame()
    }

    private fun setHeightOfNavigationFrame() {
        val layout: FrameLayout = binding.navFragment
        val params: ViewGroup.LayoutParams = layout.layoutParams
        params.height = getScreenHeight() - getScrollHeight()
        layout.layoutParams = params
    }

    override fun onOrderModelFetched(it: OrderModel?) {
        super.onOrderModelFetched(it)
        val storeLocation =
            LatLng(it?.pickupLocation?.latitude ?: return, it.pickupLocation?.longitude ?: return)
        startNavigation(storeLocation)
    }

    override fun startNavigation(latLng: LatLng) {
        val fragment = OdrdNavFragment()
        fragment.arguments = Bundle().apply {
            putParcelable(NavArguments.key, NavArguments(latLng))
        }

        supportFragmentManager
            .beginTransaction()
            .replace(R.id.navFragment, fragment, null)
            .setReorderingAllowed(true)
            .commit()

        behavior?.state = BottomSheetBehavior.STATE_COLLAPSED
    }
}