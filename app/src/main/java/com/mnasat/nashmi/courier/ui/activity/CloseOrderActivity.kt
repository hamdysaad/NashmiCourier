package com.mnasat.nashmi.courier.ui.activity

import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.Observer
import android.content.Context
import android.content.pm.PackageManager
import android.location.*
import android.os.Bundle
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import android.location.LocationListener
import android.view.View
import com.google.android.gms.maps.CameraUpdateFactory
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_close_order.*
import kotlinx.android.synthetic.main.close_order_toolbar.*

const val USER_CURRENT_LOCATION_TYPE = 1

class CloseOrderActivity : BaseActivity(), OnMapReadyCallback
        , LocationListener, View.OnClickListener {

    override fun onClick(v: View?) {
        when (v) {
            ibCall -> makeCall(this, "01113587336")
            btnCloseOrder -> finish()
            ivBack -> finish()
        }
    }

    override fun onLocationChanged(location: Location?) {
        lastLocation = location
        lastLocationLiveData.postValue(lastLocation)
    }


    override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {

    }

    override fun onProviderEnabled(provider: String) {

    }

    override fun onProviderDisabled(provider: String) {

    }

    private val TAG = CloseOrderActivity::class.java.simpleName
    private var locationManager: LocationManager? = null
    private var locationProvider: String? = null
    private var lastLocation: Location? = null
    private val lastLocationLiveData = MutableLiveData<Location>()
    private var myLocationMarker: Marker? = null
    private var map: GoogleMap? = null
    private var user: Response? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_close_order)

        val mapFragment = this.supportFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment

        lastLocationLiveData.observe(this, Observer {
            detectLocation(false)
        })

        val userDataIntent = intent
        if (userDataIntent !=null)
        {
            user = userDataIntent.getSerializableExtra(ARG_COURIER) as Response
        }

        mapFragment.getMapAsync(this)
        ibCall.setOnClickListener(this)
        btnCloseOrder.setOnClickListener(this)
        ivBack.setOnClickListener(this)
    }

    override fun onMapReady(googleMap: GoogleMap?) {
        map = googleMap
        checkNetworkPermission(this)
        initMap()
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        locationProvider = locationManager?.getBestProvider(Criteria(), false)
        locationManager?.requestLocationUpdates(locationProvider, 1, 10f, this)
        lastLocation = locationManager!!.getLastKnownLocation(locationProvider)
    }

    private fun setUserData(){
        if (user !=null) {
            tvName.text = user!!.user.fullName
            tvRating.text = user!!.user.rate.toString()
            tvPickUp.text = user!!.order.pickupLocationDetails
            tvDestination.text = user!!.order.dropOffLocationDetails


        }
    }

    private fun initMap() {
        map?.uiSettings?.isCompassEnabled = false
        map?.uiSettings?.isZoomControlsEnabled = false
        setMapStyle(map!!, this, TAG)
        detectLocation(false)
    }

    private fun detectLocation(animateCamera: Boolean) {
        if (lastLocation != null) {
            val currentLatLng = LatLng(lastLocation!!.latitude, lastLocation!!.longitude)
            if (animateCamera)
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
            else
                map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
            placeMarkerOnMap(currentLatLng, USER_CURRENT_LOCATION_TYPE, map!!, this)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        when (requestCode) {
            REQUEST_NETWORK_PERMISSIONS -> if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                onMapReady(map)
            }
            REQUEST_CALL_PERMISSIONS -> if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makeCall(this, "01113587336")
            }
        }
    }
}
