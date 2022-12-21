package base.shgardi.basestructure.huawei.map_handler

import android.app.Activity
import android.content.Context
import android.graphics.Color
import base.shgardi.basestructure.R
import com.akexorcist.googledirection.model.Leg
import com.amalbit.trail.RouteOverlayView

interface IShgardiMap {

    var uiSettingsIsRotateGesturesEnabled: Boolean
    val cameraPosition: ShgardiLatLng?

    fun clear()
    fun disable()
    fun addMarker(markerOptions: ShgardiMarketOption): IShgardiMarker
    fun setCameraPosition(latLngs: ArrayList<ShgardiLatLng>, animateCamera: Boolean)
    fun drawHitmap(latLngs: ArrayList<ShgardiLatLng>, color: Int = Color.rgb(255, 0, 0))
    fun uiSettingsIsCompassEnabled(b: Boolean)
    fun moveCamera(
        latLng: ShgardiLatLng,
        fl: Float
    )// map.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))

    fun animateCamera(
        latLng: ShgardiLatLng,
        fl: Float
    ) //CameraUpdateFactory.newLatLngZoom(latLng, 15f)

    fun setNashmiStyle(activity: Activity)
    fun setOnCameraMoveStartedListener(callback: () -> Unit)
    fun setOnCameraMoveListener(callback: () -> Unit?)
    fun listenMapMoving()
    fun animateToCurrentLatLng()
    fun moveToCurrentLatLng()
    fun drawPath(leg: Leg?, mapOverlayView_cost: RouteOverlayView, context: Context?)
    fun onCameraMoveCostFragment(mapoverlayviewCost: RouteOverlayView?)
    fun addPolyline(
        area: List<ShgardiLatLng>,
        color: Int = R.color.yellow_orange,
        width: Float = 4f
    ): Any?

    fun addPolygon(
        area: List<ShgardiLatLng>,
        stokeColor: Int = R.color.yellow_orange,
        fillColor: Int = R.color.yellow_orange,
        stokeWidth: Float = 4f
    ): Any?
}