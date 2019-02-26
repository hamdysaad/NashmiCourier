package com.mnasat.nashmi.courier.ui.fragment.orderprocess


import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.service.Request
import com.mnasat.nashmi.courier.utilis.makeCall
import kotlinx.android.synthetic.main.fragment_order_process.view.*


class OrderProcessFragment : Fragment(), OnMapReadyCallback {
    private lateinit var map: GoogleMap
    private lateinit var model: OrderProcessViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_order_process, container, false)
        val mapFragment = childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? SupportMapFragment
        mapFragment!!.getMapAsync(this)

        model = ViewModelProviders.of(this).get(OrderProcessViewModel::class.java)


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
//            Navigation.findNavController(rootView).navigate(R.id.action_orderProcessFragment_to_chatFragment)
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
    }

    override fun onResume() {
        super.onResume()
    }
}
