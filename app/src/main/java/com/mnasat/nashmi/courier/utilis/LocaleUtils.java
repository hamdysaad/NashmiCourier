package com.mnasat.nashmi.courier.utilis;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.preference.PreferenceManager;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatDelegate;

import java.util.Locale;

import base.shgardi.basestructure.localization.LocaleHelper;

/**
 * This class is used to change your application locale and persist this change for the next time
 * that your app is going to be used.
 * <p/>
 * You can also change the locale of your application on the fly by using the setLocale method.
 * <p/>
 * Created by gunhansancar on 07/10/15.
 */
public class LocaleUtils {

    public static String ARABIC_LANG_CODE = "ar";
    public static String ENGLISH_LANG_CODE = "en";

    public static Context setLocale(Context context, String language) {
        return LocaleHelper.setLocale(context , language , AppCompatDelegate.getDefaultNightMode());
    }



}