package com.mnasat.nashmi.courier.presentation.premiumProgram.repo

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.ErrorString
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.*
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShiftUIState
import com.mnasat.nashmi.courier.presentation.premiumProgram.toUIState
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Singleton
class PremiumProgramRepo @Inject constructor(
    refreshTokenUseCase: RefreshTokenUseCase,
    shgardiAuthenticate: ShgardiAuthenticate,
    app: App,
    val apiServices: ApiServices
) : BaseRepository(
    refreshTokenUseCase,
    shgardiAuthenticate,
    app
) {

    var response: GuaranteeConfigurationResponse? = null
    var premiumShiftsList: List<PremiumShiftUIState>? = emptyList()

    suspend fun getGovernment(): Resource<GetGovernmentResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getGovernmentsAsync()
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getCities(governmentId: Int): Resource<GetCityResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getCitiesAsync(governmentId)
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getZones(cityId: Int): Resource<GetZonesResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getZonesAsync(cityId)
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getGetGuaranteeShifts(zoneId: Int): Resource<GetGuaranteeShiftResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getGuaranteeShiftsAsync(zoneId)
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun applyGetGuaranteeShifts(body: ApplyShiftBody): Resource<ApplyShiftResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.applyGuaranteeShiftsAsync(body)
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun calculateShiftPrice(body: CalculateShiftBody): Resource<CalculateShiftResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.calculateShiftPriceAsync(body)
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getGuaranteeConfiguration(): Resource<GuaranteeConfigurationResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getGuaranteeConfiguration()
            }.addOnSuccess {
                response = it
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getPremiumShifts(): Resource<GetPremiumShiftsResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getPremiumShiftsAsync()
            }.addOnSuccess {
                premiumShiftsList = it?.response?.map { shift ->
                    shift.toUIState()
                }
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getZoneDetails(): Resource<GetZoneDetailsResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getZoneDetailsAsync()
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getRunningShift(): Resource<GetRunningShiftResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getRunningShiftAsync()
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getActiveShifts(): Resource<GetActiveShiftResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getActiveShiftsAsync()
            }.addOnSuccess {
//                if(it?.response?.isNullOrEmpty() == true)
//                    it.setDummyData()
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getShiftDetails(id: Int?): Resource<ShiftDetailsResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getShiftDetails(id)
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getShiftDetailsForDate(request: ShiftDetailsForDateRequest): Resource<GetShiftDetailsForDateResponse> {
        return suspendCoroutine { continuation ->
            val map = HashMap<String, Any>()
            request.shiftId?.let { map["shiftId"] = it }
            request.date?.let { map["date"] = it.split("T").first() }
            DataLayerFactory.withDeferred {
                apiServices.getShiftDetailsForDateAsync(map)
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }
}