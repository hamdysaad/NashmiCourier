package com.shgardi.intro.presentation

import androidx.lifecycle.viewModelScope
import com.shgardi.basecore.presentation.bases.BaseEvent
import com.shgardi.basecore.presentation.bases.BaseViewModel2
import com.shgardi.intro.data.models.IntroResponse
import com.shgardi.intro.domain.usecase.GetIntroUseCase
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IntroViewModel @Inject constructor(
    private val getIntroUseCase: GetIntroUseCase
) : BaseViewModel2<IntroUiState, BaseEvent>() {
    override fun state(): Flow<IntroUiState> {
        return state.filterIsInstance()
    }

    var itemList: List<IntroResponse.IntroListResponse?> = emptyList()

    fun getIntroPages() {
        viewModelScope.launch {
            getIntroUseCase.invoke().collectLatest { response ->
                when (response.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> triggerUiState(IntroUiState(response.data!!.map {
                        it!!
                        IntroUiState.IntroItemsUiState(
                            audioSrc = it.audioSrc,
                            description = it.description,
                            imageSrc = it.imageSrc,
                            isImage = it.isImage,
                            isVideo = it.isVideo,
                            videoSrc = it.videoSrc
                        )
                    }))
                    else -> triggerErrorState(response.message)
                }
            }
        }
    }

}