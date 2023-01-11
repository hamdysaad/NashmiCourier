package base.shgardi.basestructure.huawei.map_handler


import com.google.android.gms.maps.model.LatLng
import com.huawei.hms.maps.model.CameraPosition  as HmsCameraPosition
import java.lang.Exception
import com.huawei.hms.maps.model.LatLng as HmsLatLng

import com.google.android.gms.maps.model.LatLng as GmsLatLng


fun LatLng.toShgardiLatLng(): ShgardiLatLng {
    return ShgardiLatLng(latitude, longitude)
}


fun <E> java.util.ArrayList<E>.toShgardiLatLng(): java.util.ArrayList<ShgardiLatLng> {

    return try {
        val list = ArrayList<ShgardiLatLng>()

        this.forEach {
            list.add((it as LatLng).toShgardiLatLng())
        }

        list
    } catch (ex: Exception) {
        ex.printStackTrace()
        ArrayList()
    }
}



 fun <E> java.util.ArrayList<E>.toGmsLatLng(): java.util.ArrayList<GmsLatLng> {


     return try {
         val list = ArrayList<GmsLatLng>()
         this.forEach {
             list.add((it as ShgardiLatLng).toGmsLatLng())
         }

         list
     } catch (ex: Exception) {
         ex.printStackTrace()
         ArrayList()
     }
}

 fun <E> List<E>.toGmsLatLng(): List<GmsLatLng> {
     return try {
         val list = mutableListOf<GmsLatLng>()

         this.forEach {
             list.add((it as ShgardiLatLng).toGmsLatLng())
         }

         list
     } catch (ex: Exception) {
         ex.printStackTrace()
         mutableListOf()
     }
}



 fun <E> List<E>.toHmsLatLng(): List<HmsLatLng> {

     return try {
         val list = mutableListOf<HmsLatLng>()
         this.forEach {
             list.add((it as ShgardiLatLng).toHmsLatLng())
         }
         list
     } catch (ex: Exception) {
         ex.printStackTrace()
         mutableListOf<HmsLatLng>()
     }
}



 fun <E> java.util.ArrayList<E>.ToHmsLatLng(): java.util.ArrayList<HmsLatLng> {


     return try {
         val list = ArrayList<HmsLatLng>()
         this.forEach {
             list.add((it as ShgardiLatLng).toHmsLatLng())
         }

         list
     } catch (ex: Exception) {
         ex.printStackTrace()
         ArrayList()
     }
}


fun HmsLatLng.toShgardiLatLng(): ShgardiLatLng? {

    return  ShgardiLatLng(latitude, longitude)
}
