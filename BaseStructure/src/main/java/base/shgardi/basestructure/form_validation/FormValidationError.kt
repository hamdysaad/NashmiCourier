package base.shgardi.basestructure.form_validation

import base.shgardi.basestructure.interfaces.IRule

class FormValidationError(val messages  : List<IRule<*>?>, val  formControlResID : Int)