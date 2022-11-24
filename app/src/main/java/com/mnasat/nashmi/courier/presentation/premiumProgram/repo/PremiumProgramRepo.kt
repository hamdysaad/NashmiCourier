package com.mnasat.nashmi.courier.presentation.premiumProgram.repo

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.ErrorString
import com.shgardi.network.NetworkResource
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.*
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShiftUIState
import com.mnasat.nashmi.courier.presentation.premiumProgram.toUIState
import com.shgardi.basecore.App
import com.shgardi.network.DataLayerFactory
import com.shgardi.network.ErrorString
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Singleton
class PremiumProgramRepo @Inject constructor(
    shgardiAuthenticate: ShgardiAuthenticate,
    app: App,
    val apiServices: ApiServices
) : BaseRepository(
    shgardiAuthenticate,
    app
) {

    var response: GuaranteeConfigurationResponse? = null
    var premiumShiftsList: List<PremiumShiftUIState>? = emptyList()

    suspend fun getGovernment(): NetworkResource<GetGovernmentResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getGovernmentsAsync()
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getCities(governmentId: Int): NetworkResource<GetCityResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getCitiesAsync(governmentId)
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getZones(cityId: Int): NetworkResource<GetZonesResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getZonesAsync(cityId)
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getGetGuaranteeShifts(zoneId: Int): NetworkResource<GetGuaranteeShiftResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getGuaranteeShiftsAsync(zoneId)
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun applyGetGuaranteeShifts(body: ApplyShiftBody): NetworkResource<ApplyShiftResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.applyGuaranteeShiftsAsync(body)
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun calculateShiftPrice(body: CalculateShiftBody): NetworkResource<CalculateShiftResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.calculateShiftPriceAsync(body)
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getGuaranteeConfiguration(): NetworkResource<GuaranteeConfigurationResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getGuaranteeConfiguration()
            }.addOnSuccess {
                response = it
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getPremiumShifts(): NetworkResource<GetPremiumShiftsResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getPremiumShiftsAsync()
            }.addOnSuccess {
                premiumShiftsList = it?.response?.map { shift ->
                    shift.toUIState()
                }
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getZoneDetails(): NetworkResource<GetZoneDetailsResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getZoneDetailsAsync()
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getRunningShift(): NetworkResource<GetRunningShiftResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getRunningShiftAsync()
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getActiveShifts(): NetworkResource<GetActiveShiftResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getActiveShiftsAsync()
            }.addOnSuccess {
//                if(it?.response?.isNullOrEmpty() == true)
//                    it.setDummyData()
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getShiftDetails(id: Int?): NetworkResource<ShiftDetailsResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getShiftDetails(id)
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getShiftDetailsForDate(request: ShiftDetailsForDateRequest): NetworkResource<GetShiftDetailsForDateResponse> {
        return suspendCoroutine { continuation ->
            val map = HashMap<String, Any>()
            request.shiftId?.let { map["shiftId"] = it }
            request.date?.let { map["date"] = it.split("T").first() }
            DataLayerFactory.withDeferred {
                apiServices.getShiftDetailsForDateAsync(map)
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }
}