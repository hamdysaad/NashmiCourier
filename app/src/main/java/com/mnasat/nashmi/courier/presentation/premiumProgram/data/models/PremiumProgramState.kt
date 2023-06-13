package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.drawable.Drawable
import android.view.View
import androidx.core.content.ContextCompat
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.repo.to12Hour

class PremiumProgramState {
    var government: BaseRegion? = null
    var city: BaseRegion? = null
    var zone: Zone? = null
    var guaranteeShifts: List<GuaranteeShift> = emptyList()
    var fromShift: GuaranteeShift? = null
    var toShift: GuaranteeShift? = null
    var amount: Double = 0.0
    var numberOfDays: String = ""

    fun getGovernmentName(context: Context): String {
        return government?.name?.getLocalizedName() ?: context.getString(R.string.government)
    }

    fun getCityName(context: Context): String {
        return city?.name?.getLocalizedName() ?: context.getString(R.string.city)
    }

    fun getFromShiftTitle(context: Context): String {
        return fromShift?.timeFrom?.to12Hour() ?: context.getString(R.string.from)
    }

    fun getToShiftTitle(context: Context): String {
        return toShift?.timeTo?.to12Hour() ?: context.getString(R.string.to)
    }

    fun getZoneName(context: Context): String {
        return zone?.name?.getLocalizedName() ?: context.getString(R.string.zone)
    }

    fun getGovernmentColor(context: Context) = getColor(context, government != null)

    fun getCityColor(context: Context) = getColor(context, city != null)

    fun getZoneColor(context: Context) = getColor(context, zone != null)

    fun getFromColor(context: Context) = getColor(context, fromShift != null)

    fun getToColor(context: Context) = getColor(context, toShift != null)

    private fun getColor(context: Context, isSelected: Boolean) =
        ContextCompat.getColor(context, if (isSelected) R.color.black else R.color.manatee)

    fun canApply(): Boolean {
        return toShift != null
    }

    private fun getGuaranteedAmount(): Double {
        if (toShift == null) return 0.0

        return amount
        // return getAmountCalculatedLocal()
    }

    private fun getAmountCalculatedLocal(): Double {
        return getSelectedShifts().sumOf { it.price }
    }

    fun getGuaranteedAmountStr(context: Context): String {
        return getGuaranteedAmount().toString().plus(" ")
            .plus(context.getString(R.string.currency_unit))
    }

    fun getNumberOfDaysTxt(context: Context): String {
        return String.format(
            context.getString(R.string.number_of_days_info),
            numberOfDays
        )
    }

    private fun hasGuaranteedAmount() = getGuaranteedAmount() > 0

    fun getGuaranteedAmountBG(context: Context): Drawable? {
        return context.resources?.let {
            VectorDrawableCompat.create(
                it,
                if (hasGuaranteedAmount()) R.drawable.bg_sharmork_10 else R.drawable.bg_manatee_10,
                null
            )
        }
    }

    fun getApplyBtnBG(context: Context): Drawable? {
        return context.resources?.let {
            VectorDrawableCompat.create(
                it,
                if (canApply()) R.drawable.bg_outrageous_orange_10 else R.drawable.bg_manatee_10,
                null
            )
        }
    }

    fun clearShiftTo() {
        toShift = null
    }

    fun clearShiftFrom() {
        clearShiftTo()
        fromShift = null
    }

    fun clearZone() {
        clearShiftFrom()
        zone = null
    }

    fun clearCity() {
        city = null
        clearZone()
    }

    fun getStaticMapImgVisibility(): Int {
        return if (zone == null) View.GONE else View.VISIBLE
    }

    private fun getStarts() = guaranteeShifts.map { it.timeFrom }

    private fun getEnds() = guaranteeShifts.map { it.timeTo }

    fun getAvailableStarts(): List<String> {
        val startIndex = 0
        val endIndex = getStarts().size.minus(zone?.minHours ?: 0) + 1
        return getStarts().subList(validateIndex(startIndex), validateIndex(endIndex))
    }

    fun getAvailableEnds(): List<String> {
        val startIndex = getEnds().indexOf(fromShift?.timeTo).plus(zone?.minHours ?: 0) - 1
        val endIndex = startIndex.plus(zone?.maxHours ?: 0).minus(zone?.minHours ?: 0) + 1

        if (startIndex > endIndex)
            return emptyList()
        return getEnds().subList(validateIndex(startIndex), validateIndex(endIndex))
    }

    fun getSelectedShifts(): List<GuaranteeShift> {
        return guaranteeShifts.subList(
            guaranteeShifts.indexOf(fromShift),
            validateIndex(guaranteeShifts.indexOf(toShift) + 1)
        )
    }

    fun validateIndex(index: Int): Int {
        if (index > guaranteeShifts.size - 1)
            return guaranteeShifts.size
        if (index < 0)
            return 0
        return index
    }

}