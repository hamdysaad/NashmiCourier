package com.mnasat.nashmi.courier.ui.fragment.orderprocess


import android.Manifest
import android.animation.TimeInterpolator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import androidx.fragment.app.Fragment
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.navigation.Navigation
import com.akexorcist.googledirection.DirectionCallback
import com.akexorcist.googledirection.GoogleDirection
import com.akexorcist.googledirection.model.Direction
import com.akexorcist.googledirection.model.Leg
import com.akexorcist.googledirection.util.DirectionConverter
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.easywaylocation.EasyWayLocation
import com.example.easywaylocation.EasyWayLocation.LOCATION_SETTING_REQUEST_CODE
import com.example.easywaylocation.Listener
import com.google.android.gms.maps.model.*
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Order
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.rate.RateInfo
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.ui.SharedViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.mapbox.MapBoxActivity
import com.mnasat.nashmi.courier.ui.activity.order_details.CloseOrderActivity
import com.mnasat.nashmi.courier.ui.dialogs.ChangeDriverStatusCustomDialog
import com.mnasat.nashmi.courier.ui.dialogs.cancel_order.CancelOrderDialog
import com.mnasat.nashmi.courier.ui.dialogs.order_details.OrderDetailsDialog
import com.mnasat.nashmi.courier.ui.dialogs.rate.RateDialog
import com.mnasat.nashmi.courier.ui.fragment.pickuplocation.PickupLocationViewModel
import com.mnasat.nashmi.courier.ui.fragment.put_price.PutPriceFragment
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_order_process.*
import kotlinx.coroutines.*
import java.lang.NullPointerException
import kotlin.coroutines.CoroutineContext


