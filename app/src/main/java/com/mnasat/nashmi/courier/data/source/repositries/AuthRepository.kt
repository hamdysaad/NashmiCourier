package com.mnasat.nashmi.courier.data.source.repositries

import com.mnasat.nashmi.courier.data.remote.ApiEndpointInterface
import com.mnasat.nashmi.courier.domain.models.requests.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.CheckPhoneNumberWithPasswordResponse
import kotlinx.coroutines.Deferred
import org.koin.core.KoinComponent


class AuthRepository(val apiServices: ApiEndpointInterface) : KoinComponent {

    fun checkPhoneNumberWithPasswordAsync(request: CheckPhoneNumberWithPasswordModel): Deferred<BaseResponse<CheckPhoneNumberWithPasswordResponse>> {
        return apiServices.checkPhoneNumberWithPasswordAsync(request)
    }

}