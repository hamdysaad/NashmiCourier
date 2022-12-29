package base.shgardi.basestructure.presentation.base_donation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.base_donation.use_case.GetDonationPartnersUseCase
import base.shgardi.basestructure.presentation.base_donation.ui_state.DonationPartnerUiState
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.*
import javax.inject.Inject

@HiltViewModel
class DonationViewModel @Inject constructor(
    private val getDonationPartnersUseCase: GetDonationPartnersUseCase,
) : ViewModel() {
    val donationPartnersFlowState =
        MutableStateFlow<Resource<DonationPartnerUiState?>>(Resource.empty())

    init {
        getAllDonationPartners(Locale.getDefault().language)
    }

    fun getAllDonationPartners(langCode: String) {
        getDonationPartnersUseCase.invoke(Dispatchers.IO, langCode).onEach {
            donationPartnersFlowState.emit(Resource.success(it.data))
        }.launchIn(viewModelScope)
    }

}