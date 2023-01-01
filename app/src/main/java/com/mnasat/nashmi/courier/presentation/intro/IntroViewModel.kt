package com.mnasat.nashmi.courier.presentation.intro

import base.shgardi.basestructure.presentation.BaseEvent
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.presentation.BaseViewModel2
import com.mnasat.nashmi.courier.domain.usecases.Intro.GetIntroUseCase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class IntroViewModel @Inject constructor(
    getIntroUseCase: GetIntroUseCase
) : BaseViewModel2<BaseUiState , BaseEvent>() {
    override fun state(): Flow<BaseUiState> {
        return state
    }


}