class OrderProcessFragment : androidx.fragment.app.Fragment(), OnMapReadyCallback,
        Listener, ChangeDriverStatusCustomDialog.ChangeStatusListener/*, PutPriceFragment.OnIssueInvoiceFragmentInteraction*/
        , CoroutineScope {

    interface OnOrderProcessFragmentInteract {
        fun onOrderProcessFragmentInteract()
        fun onOrderProcessFragmentInteract(userData: Response)
        fun onOrderProcessFragmentInteractRate(orderId: String)
    }


    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job!!

    override fun changeStatus(id: Int) {
        if (id == 1) {
            Log.d(TAG, "step " + step)

            val isIssuedInvoiced = FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0)
            if (step == 4 && isIssuedInvoiced != TRUE && orderPrice == "0.0") {
                step--
                (activity as MainActivity).addFragmentWithMargin(PutPriceFragment.newInstance())
                return
            }
            updateOrderStatusModel.status = step + 2
            updateOrderStatusModel.orderId = response?.order?.id
            Log.d(TAG, "Status " + updateOrderStatusModel.status)
            Log.d(TAG, "orderId " + updateOrderStatusModel.orderId)
            model.sendMessage("UpdateOrderStatus", updateOrderStatusModel)
            moveToNextStep(step)
            if (cancelOrderContainer != null)
                cancelOrderContainer.visibility = View.GONE
            userData?.isDisableCancelOrder = true
            orderStatus.postValue(step)

            if (step == 2) {
                Handler().postDelayed({
                    try {
                        map.clear()
//                        detectLocation()

                        getDirections(pickupItemLocation!!, dropOffItemLocation!!, activity!!, map)
//                        placeMarkerOnMap(pickupItemLocation!!, 1, map, activity!!, R.drawable.ic_map_pin_1)
                        placeMarkerVectorOnMap(dropOffItemLocation!!, 1, map, activity!!, R.drawable.ic_client)
//                        placeMarkerOnMap(pickupItemLocation!!, 1, map, activity!!, R.drawable.ic_map_pin_1)
                    } catch (e: RuntimeException) {

                    } catch (e: KotlinNullPointerException) {

                    }

                }, 1000)
            }

            if (!isDirectionDrawn && step > 2) {
                Handler().postDelayed({
                    map.clear()
//                    detectLocation()

                    getDirections(pickupItemLocation!!, dropOffItemLocation!!, activity!!, map)
//                    placeMarkerOnMap(pickupItemLocation!!, 1, map, activity!!, R.drawable.ic_map_pin_1)
                    placeMarkerVectorOnMap(dropOffItemLocation!!, 1, map, activity!!, R.drawable.ic_client)
//                    placeMarkerOnMap(pickupItemLocation!!, 1, map, activity!!, R.drawable.ic_map_pin_1)
                }, 1000)
            }
        }

    }

    override fun onUpdateOrderCanceled() {
        step--
    }

    private fun finishOrder() {
        mainActivityViewModel.mLDDriverStateResponse.removeObservers(this)
        (activity as MainActivity).setFloatingButtonVisibility(false)
        MainActivity.isOrderFinished = true
        btnChangeStatus.isEnabled = false
        FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, null)
        FastSave.getInstance().deleteValue(REQUESTED_ORDER_DETAILS)
        FastSave.getInstance().deleteValue(ORDER_ID)
        FastSave.getInstance().deleteValue(CLIENT_DATA)
        FastSave.getInstance().deleteValue(DELIVERY_FEE)
        FastSave.getInstance().deleteValue(IS_ISSUE_INVOICED)
        FastSave.getInstance().deleteValue(ORDER_NUMBER)
    }

    override fun locationCancelled() {

    }

    override fun locationOn() {
        if (isAdded) {
            if (hasLocationPermissions(activity!!)) {
                ActivityCompat.requestPermissions(activity!!, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
            } else {
                try {
                    easyWayLocation.beginUpdates()
                    oldLocationLat = easyWayLocation.latitude
                    oldLocationLong = easyWayLocation.longitude
                } catch (e: SecurityException) {

                }
            }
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

    private var job: Job? = null
    private lateinit var map: GoogleMap
    private lateinit var model: OrderProcessViewModel
    private lateinit var sharedViewModel: SharedViewModel
    private lateinit var mainActivityViewModel: MainActivityViewModel
    private var mGeoApiContext: GeoApiContext? = null
    lateinit var easyWayLocation: EasyWayLocation
    private var lati: Double? = null
    private var longi: Double? = null
    var clientData: String? = null
    var orderId: String? = null
    var step = 1
    var status = 0
    private var counter = 0
    private lateinit var orderState: GetDriverOrderStatesResponse
    private var orderStatus = MutableLiveData<Int>()
    lateinit var pickupLocationViewModel: PickupLocationViewModel
    private var mListener: OnOrderProcessFragmentInteract? = null
    var isDirectionDrawn = false
    var oldLocationLat: Double? = null
    var oldLocationLong: Double? = null
    var newLocationLat: Double? = null
    var newLocationLong: Double? = null
    var clientPhoneNumber: String? = null
    var updateOrderStatusModel = UpdateOrderStatusModel()
    var tvOrderPrice: TextView? = null

    var pickupItemLocation: LatLng? = null
    var dropOffItemLocation: LatLng? = null
    var mapMarker: Marker? = null
    private var observeOrderDetails = MutableLiveData<Response>()
    //    val issueInvoicePriceLiveData = MutableLiveData<String>()
    private var orderStatusResponse = GetDriverOrderStatesResponse()
    private var orderStatusDriverObj = Order()
    private var response = Response()
    var directionPositionListClone: ArrayList<LatLng>? = null

    var clientName: String? = null
    var orderPrice: String = "0.0"
    var deliveryFee: String = "0.0"

    var userData: Response? = null
    var args: Bundle? = null
    lateinit var rootView: View
    lateinit var ivMask: FrameLayout
    val imageBaseUrl = ApiUrls.BASE_URL + "identity/"
    var chatNotifcation: Response? = null
    var locationName = ""
    var orderItems: ArrayList<Item> = ArrayList()
    var messageCounter = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_order_process, null)
        val mapFragment = childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? SupportMapFragment
        mapFragment!!.getMapAsync(this)
        job = Job()
        ivMask = rootView.findViewById(R.id.ivMask)

        tvOrderPrice = rootView.findViewById(R.id.tv_order_cost_driver_process)

        if (arguments?.getSerializable(LOCATION) != null) {
            response = arguments?.getSerializable(LOCATION) as Response
            observeOrderDetails.postValue(response)
        }

        easyWayLocation = EasyWayLocation(activity)
        easyWayLocation.setListener(this)






        return rootView
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        model = ViewModelProviders.of(this).get(OrderProcessViewModel::class.java)
        sharedViewModel = ViewModelProviders.of(activity!!).get(SharedViewModel::class.java)
        pickupLocationViewModel = ViewModelProviders.of(this).get(PickupLocationViewModel::class.java)
        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)

        if (NetworkingUtils.isNetworkConnected){
            model.listenReceiveMessage()
        }else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()




        if (NetworkingUtils.isNetworkConnected)
            mainActivityViewModel.getDriverStates()
        else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()

        mainActivityViewModel.mLDDriverStateResponse.observe(viewLifecycleOwner, Observer {
            if (it == null) {
                return@Observer
            }

            if (it.response == null) {
                FastSave.getInstance().deleteValue(ORDER_ID)
                mListener?.onOrderProcessFragmentInteract()
                return@Observer;
            }
            if (it.response != null) {
                orderItems.clear()
                if (it.response.order != null && it.response.order.items != null)
                    orderItems.addAll(it.response.order.items)

                response = it.response
                userData = it.response
                FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, it)

                if (response.order != null) {
                    pickupItemLocation = LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)
                    dropOffItemLocation = LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)
                }
                status = it.response.order.orderStatus
                orderId = it.response.order.id

                if (orderId == null) {
                    orderId = FastSave.getInstance().getString(ORDER_ID, "")
                }

                orderPrice = "0.0"
                deliveryFee = "0.0"
                orderPrice = it.response.order.price.toString()
                deliveryFee = it.response.order.deliveryFee.toString()


                tv_order_cost_driver_process.text = (orderPrice.toDouble() + deliveryFee.toDouble()).toString()
                        .plus(" ")
                        .plus(getString(R.string.sar))

                if (status <= 2) {
                    finishOrder()
                    mListener?.onOrderProcessFragmentInteract()
                    return@Observer
                }
                updateOrderStatusModel.orderId = it.response.order.id
                FastSave.getInstance().saveString(ORDER_ID, it.response.order.id)
                step = status - 2
                updateOrderStatusModel.status = status
                Log.d(TAG, "Status " + updateOrderStatusModel.status)
                Log.d(TAG, "orderId " + updateOrderStatusModel.orderId)
                if (step < 4)
                    step_view_order_process.go(step, true)
                else
                    step_view_order_process.done(true)

                orderStatus.postValue(step)

                observeOrderDetails.postValue(response)
            }
        })
        model.socketErrorType.observe(this, Observer {
            if (it != null && it == DISALLOWED_OPERATION) {
                Toast.makeText(activity, getString(R.string.operation_not_allowed), Toast.LENGTH_SHORT).show()
                finishOrder()
                mListener?.onOrderProcessFragmentInteract()
            }
        })

        orderStatus.observe(this, Observer {
            if (it != null) {
                if (it >= 2) {
                    cancelOrderContainer.visibility = View.GONE
                }
                if (it == 4) {
                    if (NetworkingUtils.isNetworkConnected) {
                        if (orderId.isNullOrEmpty())
                            mListener?.onOrderProcessFragmentInteractRate(FastSave.getInstance().getString(ORDER_ID, ""))
                        else
                            mListener?.onOrderProcessFragmentInteractRate(orderId!!)

                        finishOrder()
                        mListener?.onOrderProcessFragmentInteract()
                        /*  val rateDialog = RateDialog()
                          counter++
                          if (counter < 2)
                              rateDialog.showDialog(activity!!, object : RateDialog.RateDialogListener {
                                  override fun onSendRate(rateInfo: RateInfo) {
                                      callRateUser(rateInfo)
                                  }
                              })*/
                    } else
                        Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
                try {
                    tv_on_way_to_client.text = context!!.resources.getStringArray(R.array.arr_order_steps)[it - 1].toString()
                    btnChangeStatus.text = context!!.resources.getStringArray(R.array.btn_arr_order_steps)[it - 1].toString()
                } catch (e: ArrayIndexOutOfBoundsException) {

                }

            }
        })


        if (activity != null) {
            sharedViewModel.issueInvoicePriceLiveData.observe(activity!!, Observer {
                if (isAdded && it != null) {
                    tvOrderPrice!!.text = (it.toDouble() + deliveryFee.toDouble()).toString().plus(" ").plus(getString(R.string.sar))
                }
            })
        }

        model.listenOrderStatus()
        model.listenToOrderCanceled()


        //socket
        model.orderStatusResponse.observe(this, Observer {
            updateOrderStatusModel.status = Parser.getOrderStatusFromJson(it!!)


            this.step = updateOrderStatusModel.status - 2
            orderStatusDriverObj.orderStatus = updateOrderStatusModel.status
            response.order = orderStatusDriverObj
            orderStatusResponse.response = response

            FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, orderStatusResponse)
            tv_on_way_to_client.text = context!!.resources.getStringArray(R.array.arr_order_steps)[Parser.getOrderStatusFromJson(it) - 3].toString()

            if (updateOrderStatusModel.status == 6) {
                step_view_order_process.done(true)

                FastSave.getInstance().saveObject(REQUESTED_ORDER_DETAILS, null)
                btnChangeStatus.isEnabled = false

                val mainActivityIntent = Intent(activity, MainActivity::class.java)
                mainActivityIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                activity!!.finish()
                startActivity(mainActivityIntent)
            } else {
                moveToNextStep(step)
            }
        })
        model.step.observe(this, Observer {

        })


        model.receiveMessageResponse.observe(viewLifecycleOwner, Observer {
            if (it != null && it) {
                tv_number_of_messages_chat_order_process.visibility = View.VISIBLE
                val numberOfMessages = tv_number_of_messages_chat_order_process.text.toString().toInt() + 1
                tv_number_of_messages_chat_order_process.text = numberOfMessages.toString()
            }
        })

        /*  model.rateStatusCode.observe(this, Observer {
              if (it == null)
                  return@Observer
              Toast.makeText(activity!!, getString(R.string.thank_you_for_rating), Toast.LENGTH_SHORT).show()

              when (it) {
                  SUCCESS -> {
                      finishOrder()
                      mListener?.onOrderProcessFragmentInteract()
                  }
                  else -> {
                      finishOrder()
                      mListener?.onOrderProcessFragmentInteract()
                  }
              }
          })*/

        model.isOrderCanceled.observe(this, Observer {
            if (it != null) {
                finishOrder()
                mListener?.onOrderProcessFragmentInteract()
            }
        })

        observeOrderDetails.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                setUiData()
            }
        })


    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            Log.d(TAG, "Back is pressed")
        })

        if (getAppLanguage() == ENGLISH_US) {
            btn_cancel_order_order_process.setImageResource(R.drawable.ic_cancel_en)
        } else {
            btn_cancel_order_order_process.setImageResource(R.drawable.ic_cancel_ar)
        }


        btnChangeStatus.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                step++
                val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()
                changeDriverStatusCustomDialog.showDialog(activity!!, this)
                model.subscribeSocketError()
            } else {
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
        }


        btn_detect_location.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected)
                detectLocation()
            else
                Toast.makeText(activity, activity!!.getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }
        tvMapbox.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                when {
                    step < 2 ->

                        startActivity(Intent(activity, MapBoxActivity::class.java)
                                .putExtra(CURRENT_LAT, oldLocationLat)
                                .putExtra(CURRENT_LNG, oldLocationLong)
                                .putExtra(PICKUP_LAT, response?.order.pickupLocation.latitude)
                                .putExtra(PICKUP_LNG, response?.order.pickupLocation.longitude)
                        )
                    else ->
                        startActivity(Intent(activity, MapBoxActivity::class.java)
                                .putExtra(PICKUP_LAT, response?.order.pickupLocation.latitude)
                                .putExtra(PICKUP_LNG, response?.order.pickupLocation.longitude)
                                .putExtra(DROPOFF_LAT, response?.order.dropOffLocation.latitude)
                                .putExtra(DROPOFF_LNG, response?.order.dropOffLocation.longitude)
                        )
                }
            } else {
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }

        }

        tvGoogleMap.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                when {
                    step < 2 -> {

                        loadNavigationView("" + oldLocationLat,
                                "" + oldLocationLong,
                                "" + response?.order.pickupLocation.latitude,
                                "" + response?.order.pickupLocation.longitude
                        )
                    }
                    else -> {
                        loadNavigationView("" + response?.order.pickupLocation.latitude,
                                "" + response?.order.pickupLocation.longitude,
                                "" + response?.order.dropOffLocation.latitude,
                                "" + response?.order.dropOffLocation.longitude
                        )
                    }
                }
            } else {
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
        }


        cancelOrderContainer.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                val cancelOrderDialog = CancelOrderDialog()
                cancelOrderDialog.showDialog(activity!!, object : CancelOrderDialog.CancelOrderListener {
                    override fun cancelOrder(reasonId: Int) {

                        val cancelOrder = CancelOrderModel()
                        if (orderId != null)
                            cancelOrder.orderId = orderId
                        else
                            cancelOrder.orderId = FastSave.getInstance().getString(ORDER_ID, "")
                        cancelOrder.cancellationReasonId = "" + reasonId

                        model.sendCancelReason(cancelOrder)
                        finishOrder()
                        mListener?.onOrderProcessFragmentInteract()
                    }

                })
            } else {
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
        }

        ib_chat_driver_order_process.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                if (SocketService.instance == null /*|| ( SocketService.instance?.connection != null && SocketService.instance?.connection?.isConnected == false)*/) {
                    val customServiceIntent = Intent(activity, SocketService::class.java)
                    val b = Bundle()
                    b.putDouble(USER_CURRENT_LAT, FastSave.getInstance().getString(USER_CACHED_LAT, "").toDouble())
                    b.putDouble(USER_CURRENT_LONG, FastSave.getInstance().getString(USER_CACHED_LNG, "").toDouble())
                    customServiceIntent.putExtras(b)
                    ContextCompat.startForegroundService(activity!!.baseContext, customServiceIntent)
                    activity?.bindService(customServiceIntent, SocketService.mConnection, Context.BIND_AUTO_CREATE)
                }
                userData?.stepNumber = step
                args?.putSerializable(ARG_COURIER, userData)
                Navigation.findNavController(rootView).navigate(R.id.chatFragment, args)
            } else {
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
        }


        ibIssueInvoice.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                when {
                    FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) != TRUE && (step == 2 || step == 3)
                    ->
                        (activity as MainActivity).addFragment(PutPriceFragment.newInstance())

                    FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) == TRUE ->
