package com.mnasat.nashmi.courier.presentation.odrd.utils

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.CameraPerspective
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.navigation.*
import com.google.android.libraries.navigation.NavigationApi.NavigatorListener
import com.google.android.libraries.navigation.Navigator.*
import com.google.android.libraries.places.api.model.Place
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.R

class NavFragmentActivity : AppCompatActivity() {
    var mGoogleMap: GoogleMap? = null
    var mNavigator: Navigator? = null
    var mNavFragment: SupportNavigationFragment? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nav_fragment)
        mNavFragment =
            supportFragmentManager.findFragmentById(R.id.navigation_fragment) as SupportNavigationFragment?
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        initializeNavigationApi()
    }


    private fun mockPlace(): Place {
        return Place.builder().setId("ChIJUzZvoPFHWBQRB4gtdk-PJpI")
            .setLatLng(LatLng(29.9595079, 31.2539873)).setName("Al Horia Square").build()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (mNavigator != null && BuildConfig.DEBUG) {
            mNavigator?.simulator?.unsetUserLocation()
        }
    }

    private fun initializeNavigationApi() {
        NavigationApi.getNavigator(this, object : NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                mNavigator = navigator
                navigateToPlace(mockPlace())
                startFollowingLocationIfReady(CameraPerspective.TOP_DOWN_NORTH_UP)
            }

            override fun onError(@NavigationApi.ErrorCode errorCode: Int) {
                when (errorCode) {
                    NavigationApi.ErrorCode.NOT_AUTHORIZED -> showToast("Error loading Navigation API: Your API key is " + "invalid or not authorized to use Navigation.")
                    NavigationApi.ErrorCode.TERMS_NOT_ACCEPTED -> showToast(("Error loading Navigation API: User did not " + "accept the Navigation Terms of Use."))
                    else -> showToast("Error loading Navigation API: $errorCode")
                }
            }
        })

        mNavFragment!!.getMapAsync { googleMap ->
            mGoogleMap = googleMap
            startFollowingLocationIfReady(CameraPerspective.TOP_DOWN_NORTH_UP)
        }
    }

    @SuppressLint("MissingPermission")
    private fun startFollowingLocationIfReady(@CameraPerspective perspective: Int) {
        if (mGoogleMap != null && mNavigator != null) {
            mGoogleMap!!.followMyLocation(perspective)
        }
    }

    private fun registerNavigationListeners() {
        mNavigator?.addArrivalListener {
            showToast("User has arrived at the destination!")

            mNavigator?.stopGuidance()
            startFollowingLocationIfReady(CameraPerspective.TOP_DOWN_NORTH_UP)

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
            .setPlaceIdString(place.id)
            //.setLatLng(place.latLng?.latitude ?: 0.0, place.latLng?.longitude ?: 0.0)
            .build()


        val pendingRoute = mNavigator?.setDestination(waypoint)

        pendingRoute?.setOnResultListener { code ->
            when (code) {
                RouteStatus.OK -> {
                    if (actionBar != null) {
                        actionBar!!.hide()
                    }

                    registerNavigationListeners()

                    mNavigator?.setAudioGuidance(AudioGuidance.VOICE_ALERTS_AND_GUIDANCE)

                    if (BuildConfig.DEBUG) {
                        mNavigator?.simulator?.simulateLocationsAlongExistingRoute(
                            SimulationOptions().speedMultiplier(5f)
                        )
                    }

                    startFollowingLocationIfReady(CameraPerspective.TILTED)

                    mNavigator?.startGuidance()
                }
                RouteStatus.ROUTE_CANCELED -> {
                    startFollowingLocationIfReady(CameraPerspective.TOP_DOWN_NORTH_UP)
                    showToast("Route guidance cancelled.")
                }
                RouteStatus.NO_ROUTE_FOUND, RouteStatus.NETWORK_ERROR ->
                    // TODO: Add logic to handle when a route could not be determined
                    showToast("Error starting guidance: $code")
                else -> showToast("Error starting guidance: $code")
            }
        }
    }

    private fun showToast(errorMessage: String) {
        Toast.makeText(this@NavFragmentActivity, errorMessage, Toast.LENGTH_LONG).show()
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(
                Intent(context, NavFragmentActivity::class.java)
            )
        }
    }
}