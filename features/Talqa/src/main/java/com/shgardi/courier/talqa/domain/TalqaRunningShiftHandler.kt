package com.shgardi.courier.talqa.domain

import com.shgardi.basecore.data.StackHolderFeature
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TalqaRunningShiftHandler @Inject constructor(
    private val isTalqaUseCase: StackHolderUseCase,
    private val talqaRunningShiftUseCase: GetTalqaRunningShiftUseCase,
) {

    private val _talqaRunningShiftState = MutableStateFlow<TalqaRunningShiftResponse?>(null)
    val talqaRunningShiftState = _talqaRunningShiftState.asStateFlow()

    private val _inZone = MutableStateFlow<NetworkResource<Boolean>>(NetworkResource.loading())
    val inZone = _inZone.asStateFlow()

    fun init() {
        CoroutineScope(Dispatchers.IO).launch {
            if (isTalqa()) {
                loadTalqaRunningShift()
            }
        }
    }

    fun isTalqa() = isTalqaUseCase.getStackHolder() == StackHolderFeature.TALQA

    fun loadTalqaRunningShift() {
        CoroutineScope(Dispatchers.IO).launch {
            _talqaRunningShiftState.value = talqaRunningShiftUseCase.invoke()
        }
    }

    fun updateIsInZone(inZone: Boolean) {
        if (_talqaRunningShiftState.value == null) return
        _inZone.value = NetworkResource.success(inZone)
    }

    fun programSuspended() {
        _talqaRunningShiftState.value = null
    }

    fun setStackHolderFeature(isActive: Boolean, stackHolder: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            if (isActive) {
                setUserProfileStackHolder(stackHolder)
                loadTalqaRunningShift()
            }
            else setUserProfileStackHolder(StackHolderFeature.NONE.id)
        }
    }

    private suspend fun setUserProfileStackHolder(stackHolder: Int) {
        withContext(Dispatchers.Default) {
            isTalqaUseCase.updateStackHolder(stackHolder)
        }
    }

}