//                        Toast.makeText(activity, getString(R.string.invoice_is_issued), Toast.LENGTH_SHORT).show()
                        startActivity(Intent(activity, CloseOrderActivity::class.java)
                                .putExtra(ORDER_ID, orderId))

                    else -> Toast.makeText(activity, getString(R.string.cant_issue_invoice), Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
        }


        btnOrderDetails.setOnClickListener {
            if (isAdded)
                if (NetworkingUtils.isNetworkConnected) {


                    val orderDetailsDialog = OrderDetailsDialog()
                    orderDetailsDialog.showDialog(activity!!, orderItems, object : OrderDetailsDialog.OrderDetailsListener {
                        override fun onOrderDetailsInteraction(reasonId: Int) {

                        }
                    })
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
        }

        step_view_order_process.go(step, true)
        btnChangeStatus.text = context!!.resources.getStringArray(R.array.btn_arr_order_steps)[0].toString()


        launch(Dispatchers.IO) {
            FastSave.getInstance().saveObject(CLIENT_DATA, response)
            userData = response
            args = Bundle()
            args?.putSerializable(ARG_COURIER, userData)
        }


        ib_call_driver_order_process.setOnClickListener {
            if (clientPhoneNumber != null)
                makeCall(this.activity!!, "" + clientPhoneNumber)
        }



    }


    override fun onStop() {
        super.onStop()
        isDirectionDrawn = false
        resetChatBadgeMessages()
    }

    fun resetChatBadgeMessages(){
        model.receiveMessageResponse.postValue(false)
        tv_number_of_messages_chat_order_process.visibility = View.GONE
    }

    fun loadNavigationView(sourceLat: String, sourceLng: String, destinationLat: String, destinationLng: String) {
        val uri = """http://maps.google.com/maps?saddr=$sourceLat,$sourceLng&daddr=$destinationLat,$destinationLng"""
        val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        mapIntent.setPackage("com.google.android.apps.maps")
        if (mapIntent.resolveActivity(activity!!.packageManager) != null) {
            mapIntent.setClassName("com.google.android.apps.maps", "com.google.android.maps.MapsActivity")
            startActivity(mapIntent)
        }
    }

    fun setUi() {
        tvLocationName.text = locationName
        val orderNumber = tv_order_number_order_process.text.toString() + " " + orderId
        tv_order_number_order_process.text = orderNumber
        if (clientName != null)
            tv_driver_name_process_order.text = clientName

    }

    override fun onAttach(activity: Context) {
        super.onAttach(activity)
        try {
            mListener = activity as OnOrderProcessFragmentInteract?
        } catch (e: ClassCastException) {
            throw ClassCastException(activity!!.toString() + " must implement OnHeadlineSelectedListener")
        }
    }

    private fun callRateUser(rateInfo: RateInfo) {
        val rateUserModel = RateUserModel()
        rateUserModel.let {
            it.value = rateInfo.rate
            it.comment = rateInfo.notes
            if (orderId.isNullOrEmpty())
                it.orderId = FastSave.getInstance().getString(ORDER_ID, "")
            else
                it.orderId = orderId
        }.apply {
            model.rateUser(rateUserModel)
        }

    }


    private fun moveToNextStep(status: Int) {
//        val statusIndex = status - 1
        try {
            step_view_order_process.go(status, true)
            if (status < 5) {
                tv_on_way_to_client.text = context!!.resources.getStringArray(R.array.arr_order_steps)[status - 1].toString()
                btnChangeStatus.text = context!!.resources.getStringArray(R.array.btn_arr_order_steps)[status - 1].toString()
            }
        } catch (e: NullPointerException) {
            e.printStackTrace()
        }

    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        setMapStyle(map, activity!!, TAG)

        //add marker
        val latLng = LatLng(easyWayLocation.latitude, easyWayLocation.longitude)
        val sourceMarker = MarkerOptions().position(latLng)
        sourceMarker.title("driver")
        sourceMarker.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_map_pin_1))
        mapMarker = map.addMarker(sourceMarker)
