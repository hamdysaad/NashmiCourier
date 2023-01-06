package base.shgardi.basestructure.data.finance.base_donation.data_source

import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.base.authentication.config.DebugEnvPrefs
import base.shgardi.basestructure.data_layer.Resource
import timber.log.Timber
import java.net.URL
import javax.inject.Inject

class RemoteFileDataSource @Inject constructor(
    debugEnvPrefs: DebugEnvPrefs
) {

    private val liveJson = "https://config.cdn.shgardi.app/donation/DonationJson_Production.json"
    private val devJson = "https://dev.cdn.shgardi.app/Config/donation/DonationJson_dev.json"
    private val stageJson = "https://stage.cdn.shgardi.app/Config/donation/DonationJson_stage.json"

    private val filename = "donation.json"

    private var url: String = when (debugEnvPrefs.getFlavorEnv()) {
        FlavorType.PROD.value -> liveJson
        FlavorType.DEV.value -> devJson
        FlavorType.STAGING.value -> stageJson
        else -> liveJson
    }


    fun getJsonStrFromURLWithFlow(): Resource<String> {
        return try {
            val str = URL(url).readText()
            Timber.d("getJsonStrFromURL file Donation : $str")
            (Resource.success(str))
        } catch (ex: Exception) {
            ex.printStackTrace()
            Resource.error(ex.message)
        }
    }

}
