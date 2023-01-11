package base.shgardi.basestructure.form_validation


interface FormValidationHandler {

    fun onSuccess()
    fun onFailure(fields: ArrayList<FormValidationError?>)
}