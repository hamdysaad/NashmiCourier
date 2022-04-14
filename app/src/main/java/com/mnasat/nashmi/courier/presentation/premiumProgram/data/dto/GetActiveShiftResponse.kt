package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name

data class GetActiveShiftResponse(
    @SerializedName("response")
    var response: List<RunningShift>? = emptyList()
) : AppBaseResponse() {
    fun setDummyData() {

        response = listOf(
            RunningShift(
                timeFrom = "5:00 PM" ,
                timeTo = "6:06 PM" ,
                shfitHour = 3,
                percentageAcceptedOrder = 40.0,
                city = Name("الباحة" ,"Al Baha" ),
                governorate = Name("الباحة" ,"Al Baha" ),
                zone = Name("الباحة" ,"Al Baha" ),
                totalOrder = 5,
                isRunning = true,
                zoneId = 3,
                totalAcceptedOrder = 3,
                currentRunningDay = 2,
                guaranteeDays = 2,
                guaranteeAmount = 50.0,

            )
        )


       /* {
            "timeFrom": "17:00",
            "timeTo": "21:59",
            "rejectDescription": null,
            "driverStatus": 3,
            "mapImage": "ZoneMapImage\/83b197d6-1068-4b23-b8c4-8
            "amount": 100,
            "rejectName": null,
            "city": {
            "ar": "الباحة ",
            "en": "Al Baha"
        },
            "governorate": {
            "ar": "الباحة",
            "en": "Al Baha‎‎"
        },
            "zone": {
            "ar": "الباحة",
            "en": "Al Baha"
        },
            "zoneId": 31,
            "createdAt": "2022-04-11T15:03:05.269939",
            "startDate": null,
            "endDate": null,
            "numberOfDay": 7,
            "codeDriverShift": "220411180305CNBAKE",
            "id": 1076
        },*/
    }
}