package com.shgardi.courier.talqa.domain

import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TalqaRunningShiftHandler @Inject constructor(
    private val isTalqaUseCase: CheckIsTalqaUseCase,
    private val talqaRunningShiftUseCase: GetTalqaRunningShiftUseCase
) {

    private val _talqaRunningShiftState = MutableStateFlow<TalqaRunningShiftResponse?>(null)
    val talqaRunningShiftState = _talqaRunningShiftState


    init {
        init()
    }

    fun init() {
        if (isTalqa()) {
            loadTalqaRunningShift()
        }
    }

    fun isTalqa() = isTalqaUseCase.invoke()

    fun loadTalqaRunningShift() {
        CoroutineScope(Dispatchers.IO).launch {
            _talqaRunningShiftState.value = talqaRunningShiftUseCase.invoke()
        }
    }
}