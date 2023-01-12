package com.shgardi.intro.presentation

import com.shgardi.basecore.presentation.bases.BaseEvent
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.basecore.presentation.bases.BaseViewModel2
import com.shgardi.intro.domain.usecase.GetIntroUseCase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class IntroViewModel @Inject constructor(
    getIntroUseCase: GetIntroUseCase
) : BaseViewModel2<BaseUiState, BaseEvent>() {
    override fun state(): Flow<BaseUiState> {
        return state
    }


}