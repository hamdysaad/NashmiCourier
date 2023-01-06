package base.shgardi.basestructure.huawei.map_handler

import android.content.Context
import base.shgardi.basestructure.utils.HmsGmsUtil

object PolygonFactory {


    fun getPolygonInstance(context: Context?): IShgardiPoly {

        return if (HmsGmsUtil.isGmsAvailable(context)) GmsPolygon() else HmsPolygon()

    }
}