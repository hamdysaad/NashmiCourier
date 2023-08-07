package com.shgardi.courier.talqa.domain

import com.shgardi.auth.domain.profile.GetLocaleUserUseCase
import com.shgardi.auth.domain.profile.UpdateLocaleUserProfileUseCase
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.basecore.data.StackHolderFeature
import dagger.Reusable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Reusable
class StackHolderUseCase @Inject constructor(
    private val userProfileUseCase: GetLocaleUserUseCase,
    private val updateLocaleUserProfileUseCase: UpdateLocaleUserProfileUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    private val _stackHolderObservable = MutableStateFlow(StackHolderFeature.NONE)
    val stackHolderObservable: StateFlow<StackHolderFeature> = _stackHolderObservable.asStateFlow()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            invoke()
        }
    }

    private suspend fun invoke() {
        return withContext(dispatcher) {
            updateStackHolderObservable(userProfileUseCase.invoke().stakeholdersFeature)
        }
    }

    fun getStackHolder(): StackHolderFeature {
        return _stackHolderObservable.value
    }

    private fun updateStackHolderObservable(stackHolder: Int) {
        _stackHolderObservable.value = StackHolderFeature.fromId(stackHolder)
    }

    suspend fun updateStackHolder(stackHolder: Int) {
        withContext(dispatcher) {
            updateLocaleUserProfileUseCase.updateStackHolder(stackHolder)
            updateStackHolderObservable(stackHolder)
        }
    }

}