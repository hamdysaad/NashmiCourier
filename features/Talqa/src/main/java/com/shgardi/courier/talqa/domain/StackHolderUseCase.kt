package com.shgardi.courier.talqa.domain

import com.shgardi.auth.domain.profile.GetLocaleUserUseCase
import com.shgardi.auth.domain.profile.UpdateLocaleUserProfileUseCase
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.basecore.data.StackHolderFeature
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class StackHolderUseCase @Inject constructor(
    private val userProfileUseCase: GetLocaleUserUseCase,
    private val updateLocaleUserProfileUseCase: UpdateLocaleUserProfileUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {


    suspend fun invoke(): StackHolderFeature {
        return withContext(dispatcher) {
            StackHolderFeature.fromId(userProfileUseCase.invoke().stakeholdersFeature)
        }
    }

    suspend fun isTalqa(): Boolean {
        return invoke() == StackHolderFeature.TALQA
    }

    suspend fun updateStackHolder(stackHolder: Int) {
        withContext(dispatcher) {
            updateLocaleUserProfileUseCase.updateStackHolder(stackHolder)
        }
    }

}