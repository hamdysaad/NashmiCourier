package com.mnasat.nashmi.courier.ui.fragment.orderprocess


import android.Manifest
import android.animation.ValueAnimator
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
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
import com.google.maps.GeoApiContext
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.fragment_order_process.view.*
import android.support.v4.app.ActivityCompat
import android.support.v4.content.ContextCompat
import android.view.KeyEvent
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.navigation.Navigation
import com.akexorcist.googledirection.DirectionCallback
import com.akexorcist.googledirection.GoogleDirection
import com.akexorcist.googledirection.constant.AvoidType
import com.akexorcist.googledirection.model.Direction
import com.akexorcist.googledirection.model.Leg
import com.akexorcist.googledirection.util.DirectionConverter
import com.appizona.yehiahd.fastsave.FastSave
import com.example.easywaylocation.EasyWayLocation
import com.example.easywaylocation.EasyWayLocation.LOCATION_SETTING_REQUEST_CODE
import com.example.easywaylocation.Listener
import com.google.android.gms.maps.model.*
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Order
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.service.CustomLocationTestService
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.dialogs.ChangeDriverStatusCustomDialog
import com.mnasat.nashmi.courier.utilis.*
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.fragment_order_process.*
import org.json.JSONObject


class OrderProcessFragment : Fragment(), OnMapReadyCallback, Listener, ChangeDriverStatusCustomDialog.ChangeStatusListener {

    override fun changeStatus(id: Int) {

        if (id == 1) {

            Log.d(TAG, "step " + step)
            if (step == 3) {
                updateOrderStatusModel.status = 5
//                step_view_order_process.go(3, true)
                Log.d(TAG, "Status " + updateOrderStatusModel.status)
                Log.d(TAG, "orderId " + updateOrderStatusModel.orderId)
                /* tv_on_way_to_client.text = context!!.resources.getStringArray(R.array.arr_order_steps)[2].toString()

                 orderStatusDriverObj.orderStatus = step
                 response.order = orderStatusDriverObj
                 orderStatusResponse.response = response
                 FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, orderStatusResponse)*/

            } else if (step == 4) {
                updateOrderStatusModel.status = 6
                Log.d(TAG, "Status " + updateOrderStatusModel.status)
                Log.d(TAG, "orderId " + updateOrderStatusModel.orderId)

                /*
                  Log.d(TAG, "Status " + updateOrderStatusModel.status)
                  tv_on_way_to_client.text = context!!.resources.getStringArray(R.array.arr_order_steps)[3].toString()*/


                /*
                 step_view_order_process.done(true)
               orderStatusDriverObj.orderStatus = step
                response.order = orderStatusDriverObj
                orderStatusResponse.response = response*/
               /* FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, null)
                btnChangeStatus.isEnabled = false

                val mainActivityIntent = Intent(activity, MainActivity::class.java)
                mainActivityIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                activity!!.finish()
                startActivity(mainActivityIntent)*/
            }
            model.sendMessage("UpdateOrderStatus", updateOrderStatusModel)
        }

    }

    override fun locationCancelled() {

    }

    override fun locationOn() {

        if (hasLocationPermissions(activity!!)) {
            ActivityCompat.requestPermissions(activity!!, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
        } else {
            easyWayLocation.beginUpdates()
            oldLocationLat = easyWayLocation.latitude
            oldLocationLong = easyWayLocation.longitude

        }

    }

    override fun onPositionChanged() {
        newLocationLat = easyWayLocation.latitude
        newLocationLong = easyWayLocation.longitude

        mapMarker?.remove()


        /* val valueAnimator = ValueAnimator.ofFloat(0f, 1f)
         valueAnimator.duration = 3000
         valueAnimator.interpolator = LinearInterpolator()
         valueAnimator.addUpdateListener {

             mapMarker = map.addMarker(MarkerOptions()
                     .position(LatLng(newLocationLat!!, newLocationLong!!))
                     .anchor(0.5f, 0.5f)
                     .rotation(getBearing(
                             LatLng(oldLocationLat!!, oldLocationLong!!),
                             LatLng(newLocationLat!!, newLocationLong!!))
                     )
             )
             map.animateCamera(CameraUpdateFactory
                     .newCameraPosition(CameraPosition.Builder().target(LatLng(newLocationLat!!, newLocationLong!!)
                     ).zoom(15.5f).build()))
         }*/

        mapMarker = map.addMarker(MarkerOptions().position(LatLng(newLocationLat!!, newLocationLong!!)).icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_map_pin_1)))

//        drawPolyline(oldLocationLat!!, oldLocationLong!!, newLocationLat!!, newLocationLong!!)

