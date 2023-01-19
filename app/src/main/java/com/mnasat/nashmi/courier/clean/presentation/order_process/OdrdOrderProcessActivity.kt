package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.odrd.custom.NavArguments
import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdNavFragment
import com.mnasat.nashmi.courier.presentation.utiles.getScreenHeight

class OdrdOrderProcessActivity : NewOrderProcessActivity() {
    private lateinit var odrdNavFragment: OdrdNavFragment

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

        if (!::odrdNavFragment.isInitialized)
            navigateTo(storeLocation)
    }

    override fun navigateTo(latLng: LatLng) {
        odrdNavFragment = OdrdNavFragment()
        odrdNavFragment.arguments = Bundle().apply {
            putParcelable(NavArguments.key, NavArguments(latLng))
        }

        supportFragmentManager
            .beginTransaction()
            .replace(R.id.navFragment, odrdNavFragment, null)
            .setReorderingAllowed(true)
            .commit()

        behavior?.state = BottomSheetBehavior.STATE_COLLAPSED
    }
}