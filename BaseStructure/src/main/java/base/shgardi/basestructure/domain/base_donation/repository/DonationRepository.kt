package base.shgardi.basestructure.domain.base_donation.repository

import base.shgardi.basestructure.data_layer.Resource

interface DonationRepository {
    suspend fun getDonatePartner(): Resource<String?>
}