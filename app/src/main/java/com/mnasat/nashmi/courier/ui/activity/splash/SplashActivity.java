package com.mnasat.nashmi.courier.ui.activity.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import com.crashlytics.android.Crashlytics;
import com.mnasat.nashmi.courier.R;
import com.mnasat.nashmi.courier.utilis.UIUtilsKt;
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity;
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity;
import io.fabric.sdk.android.Fabric;
import com.google.firebase.perf.FirebasePerformance;
import com.google.firebase.perf.metrics.Trace;

public class SplashActivity extends BaseActivity {


    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        Fabric.with(this, new Crashlytics());

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        UIUtilsKt.enableFullScreen(this);
        setContentView(R.layout.activity_splash);

        Trace myTrace = FirebasePerformance.getInstance().newTrace("test_trace");
        myTrace.start();


        /* New Handler to start the Menu-Activity
         * and close this Splash-Screen after some seconds.*/
        /* Duration of wait */
        int SPLASH_DISPLAY_LENGTH = 2500;
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                /* Create an Intent that will start the Menu-Activity. */
                Intent mainIntent = new Intent(SplashActivity.this, LoginActivity.class);
                SplashActivity.this.startActivity(mainIntent);
                SplashActivity.this.finish();
            }
        }, SPLASH_DISPLAY_LENGTH);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        UIUtilsKt.disableFullScreen(this);

    }
}
