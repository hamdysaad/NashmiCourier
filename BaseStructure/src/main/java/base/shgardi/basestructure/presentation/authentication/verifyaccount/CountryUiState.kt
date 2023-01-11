package base.shgardi.basestructure.presentation.authentication.verifyaccount

import androidx.annotation.DrawableRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.COUNTRY_CODE_EGYPT
import base.shgardi.basestructure.app_base.COUNTRY_CODE_SAUDI


data class CountryUiState(
    val maxPhoneNumberLength: Int,
    val countryCode: String,
    @DrawableRes val countryIcon: Int
) {

    companion object {
        fun createKSAObject() = CountryUiState(
            maxPhoneNumberLength = 9,
            countryCode = COUNTRY_CODE_SAUDI,
            countryIcon = R.drawable.ic_auth_ksa
        )

        fun createEGObject() = CountryUiState(
            maxPhoneNumberLength = 11,
            countryCode = COUNTRY_CODE_EGYPT,
            countryIcon = R.drawable.ic_auth_eg
        )

        fun createFromPhoneNumber(phoneNumber: String): CountryUiState {
            return when {
                phoneNumber.startsWith(COUNTRY_CODE_SAUDI) -> createKSAObject()
                phoneNumber.startsWith(COUNTRY_CODE_EGYPT) -> createEGObject()
                else -> throw Exception("Unknown country code exception")
            }
        }
    }
}
