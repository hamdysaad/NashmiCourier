package base.shgardi.basestructure.app_base.data.identity

import android.content.Context
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data.identity.Encryptor
import base.shgardi.basestructure.data_layer.APIConfig

class IdentityApiConfig(
    private val app: App,
    authenticate: ShgardiAuthenticate
) : APIConfig<IdentityApiServices>(authenticate) {

    override fun getBaseUrl(): String {
        return app.getBaseUrl()
    }

    override fun getApiService(): Class<IdentityApiServices> {
        return IdentityApiServices::class.java
    }

    override fun getContext(): Context {
        return app
    }

    override fun getIsDebugBuild(): Boolean {
        return app.getIsDebugBuild()
    }

    override fun getHeaders(): HashMap<String, String>? {
        return super.getHeaders()?.apply {
            put(
                IdentityApiServices.SHGARDI_KEY_HEADER_TAG,
                Encryptor.getEncryptedIdentityApiKey()
            )
        }
    }


}