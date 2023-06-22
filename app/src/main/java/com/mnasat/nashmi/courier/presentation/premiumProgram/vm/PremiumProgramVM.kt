package com.mnasat.nashmi.courier.presentation.premiumProgram.vm

import android.os.CountDownTimer
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ApplyShiftBody
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.CalculateShiftBody
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ShiftDetailsForDateRequest
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.map
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DriverShiftSort
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DriverShiftStatus
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.City
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.DayShiftDetails
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Government
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShiftUIState
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.ShiftDetailsUiState
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Zone
import com.mnasat.nashmi.courier.presentation.premiumProgram.repo.PremiumProgramRepo
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.premiumProgram.repo.toPremiumProgressUiState
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import com.shgardi.network.DataLayerError
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class PremiumProgramVM @Inject constructor(
    val repo: PremiumProgramRepo,
    private val runningShiftSingle: RunningShiftSingle
) : ViewModel() {

    val guaranteesConfigs = MutableLiveData<List<String>>()
    val errorMsgLD = MutableLiveData<DataLayerError?>()
    val emptyShiftsLD = MutableLiveData<Boolean>()
    private val _timerFlow = MutableLiveData<String?>(null)
    val timerValue = _timerFlow
    private val _premiumProgressVisible = MutableLiveData(false)
    val premiumProgressVisible = _premiumProgressVisible

    var timer: CountDownTimer? = null

    fun getGovernment(callback: (List<Government>) -> Unit) {
        viewModelScope.launch {
            val res = repo.getGovernment()
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data?.response ?: emptyList())
                }

                Status.ERROR, Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun getCities(governmentId: Int, callback: (List<City>) -> Unit) {
        viewModelScope.launch {
            val res = repo.getCities(governmentId)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data?.response ?: emptyList())
                }

                Status.ERROR, Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun getZones(cityId: Int, callback: (List<Zone>) -> Unit) {
        viewModelScope.launch {
            val res = repo.getZones(cityId)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data?.response ?: emptyList())
                }

                Status.ERROR, Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun getGetGuaranteeShifts(zoneId: Int?, callback: (List<GuaranteeShift>) -> Unit) {
        zoneId ?: return
        viewModelScope.launch {
            val res = repo.getGetGuaranteeShifts(zoneId)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data?.response ?: emptyList())
                }

                Status.ERROR, Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun applyGuaranteeShifts(body: ApplyShiftBody?, callback: (Boolean) -> Unit) {
        body ?: return
        viewModelScope.launch {
            val res = repo.applyGetGuaranteeShifts(body)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(true)
                }

                Status.ERROR -> {
                    errorMsgLD.postValue(res.dataLayerError)
                }

                Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun calculateShiftPrice(body: CalculateShiftBody?, callback: (Double) -> Unit) {
        body ?: return
        viewModelScope.launch {
            val res = repo.calculateShiftPrice(body)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data?.response ?: 0.0)
                }

                Status.ERROR -> {
                    errorMsgLD.postValue(res.dataLayerError)
                }

                Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun getPremiumShifts(callback: (List<PremiumShift>) -> Unit) {
        viewModelScope.launch {
            val res = repo.getPremiumShifts()
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data?.response ?: emptyList())
                }

                Status.ERROR -> {
                    errorMsgLD.postValue(res.dataLayerError)
                }

                Status.EMPTY -> {
                    emptyShiftsLD.postValue(true)
                }

                Status.LOADING -> {
                }
            }
        }
    }

    fun getShiftDetailsForDate(
        request: ShiftDetailsForDateRequest,
        callback: (DayShiftDetails) -> Unit
    ) {
        viewModelScope.launch {
            val res = repo.getShiftDetailsForDate(request)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data?.response ?: DayShiftDetails())
                    // callback.invoke(DayShiftDetails())
                }

                Status.ERROR -> {
                    errorMsgLD.postValue(res.dataLayerError)
                }

                Status.EMPTY -> {
                }

                Status.LOADING -> {
                }
            }
        }
    }

    fun getZoneDetails() {
        viewModelScope.launch {
            val res = repo.getZoneDetails()
            when (res.status) {
                Status.SUCCESS -> {
                    res.data?.response?.let {
                        runningShiftSingle.polygonLD.postValue(it.firstOrNull()?.polygon)
                    }
                }

                Status.ERROR, Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun refreshGetZoneDetails() {
        CoroutineScope(Dispatchers.Default).launch {
            val res = repo.getZoneDetails()
            when (res.status) {
                Status.SUCCESS -> {
                    res.data?.response?.let {
                        runningShiftSingle.polygonLD.postValue(it.firstOrNull()?.polygon)
                    }
                }

                Status.ERROR, Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun getGuaranteeConfiguration(callback: (NetworkResource<Any>) -> Unit) {
        viewModelScope.launch {
            callback.invoke(repo.getGuaranteeConfiguration())
        }
    }

    @Synchronized
    fun getActiveShift(callback: (List<RunningShift>) -> Unit) {
        viewModelScope.launch {
            val res = repo.getActiveShifts()
            when (res.status) {
                Status.SUCCESS -> {
                    if (res.data?.response != null) {
                        premiumProgressVisible.value = true
                        res.data?.response?.let {
                            callback.invoke(it)
                        }
                    } else {
                        premiumProgressVisible.value = false
                    }
                }

                Status.ERROR -> {
                    errorMsgLD.postValue(res.dataLayerError)
                    callback.invoke(emptyList())
                    premiumProgressVisible.value = false
                }

                Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun getShiftDetails(id: Int?, callback: (ShiftDetailsUiState?) -> Unit) {
        viewModelScope.launch {
            val res = repo.getShiftDetails(id)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data?.response?.map())
                }

                Status.ERROR -> {
                    errorMsgLD.postValue(res.dataLayerError)
                }

                Status.EMPTY -> {
                    emptyShiftsLD.postValue(true)
                }

                Status.LOADING -> {
                }
            }
        }
    }

    fun filterAllShifts(status: Int?): List<PremiumShiftUIState>? {
        status ?: return getAllShifts()

        if (status == DriverShiftSort.NEWEST.type)
            return getAllShifts()?.sortedByDescending { it.createdAt }

        if (status == DriverShiftSort.OLDEST.type)
            return getAllShifts()?.sortedBy { it.createdAt }

        return getAllShifts()?.filter { status == it.driverStatus }
    }

    fun getAllShifts() = repo.premiumShiftsList?.sortedByDescending { it.createdAt }

    fun isEnableAddBtn(): Boolean {
        return getAllShifts()?.any {
            it.driverStatus in listOf(
                DriverShiftStatus.Pending.type,
                DriverShiftStatus.Approved.type,
                DriverShiftStatus.Blocked.type
            )
        }?.not() ?: true
    }

    fun calcShiftProgressTimer(end: String?) {
        end ?: return
        val timeTo = DateUtils.parseDateTime(end, DateUtils.SERVER_FORMAT)
        val timeFrom = Date().time
        timer?.cancel()
        timer = object :
            CountDownTimer((timeTo - timeFrom) + (60 * 1000), 1000) {
            override fun onTick(p0: Long) {
                val millis: Long = p0
                val hms = String.format(
                    Locale.ENGLISH,
                    "%02d:%02d:%02d",
                    (TimeUnit.MILLISECONDS.toHours(millis) - TimeUnit.DAYS.toHours(
                        TimeUnit.MILLISECONDS.toDays(
                            millis
                        )
                    )),
                    (TimeUnit.MILLISECONDS.toMinutes(millis) -
                            TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(millis))),
                    (TimeUnit.MILLISECONDS.toSeconds(millis) - TimeUnit.MINUTES.toSeconds(
                        TimeUnit.MILLISECONDS.toMinutes(millis)
                    ))
                )

                //println("PremiumTimerText : $hms")
                //println("PremiumTimerDigits : $millis")
                _timerFlow.value = hms

                if (hms == "00:00:00") {
                    cancel()
                    runningShiftSingle.refreshActiveShifts()
                    //println("PremiumTimer Time up")
                }
            }

            override fun onFinish() {
                _timerFlow.value = "Done"
                runningShiftSingle.onShiftFinished()
            }
        }
        timer?.start()
    }
}