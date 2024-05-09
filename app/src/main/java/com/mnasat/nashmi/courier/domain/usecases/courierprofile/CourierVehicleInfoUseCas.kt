package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import com.mnasat.nashmi.courier.domain.models.responses.UpdateDocumentResponse
import com.mnasat.nashmi.courier.domain.repositries.CourierProfileRepository
import com.shgardi.auth.data.repositories.AuthenticationRepository
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.basecore.data.VehicleInfo
import com.shgardi.basecore.data.VehicleInfoSave
import com.shgardi.network.AppBaseResponse
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import retrofit2.Response
import javax.inject.Inject

class CourierVehicleInfoUseCas @Inject constructor(
    private val repo: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
    private val repository: CourierProfileRepository
) {
    suspend fun getCourierVehicleInfo(userId: String): NetworkResource<VehicleInfo?> {
        return withContext(dispatcher) {
             repo.getCourierVehicleInfo(userId).map { it }
        }
    }
    suspend  fun updateCourierVehicleInfo(vehicleInfo: VehicleInfo): NetworkResource<AppBaseResponse?> {
        return withContext(dispatcher) {
             repo.updateCourierVehicleInf(vehicleInfo).map { it }
        }
    }
    suspend  fun updateCourierVehicleInfo(vehicleInfo:MultipartBody ): NetworkResource<AppBaseResponse?> {
        return withContext(dispatcher) {
             repo.updateCourierVehicleInf(vehicleInfo)
        }
    }
    suspend  fun updateCourierVehicleInfo(vehicleInfo: VehicleInfoSave): NetworkResource<AppBaseResponse?> {
        return withContext(dispatcher) {
             repo.updateCourierVehicleInf(vehicleInfo)
        }
    }
}
