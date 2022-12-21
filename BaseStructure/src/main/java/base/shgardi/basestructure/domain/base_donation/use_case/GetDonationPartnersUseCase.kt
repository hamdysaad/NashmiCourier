package base.shgardi.basestructure.domain.base_donation.use_case

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.base_donation.repository.DonationRepository
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.presentation.base_donation.ui_state.DonationPartnerDto
import base.shgardi.basestructure.presentation.base_donation.ui_state.DonationPartnerUiState
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetDonationPartnersUseCase @Inject constructor(
    private val repository: DonationRepository
) {

    fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        langCode: String
    ): Flow<Resource<DonationPartnerUiState?>> {
        return flow {
            emit(Resource.loading(null))
            val response = repository.getDonatePartner()
            emit(
                Resource(
                    data = parseFromString(response.data, langCode),
                    status = Status.SUCCESS,
                    message = response.message
                )
            )
        }.flowOn(dispatcher)
    }

    private fun parseFromString(data: String?, langCode: String): DonationPartnerUiState {
        val myType = object : TypeToken<DonationPartnerDto>() {}.type
        val donationPartner = Gson().fromJson<DonationPartnerDto>(data, myType)
        donationPartner ?: return DonationPartnerUiState()
        return DonationPartnerUiState(
            partnerId = donationPartner?.partnerId,
            bannerUrl = if (langCode == "ar") imageIdentityURL + donationPartner.bannerUrl?.ar else imageIdentityURL + donationPartner.bannerUrl?.en,
            description = if (langCode == "ar") donationPartner.description?.ar else donationPartner.description?.en,
            logoUrl = if (langCode == "ar") imageIdentityURL + donationPartner.logoUrl?.ar else imageIdentityURL + donationPartner.logoUrl?.en,
            coverUrl = if (langCode == "ar") imageIdentityURL + donationPartner.coverUrl?.ar else imageIdentityURL + donationPartner.coverUrl?.en,
            name = if (langCode == "ar") donationPartner.name?.ar else donationPartner.name?.en,
            title = if (langCode == "ar") donationPartner.title?.ar else donationPartner.title?.en,
            maxAmount = donationPartner.maxAmount,
            minAmount = donationPartner.minAmount
        )
    }
}