//        placeMarkerVectorOnMap(latLng,1,map,activity!!,R.drawable.ic_my_location)
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))

        Log.d(TAG, "Order Process update driver location")
        updateDriverLocation()

        // map.mapType = GoogleMap.MAP_TYPE_NORMAL

        oldLocationLat = easyWayLocation.latitude
        oldLocationLong = easyWayLocation.longitude

        launch(Dispatchers.IO) {
            if (mGeoApiContext == null) {
                mGeoApiContext = GeoApiContext.Builder().apiKey(getString(R.string.google_maps_key)).build()
            }
        }

        ivMask.visibility = View.GONE


        try {
            if (step > 2) {
                Handler().postDelayed({
                    if (NetworkingUtils.isNetworkConnected) {
                        if (isAdded)
                            try {
//                                placeMarkerOnMap(pickupItemLocation!!, 1, map, activity!!, R.drawable.ic_map_pin_1)
                                getDirections(pickupItemLocation!!, dropOffItemLocation!!, activity!!, map)

                                placeMarkerVectorOnMap(dropOffItemLocation!!, 1, map, activity!!, R.drawable.ic_client)
                            } catch (e: KotlinNullPointerException) {
                                e.printStackTrace()
                            }
                    }
                }, 1000)
            } else {
                val currentLocation = LatLng(oldLocationLat!!, oldLocationLong!!)
                Handler().postDelayed({
                    if (NetworkingUtils.isNetworkConnected && pickupItemLocation != null)
                        if (isAdded) {
//                            placeMarkerOnMap(currentLocation!!, 1, map, activity!!, R.drawable.ic_map_pin_1)
                            getDirections(currentLocation, pickupItemLocation!!, activity!!, map)

                            placeMarkerVectorOnMap(pickupItemLocation!!, 1, map, activity!!, R.drawable.ic_store)
                        }
                }, 1000)
            }
        } catch (e: NullPointerException) {
            e.printStackTrace()
        }

    }

    private fun updateDriverLocation() {
        val driverStatusModel = ChangeDriverStatusModel()
        driverStatusModel.let {
            it.isOnline = true
            it.latitude = easyWayLocation.latitude
            it.longitude = easyWayLocation.longitude
        }.apply {
            if (NetworkingUtils.isNetworkConnected)
                pickupLocationViewModel.changeDriverStatus(driverStatusModel)
            else
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }
    }


    private fun setUiData() {
        if (response.order != null) {
            updateOrderStatusModel.orderId = response.order.id

            if (response.order.pickupLocationDetails != null)
                locationName = response.order.pickupLocationDetails

            orderPrice = if (response.price == null) response.order.price.toString() else response.price.toString()
            if (response.order.deliveryFee != null)
                deliveryFee = response.order.deliveryFee.toString()

            pickupItemLocation = LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)
            dropOffItemLocation = LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)


        }

        if (response.user != null) {
            clientName = response.user.fullName
            clientPhoneNumber = response.user.phoneNumber
            Log.d(TAG, clientPhoneNumber)

            if (response.user != null && response.user.profilePictureUrl != null && response.user.profilePictureUrl.isNotEmpty()) {

                val options = RequestOptions()
                        .override(100, 100)
                        .placeholder(R.drawable.ic_logo)
                Glide
                        .with(activity)
                        .load(imageBaseUrl + response.user.profilePictureUrl)
                        .apply(options)
                        .into(iv_search_driver_loading)
            }
        }

        setUi()
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setFloatingButtonVisibility(false)
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name))
        if (!hasLocationPermissions(activity!!)) {
            ActivityCompat.requestPermissions(activity!!, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
        } else
            easyWayLocation.beginUpdates()

        if (step >= 2)
            cancelOrderContainer.visibility = View.GONE



        /*if (FastSave.getInstance().getString(DELIVERY_FEE, "") != "")
            tv_order_cost_driver_process.text = "" + (FastSave.getInstance().getString(DELIVERY_FEE, "").toDouble() + orderPrice.toDouble()) + " " + getString(R.string.sar)*/


    }

    override fun onPause() {
        // stop location updates (saves battery)
        easyWayLocation.endUpdates()
        super.onPause()
    }


    override fun onDestroy() {
        super.onDestroy()
        job?.cancel()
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

    @SuppressLint("MissingPermission")
    private fun detectLocation() {
        if (activity != null) {
            val latLng = LatLng(easyWayLocation.latitude, easyWayLocation.longitude)
//            placeMarkerVectorOnMap(latLng, 1, map!!, activity!!, R.drawable.ic_my_location)
            placeMarkerOnMap(latLng, 1, map!!, activity!!, R.drawable.ic_map_pin_1)
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            LOCATION_SETTING_REQUEST_CODE ->
                easyWayLocation.onActivityResult(resultCode);
        }
    }


    fun getDirections(pickupLocation: LatLng, dropOffLocation: LatLng, activity: Activity, map: GoogleMap) {
        GoogleDirection.withServerKey(activity.getString(R.string.google_maps_server_key_for_directions))
                .from(pickupLocation)
                .to(dropOffLocation)
                .execute(object : DirectionCallback {

                    override fun onDirectionSuccess(direction: Direction, rawBody: String) {
                        if (direction.isOK) {
                            // Do something

//                            addIconToMap(dropOffLocation, R.drawable.ic_home_pin)
                            Log.d("PickupLocation fragment", "Direction success")
                            val leg: Leg = direction.routeList[0].legList[0]
                            val directionPositionList: java.util.ArrayList<LatLng> = leg.directionPoint
                            val polylineOptions: PolylineOptions = DirectionConverter.createPolyline(activity, directionPositionList, 5, activity!!.resources.getColor(R.color.yellow_orange))
                            map.addPolyline(polylineOptions)
                            isDirectionDrawn = true

                        } else {
                            // Do something
                            Log.d("PickupLocation fragment", "" + direction.errorMessage)
                        }
                    }

                    override fun onDirectionFailure(t: Throwable) {
                        // Do something
                        Log.d("PickupLocation fragment", "" + t.localizedMessage)
                    }
                })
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
