package com.mnasat.nashmi.courier.utilis;

import android.text.TextUtils;

import java.util.List;


public class ValidationUtils {

    public static boolean isValidEmail(String email) {
        return email != null && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isEmpty(String field) {
        if (field != null) {
            return TextUtils.isEmpty(field.trim());
        } else {
            return true;
        }

    }

    public static boolean isEmptyList(List<?> list) {
        if (list == null || list.size() < 1)
            return true;
        else
            return false;
    }


    public static boolean isValidPhone(String number) {
        return android.util.Patterns.PHONE.matcher(number).matches();
    }

    public static boolean isValidateNameField(String name) {
        //return lastName.matches( "[a-zA-z]+([ '-][a-zA-Z]+)*" );
        //return firstName.matches( "[A-Z][a-zA-Z]*" );
        return name.matches("[a-zA-Z]*") || name.matches("[\\u0600-\\u06FF]+");
    }

}
