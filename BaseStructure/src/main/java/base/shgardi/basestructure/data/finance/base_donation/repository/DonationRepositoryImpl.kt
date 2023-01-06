package base.shgardi.basestructure.data.finance.base_donation.repository

import base.shgardi.basestructure.data.finance.base_donation.data_source.DonationRemoteDataSource
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.base_donation.repository.DonationRepository

class DonationRepositoryImpl(
    private val remoteDataSource: DonationRemoteDataSource
) : DonationRepository {

    override suspend fun getDonatePartner(): Resource<String?> =
        remoteDataSource.getDonationPartner()
}