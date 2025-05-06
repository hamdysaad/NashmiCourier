package com.mnasat.nashmi.courier.presentation.courierprofile

import android.content.Context
import android.view.View
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import base.coreresource.BaseColors
import com.mnasat.nashmi.courier.R

//May be in the future when we refactor the courier profile fragment, we will add more to this ui state
data class CourierProfileUiState(
    val isLoading: Boolean = false,
    val user: UserUiState = UserUiState(),
    val area: CityAreaUiState = CityAreaUiState(),
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val errorId: Int = R.string.anErrorOccured
) {

    data class UserUiState(
        val name: String = "",
        val phoneNumber: String = "",
        val profilePictureUrl: String? = null,
        val vehiclePictureUrl: String? = null,
        val email: String = "",
        val nationalId: String = "",
        val licenceNumber: String = "",
        val gender: String = "",
        val isEmailConfirmed: Boolean = true,
        val vehicleTypeId:Int?=null
    ) {

        val warningVisibility: Int
            get() = if (isEmailConfirmed) View.GONE else View.VISIBLE

        val vehicleRegistrationWarning: Int
            get()= if (vehicleTypeId==0) View.VISIBLE else View.GONE

        val emailIcon: Int
            @DrawableRes get() = if (isEmailConfirmed) R.drawable.ic_success else R.drawable.ic_claim_error

        val emailIconTint: Int
            @ColorRes get() = if (isEmailConfirmed) BaseColors.colorLimeGreen else BaseColors.colorMostlyPureOrange

        fun getTranslatedGender(context: Context): String? {
            return when {
                gender.isEmpty() -> null
                gender.lowercase().equals("male", true) -> context.getString(R.string.male)
                else -> context.getString(R.string.female)
            }
        }

    }


    data class CityAreaUiState(
        val city: String = "",
        val area: String = ""
    )


    companion object {
        fun createErrorStateWithCurrentDataIfExists(
            uiState: CourierProfileUiState,
            errorMessage: String?
        ): CourierProfileUiState {
            return uiState.copy(
                isLoading = false,
                isError = true,
                errorMessage = errorMessage
            )
        }
    }
}

