package base.shgardi.basestructure.huawei.map_handler

import android.app.Activity
import android.content.Context
import android.content.res.Resources
import android.graphics.Color
import android.util.Log
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.App
import base.shgardi.basestructure.R
import base.shgardi.basestructure.utils.disable
import base.shgardi.basestructure.utils.isNightMode
import base.shgardi.basestructure.utils.setCameraPosition
import com.akexorcist.googledirection.model.Leg
import com.amalbit.trail.Route
import com.amalbit.trail.RouteOverlayView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.*
import com.google.maps.android.heatmaps.Gradient
import com.google.maps.android.heatmaps.HeatmapTileProvider
import java.util.*


class GmsMap(val map: GoogleMap?) : IShgardiMap {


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
        map?.disable()
    }

    override fun addMarker(markerOptions: ShgardiMarketOption): IShgardiMarker {

        val marker = markerOptions.toGmsMarkerOption()?.let { map?.addMarker(it) }

        return GmsMarker(marker)
    }

    override fun setCameraPosition(latLngs: ArrayList<ShgardiLatLng>, animateCamera: Boolean) {
        map?.setCameraPosition(latLngs.toGmsLatLng(), animateCamera)
    }

    override fun drawHitmap(latLngs: ArrayList<ShgardiLatLng>, color: Int) {
        val yellowHeat: IntArray = intArrayOf(color)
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
        }
    }

    override fun uiSettingsIsCompassEnabled(b: Boolean) {
        map?.uiSettings?.isCompassEnabled = b
    }

    override fun moveCamera(latLng: ShgardiLatLng, fl: Float) {
        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng.toGmsLatLng(), 15f))
    }


    override fun animateCamera(latLng: ShgardiLatLng, fl: Float) {
        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng.toGmsLatLng(), fl))
    }

    override fun setNashmiStyle(activity: Activity) {
        val tag = "MapStyle"
        try {
            // Customise the styling of the base map using a JSON object defined
            // in a raw resource file.

            val jsonFile =
                if (isNightMode(activity)) R.raw.mapstyle_night else R.raw.mapstyle
            val styleOption = MapStyleOptions.loadRawResourceStyle(activity, jsonFile)
            val success = setMapStyle(styleOption)
            if (!success) {
                Log.e(tag, "Style parsing failed.")
            }
        } catch (e: Resources.NotFoundException) {
            Log.e(tag, "Can't find style. Error: ", e)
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
        map?.listenMapMoving()
    }

    override fun animateToCurrentLatLng() {

        TODO()
        //map?.animateToCurrentLatLng()
    }

    override fun moveToCurrentLatLng() {
        TODO()
//        map?.moveToCurrentLatLng()
    }

    override fun drawPath(leg: Leg?, mapOverlayView_cost: RouteOverlayView, context: Context?) {
        leg ?: return
        map ?: return
        context ?: return


        /*val directionsList = leg.directionPoint.toShgardiLatLng().toGmsLatLng()

        if (directionsList.size  > 0) {

            val options = PolylineOptions()
            options.color(Color.rgb(0, 179, 253))
            options.width(15f)
            options

            options.addAll(directionsList)

            map.addPolyline(options)
        }

        map.setCameraPosition(directionsList)*/

        map.setCameraPosition(leg.directionPoint)

        Route.Builder(mapOverlayView_cost)
            .setRouteType(RouteOverlayView.RouteType.PATH)
            .setCameraPosition(map.cameraPosition)
            .setProjection(map.projection)
            .setLatLngs(leg.directionPoint)
            .setBottomLayerColor(ContextCompat.getColor(context, R.color.yellow_orange))
            .setTopLayerColor(ContextCompat.getColor(context, R.color.manatee))
            .create()
    }

    override fun onCameraMoveCostFragment(mapoverlayviewCost: RouteOverlayView?) {
        map?.setOnCameraMoveListener {
            try {
                mapoverlayviewCost?.onCameraMove(map.projection, map.cameraPosition)
            } catch (e: Exception) {
            }
        }
    }

    override fun addPolyline(area: List<ShgardiLatLng>, color: Int, width: Float): Any? {
        return map?.addPolyline(
            PolylineOptions()
                .addAll(area.toGmsLatLng())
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
        val options = PolygonOptions().addAll(area.toGmsLatLng()).geodesic(true)
            .fillColor(fillColor)
            .geodesic(true)
            .strokeColor(stokeColor)
        return map?.addPolygon(options)
    }

    fun setMapStyle(styleOption: MapStyleOptions?): Boolean {
        return map?.setMapStyle(styleOption) ?: false
    }


}


fun GoogleMap.listenMapMoving() {
    /*setOnCameraChangeListener {
        cameraPosition?.target?.let {
//                fetchAddressFromIntentServer(it)
            try {
                inPolygonArea.value = inPolygonArea(it.latitude, it.longitude)
                newLocation.value = LatLng(it.latitude, it.longitude)

            } catch (e: Exception) {
            }

        }
    }*/
}

fun GoogleMap.animateToCurrentLatLng() {
    /* try {
         animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatlng, 16f))
     } catch (e: Exception) {
     }*/
}


fun GoogleMap.moveToCurrentLatLng() {
    /*try {
        Log.d("TestingLatLng ", "move to current latlng ")
        Log.d("TestingLatLng ", "move to current latlng " + currentLatlng?.longitude + " long " + currentLatlng?.longitude)
        moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatlng, 16f))
    } catch (e: Exception) {

    }*/
}


