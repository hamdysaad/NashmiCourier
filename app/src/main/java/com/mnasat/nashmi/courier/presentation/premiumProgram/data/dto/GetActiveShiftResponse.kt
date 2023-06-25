package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name
import com.shgardi.network.AppBaseResponse

data class GetActiveShiftResponse(
    @SerializedName("response")
    var response: List<RunningShift>? = emptyList()
) : AppBaseResponse(){

    fun setDummyData() {
        response = listOf(
            RunningShift(
                timeFrom = "08:05 PM" ,
                timeTo = "08:10 PM" ,
                shfitHour = 3,
                percentageAcceptedOrder = 40.0,
                city = Name("الباحة" ,"Al Baha" ),
                governorate = Name("الباحة" ,"Al Baha" ),
                zone = Name("الباحة" ,"Al Baha" ),
                totalOrder = 5,
                isRunning = false,
                zoneId = 3,
                totalAcceptedOrder = 3,
                currentRunningDay = 2,
                guaranteeDays = 2,
                guaranteeAmount = 50.0,
                timeDateFrom = "2023-06-25T20:25:00",
                timeDateTo = "2023-06-25T20:30:00"
                ),

//            RunningShift(
//                timeFrom = "06:49 PM" ,
//                timeTo = "6:55 PM" ,
//                shfitHour = 3,
//                percentageAcceptedOrder = 40.0,
//                city = Name("الباحة" ,"Al Baha" ),
//                governorate = Name("الباحة" ,"Al Baha" ),
//                zone = Name("الباحة" ,"Al Baha" ),
//                totalOrder = 5,
//                isRunning = false,
//                zoneId = 3,
//                totalAcceptedOrder = 3,
//                currentRunningDay = 2,
//                guaranteeDays = 2,
//                guaranteeAmount = 50.0,
//                timeDateFrom = "",
//                timeDateTo = ""
//                )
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

/*
{
  "status": "Success",
  "message": "",
  "response": [
    {
      "shfitHour": 1,
      "timeFrom": "11:00 PM",
      "timeTo": "11:59 PM",
      "city": {
        "ar": "الباحة ",
        "en": "Al Baha"
      },
      "governorate": {
        "ar": "الباحة",
        "en": "Al Baha‎‎"
      },
      "zone": {
        "ar": "مصر ",
        "en": "Egypt"
      },
      "totalOrder": 0,
      "totalAcceptedOrder": 0,
      "percentageAcceptedOrder": 100.0,
      "zoneId": 188,
      "isRunning": false,
      "currentRunningDay": 1,
      "guaranteeDays": 1,
      "startDate": "2023-06-25T23:00:00",
      "endDate": "2023-06-25T23:59:00",
      "guaranteeAmount": 200.0,
      "codeDriverShift": "230625193808-N714",
      "timeDateFrom": "2023-06-25T23:00:00",
      "timeDateTo": "2023-06-25T23:59:00"
    }
  ]
} */