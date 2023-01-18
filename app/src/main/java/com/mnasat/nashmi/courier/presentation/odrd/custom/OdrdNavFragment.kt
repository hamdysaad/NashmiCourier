package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.WindowManager
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.navigation.*
import com.google.android.libraries.places.api.model.Place
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentNavOdrdBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.MapUtils
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle_Factory
import com.mnasat.nashmi.courier.presentation.utiles.loadNavigationView
import dagger.hilt.EntryPoint
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OdrdNavFragment : CourierAppBaseAFragment<FragmentNavOdrdBinding>() {
    var mGoogleMap: GoogleMap? = null

    @Inject
    lateinit var odrdManager: OdrdManager

    @Inject
    lateinit var updateDriverLocationSingle: UpdateDriverLocationSingle

    var mNavFragment: SupportNavigationFragment? = null
    var mDestinationPlace: Place? = null


    override val layoutRes: Int
        get() = R.layout.fragment_nav_odrd

    override fun initUI(savedInstanceState: Bundle?) {
        getPassedArgs()
        bindUI()
        mNavFragment =
            requireActivity().supportFragmentManager.findFragmentById(R.id.navigation_fragment) as SupportNavigationFragment?
        requireActivity().window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        initializeNavigationApi()
    }

    private fun bindUI() {
        binding.fragment = this
    }

    private fun mNavigator() = odrdManager.mNavigator

    private fun getPassedArgs() {
        arguments?.getParcelable<NavArguments>(NavArguments.key).let {
            mDestinationPlace = Place.builder()
                .setLatLng(it?.latLng)
                .setName("Al Horia Square")
                .build()
        }
    }

    fun useGoogleMaps() {
        val destination = mDestinationPlace?.latLng ?: return
        val source = updateDriverLocationSingle.lastLocationLD.value?.data ?: return
        ClickUtills.canClick {
            mDestinationPlace?.latLng?.let {

                loadNavigationView(
                    source.latitude.toString(),
                    source.longitude.toString(),
                    destination.latitude.toString(),
                    destination.longitude.toString(),
                    requireActivity()
                )

            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (mNavigator() != null && BuildConfig.DEBUG) {
            mNavigator()?.simulator?.unsetUserLocation()
        }
    }

    private fun initializeNavigationApi() {

        navigateToPlace(mDestinationPlace ?: return)
        startFollowingLocationIfReady(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)
        customNavigator()

        mNavFragment?.getMapAsync { googleMap ->
            mGoogleMap = googleMap
            startFollowingLocationIfReady(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)
        }
    }

    private fun customNavigator() {
    }

    @SuppressLint("MissingPermission")
    private fun startFollowingLocationIfReady(@GoogleMap.CameraPerspective perspective: Int) {
        if (mGoogleMap != null && mNavigator() != null) {
            mGoogleMap!!.followMyLocation(perspective)
        }
    }

    private fun registerNavigationListeners() {
        mNavigator()?.addArrivalListener {
            showToast("User has arrived at the destination!")

            mNavigator()?.stopGuidance()
            startFollowingLocationIfReady(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)

            if (BuildConfig.DEBUG) {
                mNavigator()?.simulator?.unsetUserLocation()
            }
        }
        mNavigator()?.addRouteChangedListener {
            showToast("onRouteChanged: the driver's route changed")
        }
    }

    private fun navigateToPlace(place: Place) {
        val waypoint = Waypoint.builder()
            .setLatLng(place.latLng?.latitude ?: 0.0, place.latLng?.longitude ?: 0.0)
            .build()


        val pendingRoute = mNavigator()?.setDestination(waypoint)

        pendingRoute?.setOnResultListener { code ->
            when (code) {
                Navigator.RouteStatus.OK -> {
                    if (activity?.actionBar != null) {
                        activity?.actionBar!!.hide()
                    }

                    registerNavigationListeners()

                    mNavigator()?.setAudioGuidance(Navigator.AudioGuidance.VOICE_ALERTS_AND_GUIDANCE)

                    if (BuildConfig.DEBUG) {
                        mNavigator()?.simulator?.simulateLocationsAlongExistingRoute(
                            SimulationOptions().speedMultiplier(5f)
                        )
                    }

                    startFollowingLocationIfReady(GoogleMap.CameraPerspective.TILTED)

                    mNavigator()?.startGuidance()
                }
                Navigator.RouteStatus.ROUTE_CANCELED -> {
                    startFollowingLocationIfReady(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)
                    showToast("Route guidance cancelled.")
                }
                Navigator.RouteStatus.NO_ROUTE_FOUND, Navigator.RouteStatus.NETWORK_ERROR ->
                    // TODO: Add logic to handle when a route could not be determined
                    showToast("Error starting guidance: $code")
                else -> showToast("Error starting guidance: $code")
            }
        }
    }

    private fun showToast(errorMessage: String) {
        //Toast.makeText(activity ?: return, errorMessage, Toast.LENGTH_LONG).show()
    }


}