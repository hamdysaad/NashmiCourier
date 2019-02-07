package com.mnasat.nashmi.courier.utilis;

import android.os.Build;

public class VersionUtils {

    public static boolean isMarshmallowAndLater(){
        return  (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M);
    }

    public static boolean isNougatAndLater(){
        return  (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N);
    }
}