        oldLocationLat = easyWayLocation.latitude
        oldLocationLong = easyWayLocation.longitude

    }
    private val TAG = OrderProcessFragment::class.java.simpleName
    private lateinit var map: GoogleMap
    private lateinit var model: OrderProcessViewModel
    private lateinit var mainActivityViewModel: MainActivityViewModel
    private var mGeoApiContext: GeoApiContext? = null
    lateinit var easyWayLocation: EasyWayLocation
    private var lati: Double? = null
    private var longi: Double? = null
    var jsonString: String? = null
    var orderId: String? = null
    var step = 1
    private lateinit var orderState: GetDriverOrderStatesResponse

    var oldLocationLat: Double? = null
    var oldLocationLong: Double? = null
    var newLocationLat: Double? = null
    var newLocationLong: Double? = null
    var clientPhoneNumber: String? = null
    var updateOrderStatusModel = UpdateOrderStatusModel()




    var pickupItemLocation: LatLng? = null
    var dropOffItemLocation: LatLng? = null
    var mapMarker: Marker? = null

    private var orderStatusResponse = GetDriverOrderStatesResponse()
    private var orderStatusDriverObj = Order()
    private var response = Response()
    var directionPositionListClone: ArrayList<LatLng>? = null

    var clientName: String? = null

    var userData: Response? = null
    var args: Bundle? = null
    lateinit var rootView: View
    lateinit var ivMask : FrameLayout



    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_order_process, null)
        val mapFragment = childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? SupportMapFragment
        mapFragment!!.getMapAsync(this)
        ivMask = rootView.findViewById(R.id.ivMask)
        (activity as MainActivity).hideToolbarButtons()

        jsonString = arguments?.getString(LOCATION)

        easyWayLocation = EasyWayLocation(activity)
        easyWayLocation.setListener(this)

        model = ViewModelProviders.of(this).get(OrderProcessViewModel::class.java)
        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)

        mainActivityViewModel.getDriverState()
        mainActivityViewModel.mLDDriverStateResponse.observe(this, Observer {
            if (it != null) {
                FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, it)
            }
        })

        rootView.shimmer_frame_driver_info.startShimmerAnimation()
        rootView.postDelayed({
            rootView.frame_driver_info_order_process.visibility = View.VISIBLE
            rootView.frame_driver_info_order_process_place_holder.visibility = View.INVISIBLE
            rootView.shimmer_frame_driver_info.stopShimmerAnimation()

        }, 5000)




        rootView.isFocusableInTouchMode = true
        rootView.requestFocus()
        rootView.setOnKeyListener(View.OnKeyListener { v, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {

                    return@OnKeyListener true
                }
            }
            false
        })


        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnChangeStatus.setOnClickListener {
            var changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()
            changeDriverStatusCustomDialog.showDialog(activity!!, this)

        }


        ib_chat_driver_order_process.setOnClickListener {
            if (CustomLocationTestService.instance == null || CustomLocationTestService.instance?.connection?.isConnected == false) {
                var customServiceIntent = Intent(activity, CustomLocationTestService::class.java)
                val b = Bundle()
                b.putDouble(USER_CURRENT_LAT, FastSave.getInstance().getString(USER_CACHED_LAT, "").toDouble())
                b.putDouble(USER_CURRENT_LONG, FastSave.getInstance().getString(USER_CACHED_LNG, "").toDouble())
                customServiceIntent.putExtras(b)
                ContextCompat.startForegroundService(activity!!.baseContext, customServiceIntent)
                activity?.bindService(customServiceIntent, CustomLocationTestService.mConnection, Context.BIND_AUTO_CREATE)
            }
            args!!.putSerializable(ARG_COURIER, userData)
            Navigation.findNavController(rootView).navigate(R.id.chatFragment, args)
        }
        model.listenOrderStatus()

        if (FastSave.getInstance().getObject(REQUESTED_ORDER_DETAILS, GetDriverOrderStatesResponse::class.java) !=null) {
            orderState = FastSave.getInstance().getObject(REQUESTED_ORDER_DETAILS, GetDriverOrderStatesResponse::class.java)
            moveToNextStep(orderState.response.order.orderStatus)
        }

        model.orderStatusResponse.observe(this, Observer {
            updateOrderStatusModel.status  = Parser.getOrderStatusFromJson(it!!)


            this.step = updateOrderStatusModel.status -2

            if (step == 2) {
                updateOrderStatusModel.status = 4
                orderStatusDriverObj.orderStatus = step
                response.order = orderStatusDriverObj
                orderStatusResponse.response = response
                FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, orderStatusResponse)
                Log.d(TAG, "Status " + updateOrderStatusModel.status)
                step_view_order_process.go(2, true)
                tv_on_way_to_client.text = context!!.resources.getStringArray(R.array.arr_order_steps)[1].toString()
                model.sendMessage("UpdateOrderStatus", updateOrderStatusModel)
            }

//            orderStatusDriverObj.orderStatus = Parser.getOrderStatusFromJson(it!!)
            orderStatusDriverObj.orderStatus = updateOrderStatusModel.status
            response.order = orderStatusDriverObj
            orderStatusResponse.response = response
            FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, orderStatusResponse)
            tv_on_way_to_client.text = context!!.resources.getStringArray(R.array.arr_order_steps)[Parser.getOrderStatusFromJson(it!!)-3].toString()

            if (updateOrderStatusModel.status == 6){
                step_view_order_process.done(true)

                FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, null)
                btnChangeStatus.isEnabled = false

                val mainActivityIntent = Intent(activity, MainActivity::class.java)
                mainActivityIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                activity!!.finish()
                startActivity(mainActivityIntent)
            }else{
                moveToNextStep(step)
            }



        })
        model.step.observe(this, Observer {
           /* this.step = it!!

            if (step == 2) {
                updateOrderStatusModel.status = 4
                orderStatusDriverObj.orderStatus = step
                response.order = orderStatusDriverObj
                orderStatusResponse.response = response
                FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, orderStatusResponse)
                Log.d(TAG, "Status " + updateOrderStatusModel.status)
                step_view_order_process.go(2, true)
                tv_on_way_to_client.text = context!!.resources.getStringArray(R.array.arr_order_steps)[1].toString()
                model.sendMessage("UpdateOrderStatus", updateOrderStatusModel)
            }*/
        })

        step_view_order_process.go(1, true)


        if (jsonString != null) {
            response = Parser.getClientDataFromJson(jsonString!!)

        } else {
            if (arguments?.getSerializable(DRIVER_STATE_OBEJCT) != null) {
                response = arguments?.getSerializable(DRIVER_STATE_OBEJCT) as Response
                step_view_order_process.go(FastSave.getInstance()
                        .getObject(REQUESTED_ORDER_DETAILS, GetDriverOrderStatesResponse::class.java).response.order.orderStatus
                        , true)
            }
        }

        userData = response
        args = Bundle()
        args?.putSerializable(ARG_COURIER, userData)

        setUiData()

        //order number
        var orderNumber = tv_order_number_order_process.text.toString() + " " + orderId
        tv_order_number_order_process.text = orderNumber
        tv_driver_name_process_order.text = clientName


        ib_call_driver_order_process.setOnClickListener {
            if (clientPhoneNumber != null)
                makeCall(this.activity!!, "" + clientPhoneNumber)
        }
    }


    private fun moveToNextStep(status: Int) {
        val statusIndex = status - 2
        step_view_order_process.go(statusIndex, true)
        tv_on_way_to_client.text = context!!.resources.getStringArray(R.array.arr_order_steps)[statusIndex].toString()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        setMapStyle(map,activity!!,TAG)

        //add marker
        val latLng = LatLng(easyWayLocation.latitude, easyWayLocation.longitude)
        val sourceMarker = MarkerOptions().position(latLng)
        sourceMarker.title("driver")
        sourceMarker.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_map_pin_1))
        mapMarker = map.addMarker(sourceMarker)
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))

        map.mapType = GoogleMap.MAP_TYPE_NORMAL

        oldLocationLat = easyWayLocation.latitude
        oldLocationLong = easyWayLocation.longitude

        if (mGeoApiContext == null) {
            mGeoApiContext = GeoApiContext.Builder().apiKey(getString(R.string.google_maps_key)).build()
        }
        Handler().postDelayed({
            if (isAdded){
                ivMask.visibility = View.GONE
            }
        }, 1500)


       /* Handler().postDelayed({
            getDirections(pickupItemLocation!!, dropOffItemLocation!!)
        }, 3000)*/
    }

    fun setUiData() {
        updateOrderStatusModel.orderId = response.order.id
        clientName = response.user.fullName
        clientPhoneNumber = response.user.phoneNumber
        pickupItemLocation = LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)
        dropOffItemLocation = LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)

        if (response.user != null && response.user.profilePictureUrl != null && response.user.profilePictureUrl.isNotEmpty()) {
            Picasso
                    .with(activity)
                    .load(response.user.profilePictureUrl)
                    .resize(100, 100)
                    .centerCrop()
                    .into(iv_search_driver_loading)
        }
    }

    override fun onResume() {
        super.onResume()

        if (!hasLocationPermissions(activity!!)) {
            ActivityCompat.requestPermissions(activity!!, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
        } else
            easyWayLocation.beginUpdates()


       /* if (FastSave.getInstance()
                        .getObject(REQUESTED_ORDER_DETAILS, GetDriverOrderStatesResponse::class.java) != null
                        *//*.response
                        .order
                        .orderStatus != null*//*)
            step_view_order_process.go(FastSave.getInstance()
                    .getObject(REQUESTED_ORDER_DETAILS, GetDriverOrderStatesResponse::class.java).response.order.orderStatus
                    , true)*/
    }

    override fun onPause() {
        // stop location updates (saves battery)
        easyWayLocation.endUpdates()
        super.onPause()
    }


    private fun getDirections(pickupLocation: LatLng, dropOffLocation: LatLng) {
        GoogleDirection.withServerKey(getString(R.string.google_maps_server_key_for_directions))
                .from(pickupLocation)
                .to(dropOffLocation)
                .avoid(AvoidType.FERRIES)
                .avoid(AvoidType.HIGHWAYS)
                .execute(object : DirectionCallback {

                    override fun onDirectionSuccess(direction: Direction, rawBody: String) {
                        if (direction.isOK) {
                            // Do something
                            Log.d(TAG, "Direction success")

                            var leg: Leg = direction.routeList[0].legList[0]
                            var directionPositionList: ArrayList<LatLng> = leg.directionPoint
                            directionPositionListClone = directionPositionList
                            for (i in 0 until directionPositionList.size) {
                                Log.d(TAG, "" + leg.directionPoint)
                            }
                            var polylineOptions: PolylineOptions = DirectionConverter.createPolyline(activity, directionPositionList, 5, activity!!.resources.getColor(R.color.yellow_orange))
                            map!!.addPolyline(polylineOptions)


                        } else {
                            // Do something
                            Log.d(TAG, "" + direction.errorMessage)

                        }
                    }

                    override fun onDirectionFailure(t: Throwable) {
                        // Do something
                        Log.d(TAG, "" + t.localizedMessage)

                    }

                })
    }

    private fun drawPolyline(oldLocationLat: Double, oldLocationLong: Double, newLocationLat: Double, newLocationLong: Double) {
        var x = LatLng(oldLocationLat, oldLocationLong)
        var y = LatLng(newLocationLat, newLocationLong)

        map.addPolyline(PolylineOptions()
                .add(x)
                .add(y)
                .width(9f)
                .color(Color.GRAY)
        )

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




    /**
 * Method to animate marker to destination location
 * @param destination destination location (must contain bearing attribute, to ensure
 *                    marker rotation will work correctly)
 * @param marker marker to be animated
 */
    fun animateMarker(destination: Location, marker: Marker?) {
        if (marker != null) {
            val startPosition = marker.position
            val endPosition = LatLng(destination.latitude, destination.longitude)

            val startRotation = marker.rotation

            val latLngInterpolator = LatLngInterpolator.LinearFixed()
            val valueAnimator = ValueAnimator.ofFloat(0f, 1f)
            valueAnimator.duration = 1000 // duration 1 second
            valueAnimator.interpolator = LinearInterpolator()
            valueAnimator.addUpdateListener { animation ->
                try {
                    val v = animation.animatedFraction
                    val newPosition = latLngInterpolator.interpolate(v, startPosition, endPosition)
                    marker.position = newPosition
                    marker.rotation = computeRotation(v, startRotation, destination.getBearing())
                } catch (ex: Exception) {
                    // I don't care atm..
                }
            }

            valueAnimator.start()
        }
    }

    private fun computeRotation(fraction: Float, start: Float, end: Float): Float {
        val normalizeEnd = end - start // rotate start to 0
        val normalizedEndAbs = (normalizeEnd + 360) % 360
        val direction = (if (normalizedEndAbs > 180) -1 else 1).toFloat() // -1 = anticlockwise, 1 = clockwise
        val rotation: Float
        if (direction > 0) {
            rotation = normalizedEndAbs
        } else {
            rotation = normalizedEndAbs - 360
        }
        val result = fraction * rotation + start
        return (result + 360) % 360
    }

}
