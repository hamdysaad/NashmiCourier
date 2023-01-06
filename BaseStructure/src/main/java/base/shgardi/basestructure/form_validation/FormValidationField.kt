package base.shgardi.basestructure.form_validation

import base.shgardi.basestructure.interfaces.IRule


class FormValidationField<T> (val value  : T, val  formControlResID : Int, val rules : List<IRule<T>> ? = null)