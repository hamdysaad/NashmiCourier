package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.WindowManager
import com.google.android.gms.maps.GoogleMap
import com.google.android.libraries.navigation.*
import com.google.android.libraries.places.api.model.Place
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentNavOdrdBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment

class OdrdNavFragment : CourierAppBaseAFragment<FragmentNavOdrdBinding>() {
    var mGoogleMap: GoogleMap? = null
    var mNavigator: Navigator? = null
    var mNavFragment: SupportNavigationFragment? = null
    var mDestinationPlace: Place? = null

    override val layoutRes: Int
        get() = R.layout.fragment_nav_odrd

    override fun initUI(savedInstanceState: Bundle?) {
        getPassedArgs()
        mNavFragment =
            requireActivity().supportFragmentManager.findFragmentById(R.id.navigation_fragment) as SupportNavigationFragment?
        requireActivity().window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        initializeNavigationApi()
    }

    private fun getPassedArgs() {
        arguments?.getParcelable<NavArguments>(NavArguments.key).let {
            mDestinationPlace = Place.builder()
                .setLatLng(it?.latLng)
                .setName("Al Horia Square")
                .build()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (mNavigator != null && BuildConfig.DEBUG) {
            mNavigator?.simulator?.unsetUserLocation()
        }
    }

    private fun initializeNavigationApi() {
        NavigationApi.getNavigator(requireActivity(), object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                mNavigator = navigator
                navigateToPlace(mDestinationPlace ?: return)
                startFollowingLocationIfReady(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)
                customNavigator()
            }

            override fun onError(@NavigationApi.ErrorCode errorCode: Int) {
                when (errorCode) {
                    NavigationApi.ErrorCode.NOT_AUTHORIZED -> showToast("Error loading Navigation API: Your API key is " + "invalid or not authorized to use Navigation.")
                    NavigationApi.ErrorCode.TERMS_NOT_ACCEPTED -> showToast(("Error loading Navigation API: User did not " + "accept the Navigation Terms of Use."))
                    else -> showToast("Error loading Navigation API: $errorCode")
                }
            }
        })

        mNavFragment?.getMapAsync { googleMap ->
            mGoogleMap = googleMap
            startFollowingLocationIfReady(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)
        }
    }

    private fun customNavigator() {
        OdrdManager().with(requireContext()).initVehicleController(mNavigator ?: return)
    }

    @SuppressLint("MissingPermission")
    private fun startFollowingLocationIfReady(@GoogleMap.CameraPerspective perspective: Int) {
        if (mGoogleMap != null && mNavigator != null) {
            mGoogleMap!!.followMyLocation(perspective)
        }
    }

    private fun registerNavigationListeners() {
        mNavigator?.addArrivalListener {
            showToast("User has arrived at the destination!")

            mNavigator?.stopGuidance()
            startFollowingLocationIfReady(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)

            if (BuildConfig.DEBUG) {
                mNavigator?.simulator?.unsetUserLocation()
            }
        }
        mNavigator?.addRouteChangedListener {
            showToast("onRouteChanged: the driver's route changed")
        }
    }

    private fun navigateToPlace(place: Place) {
        val waypoint = Waypoint.builder()
            .setLatLng(place.latLng?.latitude ?: 0.0, place.latLng?.longitude ?: 0.0)
            .build()


        val pendingRoute = mNavigator?.setDestination(waypoint)

        pendingRoute?.setOnResultListener { code ->
            when (code) {
                Navigator.RouteStatus.OK -> {
                    if (activity?.actionBar != null) {
                        activity?.actionBar!!.hide()
                    }

                    registerNavigationListeners()

                    mNavigator?.setAudioGuidance(Navigator.AudioGuidance.VOICE_ALERTS_AND_GUIDANCE)

                    if (BuildConfig.DEBUG) {
                        mNavigator?.simulator?.simulateLocationsAlongExistingRoute(
                            SimulationOptions().speedMultiplier(5f)
                        )
                    }

                    startFollowingLocationIfReady(GoogleMap.CameraPerspective.TILTED)

                    mNavigator?.startGuidance()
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