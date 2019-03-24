package com.mnasat.nashmi.courier.ui.fragment.orderprocess


import android.Manifest
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.support.v4.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.maps.GeoApiContext
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.service.Request
import com.mnasat.nashmi.courier.utilis.makeCall
import kotlinx.android.synthetic.main.fragment_order_process.view.*
import com.google.maps.model.DirectionsResult
import com.google.maps.DirectionsApiRequest
import com.google.maps.PendingResult
import android.support.v4.content.ContextCompat
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.gms.maps.model.Polyline
import com.google.maps.internal.PolylineEncoding
import com.google.maps.model.DirectionsRoute
import android.os.Looper
import android.support.v4.app.ActivityCompat
import android.view.KeyEvent
import androidx.navigation.Navigation
import com.example.easywaylocation.EasyWayLocation
import com.example.easywaylocation.EasyWayLocation.LOCATION_SETTING_REQUEST_CODE
import com.example.easywaylocation.Listener
import com.futuremind.recyclerviewfastscroll.Utils
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.hasLocationPermissions


class OrderProcessFragment : Fragment(), OnMapReadyCallback, Listener {
    override fun locationCancelled() {

    }

    override fun locationOn() {

        if (hasLocationPermissions(activity!!)) {
            ActivityCompat.requestPermissions(activity!!, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
        } else {
            easyWayLocation.beginUpdates()
            lati = easyWayLocation.latitude
            longi = easyWayLocation.longitude

        }

    }

    override fun onPositionChanged() {
        lati = easyWayLocation.latitude
        longi = easyWayLocation.longitude

    }

    private var TAG: String = "OrderProcessFragment"
    private lateinit var map: GoogleMap
    private lateinit var model: OrderProcessViewModel
    private var mGeoApiContext: GeoApiContext? = null
    lateinit var easyWayLocation: EasyWayLocation
    private var lati: Double? = null
    private var longi: Double? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_order_process, container, false)
        val mapFragment = childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? SupportMapFragment
        mapFragment!!.getMapAsync(this)

        easyWayLocation = EasyWayLocation(activity)
        easyWayLocation.setListener(this)

        model = ViewModelProviders.of(this).get(OrderProcessViewModel::class.java)


        (activity as MainActivity).disableActionBarBackButton()

        val request = Request()
        request.status = "Success"
        request.message = "hello from socket"
        model.sendMessage("SendMessage", request)
        model.subscribeMessage("ReceiveMessage")


        //observe result
        model.socketResponse.observe(this, Observer {
            val displayMessage = it!!.get("status").toString() + it.get("message").toString()
            // doToast(this!!.context!!, displayMessage)
        })


        //order number
        val orderNumber = rootView.tv_order_number_order_process.text.toString() + " 5436689 "
        rootView.tv_order_number_order_process.text = orderNumber


        rootView.ib_chat_driver_order_process.setOnClickListener {
            Navigation.findNavController(rootView).navigate(R.id.action_orderProcessFragment_to_chatFragment)
        }

        rootView.ib_call_driver_order_process.setOnClickListener {
            makeCall(this!!.activity!!, "01117178454")
        }


        rootView.shimmer_frame_driver_info.startShimmerAnimation()
        rootView.postDelayed({
            rootView.frame_driver_info_order_process.visibility = View.VISIBLE
            rootView.frame_driver_info_order_process_place_holder.visibility = View.INVISIBLE
            rootView.shimmer_frame_driver_info.stopShimmerAnimation()

        }, 5000)




        rootView.setOnKeyListener(View.OnKeyListener { v, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN) {
                if (keyCode == KeyEvent.KEYCODE_BACK ) {

                    return@OnKeyListener true
                }
            }
            false
        })


        return rootView
    }



    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap

        //add marker
        val latLng = LatLng(29.9, 31.2)
        val sourceMarker = MarkerOptions().position(latLng!!)
        sourceMarker.title("driver")
        sourceMarker.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_map_pin_1))
        map.addMarker(sourceMarker)
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))

        map.mapType = GoogleMap.MAP_TYPE_NORMAL

        if (mGeoApiContext == null) {
            mGeoApiContext = GeoApiContext.Builder().apiKey(getString(R.string.google_maps_key)).build()
        }
    }

    override fun onResume() {
        super.onResume()

        if (!hasLocationPermissions(activity!!)) {
            ActivityCompat.requestPermissions(activity!!, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
        } else
            easyWayLocation.beginUpdates()


    }

     override fun onPause() {
        // stop location updates (saves battery)
        easyWayLocation.endUpdates()
        super.onPause()
    }

    //marker will be changed to current location lat and long
    private fun calculateDirections(marker: Marker) {
        Log.d(TAG, "calculateDirections: calculating directions.")

        val destination = com.google.maps.model.LatLng(
                marker.position.latitude,
                marker.position.longitude
        )
        val directions = DirectionsApiRequest(mGeoApiContext)

        directions.alternatives(false) //if true it will get all possible routes false gets the most efficient one
        directions.origin(
                com.google.maps.model.LatLng(
                        31.2548,
                        29.3254
                )
        )
        Log.d(TAG, "calculateDirections: destination: " + destination.toString())
        directions.destination(destination).setCallback(object : PendingResult.Callback<DirectionsResult> {
            override fun onResult(result: DirectionsResult) {
                addPolylinesToMap(result)
                Log.d(TAG, "calculateDirections: routes: " + result.routes[0].toString())
                Log.d(TAG, "calculateDirections: duration: " + result.routes[0].legs[0].duration)
                Log.d(TAG, "calculateDirections: distance: " + result.routes[0].legs[0].distance)
                Log.d(TAG, "calculateDirections: geocodedWayPoints: " + result.geocodedWaypoints[0].toString())
            }

            override fun onFailure(e: Throwable) {
                Log.e(TAG, "calculateDirections: Failed to get directions: " + e.message)

            }
        })
    }


    private fun addPolylinesToMap(result: DirectionsResult) {
        Handler(Looper.getMainLooper()).post {
            //because it gets different context
            Log.d(TAG, "run: result routes: " + result.routes.size)

            for (route in result.routes) {
                Log.d(TAG, "run: leg: " + route.legs[0].toString())
                val decodedPath = PolylineEncoding.decode(route.overviewPolyline.encodedPath)

                val newDecodedPath: ArrayList<LatLng> = ArrayList()

                // This loops through all the LatLng coordinates of ONE polyline.
                for (latLng in decodedPath) {

                    Log.d(TAG, "run: latlng: " + latLng.toString());

                    newDecodedPath.add(LatLng(
                            latLng.lat,
                            latLng.lng
                    ))
                }
                val polyline = map.addPolyline(PolylineOptions().addAll(newDecodedPath))
                polyline.color = ContextCompat.getColor(activity!!, R.color.yellow_orange)
//                polyline.isClickable = true
//                newDecodedPath.remove()

            }
        }
    }


    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            1001 ->
                // If request is cancelled, the result arrays are empty.
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    easyWayLocation.beginUpdates()
                    lati = easyWayLocation.latitude
                    longi = easyWayLocation.longitude

                }

        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent) {
        when (requestCode) {
            LOCATION_SETTING_REQUEST_CODE ->
                easyWayLocation.onActivityResult(resultCode);
        }
    }


}
