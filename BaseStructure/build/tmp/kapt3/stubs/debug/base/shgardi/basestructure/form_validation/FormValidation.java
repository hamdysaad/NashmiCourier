package base.shgardi.basestructure.form_validation;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\b\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J9\u0010\t\u001a\u00020\u0000\"\u0004\b\u0000\u0010\n2\u0006\u0010\u000b\u001a\u0002H\n2\u0006\u0010\f\u001a\u00020\r2\u0016\b\u0002\u0010\u000e\u001a\u0010\u0012\n\u0012\b\u0012\u0004\u0012\u0002H\n0\u0010\u0018\u00010\u000f\u00a2\u0006\u0002\u0010\u0011J<\u0010\u0012\u001a\"\u0012\f\u0012\n\u0012\u0004\u0012\u0002H\n\u0018\u00010\u00100\u0004j\u0010\u0012\f\u0012\n\u0012\u0004\u0012\u0002H\n\u0018\u00010\u0010`\b\"\u0004\b\u0000\u0010\n2\f\u0010\u0013\u001a\b\u0012\u0004\u0012\u0002H\n0\u0005H\u0002J\u000e\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017R\u0018\u0010\u0003\u001a\f\u0012\b\u0012\u0006\u0012\u0002\b\u00030\u00050\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\"\u0010\u0006\u001a\u0016\u0012\u0006\u0012\u0004\u0018\u00010\u00070\u0004j\n\u0012\u0006\u0012\u0004\u0018\u00010\u0007`\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0018"}, d2 = {"Lbase/shgardi/basestructure/form_validation/FormValidation;", "", "()V", "fields", "Ljava/util/ArrayList;", "Lbase/shgardi/basestructure/form_validation/FormValidationField;", "validationFields", "Lbase/shgardi/basestructure/form_validation/FormValidationError;", "Lkotlin/collections/ArrayList;", "addField", "T", "value", "formControlResID", "", "rules", "", "Lbase/shgardi/basestructure/interfaces/IRule;", "(Ljava/lang/Object;ILjava/util/List;)Lbase/shgardi/basestructure/form_validation/FormValidation;", "isValid", "formModel", "validate", "", "validationHandler", "Lbase/shgardi/basestructure/form_validation/FormValidationHandler;", "BaseStructure_debug"})
public final class FormValidation {
    private final java.util.ArrayList<base.shgardi.basestructure.form_validation.FormValidationField<?>> fields = null;
    private final java.util.ArrayList<base.shgardi.basestructure.form_validation.FormValidationError> validationFields = null;
    
    @org.jetbrains.annotations.NotNull()
    public final <T extends java.lang.Object>base.shgardi.basestructure.form_validation.FormValidation addField(T value, int formControlResID, @org.jetbrains.annotations.Nullable()
    java.util.List<? extends base.shgardi.basestructure.interfaces.IRule<T>> rules) {
        return null;
    }
    
    public final void validate(@org.jetbrains.annotations.NotNull()
    base.shgardi.basestructure.form_validation.FormValidationHandler validationHandler) {
    }
    
    private final <T extends java.lang.Object>java.util.ArrayList<base.shgardi.basestructure.interfaces.IRule<T>> isValid(base.shgardi.basestructure.form_validation.FormValidationField<T> formModel) {
        return null;
    }
    
    public FormValidation() {
        super();
    }
}