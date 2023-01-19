package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.odrd.custom.NavArguments
import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdNavFragment
import com.mnasat.nashmi.courier.presentation.utiles.getScreenHeight
import kotlinx.coroutines.delay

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

        navigateToNextDestination(it ?: return)
    }

    private fun navigateToNextDestination(it: OrderModel) {
        if (::odrdNavFragment.isInitialized) {
            return
        }

        val storeLatLng =
            LatLng(it.pickupLocation?.latitude ?: return, it.pickupLocation?.longitude ?: return)

        lifecycleScope.launchWhenResumed {
            collapseScroll()
            navigateTo(storeLatLng)
        }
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

        collapseScroll()
    }


}