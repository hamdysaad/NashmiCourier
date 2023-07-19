package com.shgardi.courier.talqa.domain

import com.shgardi.auth.domain.profile.GetLocaleUserUseCase
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.basecore.data.StackHolderFeature
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CheckIsTalqaUseCase @Inject constructor(
    private val userProfileUseCase: GetLocaleUserUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend fun invoke(): Boolean {
        return withContext(dispatcher) {
            userProfileUseCase.invoke().stakeholdersFeature == StackHolderFeature.TALQA.id
        }
    }
}