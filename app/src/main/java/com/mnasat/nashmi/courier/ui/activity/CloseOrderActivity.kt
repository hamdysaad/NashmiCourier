package com.mnasat.nashmi.courier.ui.activity

import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.setMapStyle

class CloseOrderActivity : AppCompatActivity(), OnMapReadyCallback {
    private val TAG = CloseOrderActivity::class.java.simpleName


    private var map: GoogleMap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_close_order)

        val mapFragment = this.supportFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }


    override fun onMapReady(googleMap: GoogleMap?) {
        map = googleMap
        map?.uiSettings?.isCompassEnabled = false
        setMapStyle(map!!, this, TAG)
    }
}
