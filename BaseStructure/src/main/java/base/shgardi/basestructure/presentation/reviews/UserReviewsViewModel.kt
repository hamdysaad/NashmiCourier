package base.shgardi.basestructure.presentation.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.domain.usecaes.rate.PrepareReviewsActivityUiStateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class UserReviewsViewModel @Inject constructor(
    private val getReviewsListUseCase: PrepareReviewsActivityUiStateUseCase
) : ViewModel() {


    suspend fun getUiState() = getReviewsListUseCase.invoke(viewModelScope)
}