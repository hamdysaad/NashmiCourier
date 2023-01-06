package base.shgardi.basestructure.data.finance.base_donation.data_source

import base.shgardi.basestructure.data_layer.Resource
import javax.inject.Inject

class DonationRemoteDataSource @Inject constructor(
    private val fromRemoteFileDataSource: RemoteFileDataSource
) {
    fun getDonationPartner(): Resource<String?> =
        fromRemoteFileDataSource.getJsonStrFromURLWithFlow()
}
