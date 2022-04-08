package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import android.os.Build
import androidx.annotation.RequiresApi
import com.google.gson.Gson
import com.mnasat.nashmi.courier.presentation.issueinvoice.AttachInvoiceModel
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class ShiftDetailsForDateRequest(
    val shiftId: Int? = 215,
    val date: String? = "2020-10-20",
    val dayName: String? = "Day2"
) {

    fun getDateName(): String {
        return DateUtils.getDateName(date)
    }

    override fun toString(): String {
        return Gson().toJson(this)
    }

    companion object {

        fun toModel(string: String?): ShiftDetailsForDateRequest? {

            return try {
                Gson().fromJson(string, ShiftDetailsForDateRequest::class.java)
            } catch (ex: Exception) {
                ex.printStackTrace()
                null
            }
        }
    }
}
