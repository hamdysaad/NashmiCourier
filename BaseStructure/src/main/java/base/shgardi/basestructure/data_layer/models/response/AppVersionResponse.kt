package base.shgardi.basestructure.data_layer.models.response

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class AppVersionResponse : AppBaseResponse() {

        var response: Response? = null

        data class Response(
                val id: String,
                val lastVersion: String,
                val minimumSupportVersion: String,
                val name: String
        )
}



