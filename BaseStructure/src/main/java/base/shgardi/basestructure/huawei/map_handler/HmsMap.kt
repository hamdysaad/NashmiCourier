package base.shgardi.basestructure.huawei.map_handler

import android.app.Activity
import android.content.Context
import android.content.res.Resources
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.App
import base.shgardi.basestructure.R
import base.shgardi.basestructure.utils.isNightMode
import com.akexorcist.googledirection.model.Leg
import com.amalbit.trail.RouteOverlayView
import com.google.android.gms.maps.model.Polygon
import com.huawei.hms.maps.CameraUpdateFactory
import com.huawei.hms.maps.HuaweiMap
import com.huawei.hms.maps.model.*
import timber.log.Timber
import java.util.*


class HmsMap(val map: HuaweiMap?) : IShgardiMap {
    override var uiSettingsIsRotateGesturesEnabled: Boolean
        get() = map?.uiSettings?.isRotateGesturesEnabled ?: false
        set(value) {
            map?.uiSettings?.isRotateGesturesEnabled = value
        }


    override val cameraPosition: ShgardiLatLng?
        get() = map?.cameraPosition?.target?.toShgardiLatLng()


    override fun clear() {
        map?.clear()
    }

    override fun disable() {

        // TODO()


    }

    override fun addMarker(markerOptions: ShgardiMarketOption): IShgardiMarker {

        val marker = map?.addMarker(markerOptions.toHmsMarkerOption())
        return HmsMarker(marker)
    }

    override fun setCameraPosition(latLngs: ArrayList<ShgardiLatLng>, animateCamera: Boolean) {

//        TODO()

    }

    override fun drawHitmap(latLngs: ArrayList<ShgardiLatLng>, color: Int) {


//        TODO()

        /*val yellowHeat: IntArray = intArrayOf(Color.rgb(255, 200, 25))
        val startPoints: FloatArray = floatArrayOf(1f)
        val gradientGreen = Gradient(yellowHeat, startPoints)

        val mProvider = HeatmapTileProvider.Builder()
                .data(latLngs.toGmsLatLng())
                .radius(50)
                .gradient(gradientGreen)
                .build()

        try {
            map?.addTileOverlay(TileOverlayOptions().tileProvider(mProvider))
        } catch (e: Exception) {
        }*/
    }

    override fun uiSettingsIsCompassEnabled(b: Boolean) {
        map?.uiSettings?.isCompassEnabled = b
    }

    override fun moveCamera(latLng: ShgardiLatLng, fl: Float) {
        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng.toHmsLatLng(), 15f))
    }


    override fun animateCamera(latLng: ShgardiLatLng, fl: Float) {
        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng.toHmsLatLng(), fl))
    }

    override fun setNashmiStyle(activity: Activity) {
        val tag = "MapStyle"
        try {

            val jsonFile = if (isNightMode(activity)) R.raw.mapstyle_night else R.raw.mapstyle
            val styleOption = MapStyleOptions.loadRawResourceStyle(activity, jsonFile)
            val success = setMapStyle(styleOption)
            if (!success) {
                Timber.e("Style parsing failed.")
            }
        } catch (e: Resources.NotFoundException) {
            e.printStackTrace()
        }
    }

    override fun setOnCameraMoveStartedListener(callback: () -> Unit) {
        map?.setOnCameraMoveStartedListener {
            callback.invoke()
        }
    }

    override fun setOnCameraMoveListener(callback: () -> Unit?) {
        map?.setOnCameraMoveListener {
            callback.invoke()
        }
    }

    override fun listenMapMoving() {
        //TODO("Not yet implemented")
    }

    override fun animateToCurrentLatLng() {
        //TODO("Not yet implemented")
    }

    override fun moveToCurrentLatLng() {
        //TODO("Not yet implemented")
    }

    override fun drawPath(leg: Leg?, mapOverlayView_cost: RouteOverlayView, context: Context?) {
        //TODO("Not yet implemented")

        Timber.e("points = ${leg?.directionPoint}")

        leg ?: return
        map ?: return
        context ?: return


        val directionsList = leg.directionPoint.toShgardiLatLng().toHmsLatLng()

        if (directionsList.size > 0) {

            val options = PolylineOptions()
            options.width(3f)
            options.color(ContextCompat.getColor(context, R.color.yellow_orange))

            options.addAll(directionsList)

            map.addPolyline(options)
        }
    }

    override fun onCameraMoveCostFragment(mapoverlayviewCost: RouteOverlayView?) {
        //TODO("Not yet implemented")
    }

    override fun addPolyline(area: List<ShgardiLatLng>, color: Int, width: Float): Any? {
        return map?.addPolyline(
            PolylineOptions()
                .addAll(area.toHmsLatLng())
                .width(width)
                .color(
                    ContextCompat.getColor(
                        App.appInstance?.baseContext ?: return null,
                        color
                    )
                )
        )
    }

    override fun addPolygon(
        area: List<ShgardiLatLng>,
        stokeColor: Int,
        fillColor: Int,
        stokeWidth: Float
    ): Any? {
        val options = PolygonOptions().addAll(area.toHmsLatLng()).geodesic(true)
            .fillColor(fillColor)
            .geodesic(true)
            .strokeColor(stokeColor)

        return map?.addPolygon(options)
    }

    private fun setMapStyle(styleOption: MapStyleOptions?): Boolean {
        return map?.setMapStyle((styleOption)) ?: false
    }


}

