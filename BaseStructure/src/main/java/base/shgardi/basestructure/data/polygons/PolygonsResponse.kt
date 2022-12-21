package base.shgardi.basestructure.data.polygons

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName

class PolygonsResponse() : AppBaseResponse(){
    val response: Response?= null

    data class Response(
            @SerializedName("geometries") val geometries: List<Geometries>
    )

    data class Geometries(
            @SerializedName("id") val id: Int,
            @SerializedName("name") val name: String,
            @SerializedName("areaId") val areaId: Int,
            @SerializedName("type") val type: String,
            @SerializedName("coordinates") val coordinates: List<List<List<Double>>>
    )


}
