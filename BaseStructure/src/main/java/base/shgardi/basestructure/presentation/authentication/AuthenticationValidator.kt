package base.shgardi.basestructure.presentation.authentication

import androidx.annotation.StringRes
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.COUNTRY_CODE_EGYPT
import base.shgardi.basestructure.app_base.COUNTRY_CODE_SAUDI

object AuthenticationValidator {

    const val egPhoneRegex = "^(00201|201|\\+201|01|1)([0125])([0-9]{8})\$"
    const val saPhoneRegex = "^(009665|9665|\\+9665|05|5)([503649187])([0-9]{7})\$"

    const val emailRegex = "^(\\w+)([\\-+.][\\w]+)*@(\\w[\\-\\w]*\\.){1,5}([A-Za-z]){2,6}\$"

    fun validateUserFullName(name: String): ValidationResult {
        if (name.isEmpty()) {
            return ValidationResult(isValid = false, R.string.name_is_required)
        }

        if (name.length !in 3..50){
            return ValidationResult(false, R.string.invalid_user_full_name)
        }

        if (!name.matches("^([a-zA-Zء-ي]+\\s?)*\$".toRegex())) {
            return ValidationResult(false, R.string.only_letters_allowed)
        }

        return ValidationResult(true)
    }


    fun validateEmail(email: String): ValidationResult {
        if (email.isEmpty()) {
            return ValidationResult(false, R.string.email_is_empty)
        } else if (!email.matches(Regex(emailRegex))) {
            return ValidationResult(false, R.string.enter_valid_mail)
        }
        return ValidationResult(true)
    }

    fun validatePassword(pass: String): ValidationResult{
        if (pass.isEmpty()){
            return ValidationResult(false,R.string.create_password_password_validation)
        }

        if (pass.length < 6){
            return ValidationResult(false,R.string.minimum_length_should_be_6)
        }

        return ValidationResult(true)
    }


    fun validateNationalId(nationalId: String): ValidationResult {
        if (nationalId.isEmpty()) {
            return ValidationResult(false, R.string.please_enter_valid_id)
        }

        //TODO this may need to be changed if we change the country
        if (nationalId.length != 10) {
            return ValidationResult(false, R.string.national_id_10)
        }

        if (nationalId.first() !in listOf('1', '2')) {
            return ValidationResult(false, R.string.id_should_start_with_1_2)
        }
        return ValidationResult(true)
    }

    fun validatePhoneNumber(countryCode: String, phoneNumber: String): Pair<ValidationResult,String> {
        return if (phoneNumber.isEmpty())
            ValidationResult(isValid = false,R.string.please_enter_a_valid_phone_number) to phoneNumber
        else
            when (countryCode) {
                COUNTRY_CODE_EGYPT -> {
                    validateEgyptianPhoneNumber(phoneNumber)
                }
                COUNTRY_CODE_SAUDI -> {
                    validateSaudiPhoneNumber(phoneNumber)
                }
                else -> throw Exception("Invalid country code")
            }
    }

    private fun validateEgyptianPhoneNumber(phoneNumber: String): Pair<ValidationResult,String> {

        val number =
            COUNTRY_CODE_EGYPT + if (phoneNumber.length == 11 && phoneNumber.first() == '0')
                phoneNumber.substring(1)
            else phoneNumber

        return if (number.matches(Regex(egPhoneRegex))) ValidationResult(isValid = true) to number
        else ValidationResult(isValid = false, R.string.incorrect_phone_number) to number
    }

    private fun validateSaudiPhoneNumber(phoneNumber: String): Pair<ValidationResult,String>  {

        val number = COUNTRY_CODE_SAUDI + phoneNumber

        return if (number.matches(Regex(saPhoneRegex))) ValidationResult(isValid = true) to number
        else ValidationResult(isValid = false, R.string.incorrect_phone_number) to number
    }

}


data class ValidationResult(
    val isValid: Boolean,
    @StringRes val errorResId: Int? = null
) {
    fun isNotValid() = !isValid
}