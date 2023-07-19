package com.shgardi.courier.talqa.domain

import android.location.Location
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import com.shgardi.network.NetworkResource
import com.shgardi.polygons.PolygonsLatLng
import com.shgardi.polygons.usecases.CheckLocationOutSidePolygonUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TalqaRunningShiftHandler @Inject constructor(
    private val isTalqaUseCase: CheckIsTalqaUseCase,
    private val talqaRunningShiftUseCase: GetTalqaRunningShiftUseCase,
    private val checkLocationOutSidePolygonUseCase: CheckLocationOutSidePolygonUseCase
) {

    private val _talqaRunningShiftState = MutableStateFlow<TalqaRunningShiftResponse?>(null)
    val talqaRunningShiftState = _talqaRunningShiftState.asStateFlow()

    private val _inZone = MutableStateFlow<NetworkResource<Boolean>>(NetworkResource.loading())
    val inZone = _inZone.asStateFlow()


    init {
        init()
    }

    fun init() {
        CoroutineScope(Dispatchers.IO).launch {
            if (isTalqa()) {
                loadTalqaRunningShift()
            }
        }
    }

    suspend fun isTalqa() = isTalqaUseCase.invoke()

    fun loadTalqaRunningShift() {
        CoroutineScope(Dispatchers.IO).launch {
            _talqaRunningShiftState.value = talqaRunningShiftUseCase.invoke()
        }
    }

    fun onNewLocation(location: Location) {
        if (_talqaRunningShiftState.value == null) return
        _talqaRunningShiftState.value?.response?.polygonReversed?.let { list ->
            val polygonList = list.map {
                PolygonsLatLng(it[0], it[1])
            }
            _inZone.value = NetworkResource.success(
                checkLocationOutSidePolygonUseCase.isLocationInArea(
                    location.latitude,
                    location.longitude,
                    polygonList
                )
            )
        }
    }
}