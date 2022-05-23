package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.DayUiState
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.ShiftDetailsUiState

data class ShiftDetailsResponse(
    @SerializedName("response")
    val response: Response?,

    ) : AppBaseResponse()

data class Response(
    @SerializedName("amount")
    val amount: Double?,
    @SerializedName("city")
    val city: Name?,
    @SerializedName("createdAt")
    val createdAt: String?,
    @SerializedName("days")
    val days: List<Day?>?,
    @SerializedName("driverStatus")
    val driverStatus: Int?,
    @SerializedName("endDate")
    val endDate: String?,
    @SerializedName("governorate")
    val governorate: Name?,
    @SerializedName("id")
    val id: Int?,
    @SerializedName("mapImage")
    val mapImage: String?,
    @SerializedName("numberOfDay")
    val numberOfDay: Int?,
    @SerializedName("rejectDescription")
    val rejectDescription: String?,
    @SerializedName("rejectName")
    val rejectName: Name?,
    @SerializedName("startDate")
    val startDate: String?,
    @SerializedName("timeFrom")
    val timeFrom: String?,
    @SerializedName("timeTo")
    val timeTo: String?,
    @SerializedName("zone")
    val zone: Name?,
    @SerializedName("zoneId")
    val zoneId: Int?
)

data class Day(
    @SerializedName("day")
    val day: String?,
    @SerializedName("isActive")
    val isActive: Boolean?,
    @SerializedName("status")
    val status: Int?,
    @SerializedName("actualAmount")
    val actualAmount: Double?,
)

fun Response.map(): ShiftDetailsUiState {
    val model = ShiftDetailsUiState()
    model.amount = this.amount
    model.city = this.city
    model.createdAt = this.createdAt
    model.driverStatus = this.driverStatus
    model.shiftDays =
        this.days?.map {
            DayUiState(
                day = it?.day,
                isActive = it?.isActive,
                status = it?.status,
                actualAmount = it?.actualAmount
            )
        }
    model.endDate = this.endDate
    model.governorate = this.governorate
    model.id = this.id
    model.mapImage = this.mapImage
    model.numberOfDay = this.numberOfDay
    model.rejectDescription = this.rejectDescription
    model.rejectName = this.rejectName
    model.startDate = this.startDate
    model.timeFrom = this.timeFrom
    model.timeTo = this.timeTo
    model.zone = this.zone
    model.zoneId = this.zoneId
    return model
}