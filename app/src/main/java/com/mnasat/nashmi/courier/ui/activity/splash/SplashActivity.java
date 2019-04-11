package com.mnasat.nashmi.courier.ui.activity.splash;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;

import com.appizona.yehiahd.fastsave.FastSave;
import com.crashlytics.android.Crashlytics;
import com.mnasat.nashmi.courier.R;
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity;
import com.mnasat.nashmi.courier.utilis.UIUtilsKt;
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity;
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity;

import io.fabric.sdk.android.Fabric;

import com.google.firebase.perf.FirebasePerformance;
import com.google.firebase.perf.metrics.Trace;

import org.json.JSONObject;
import org.jsoup.Jsoup;

import java.io.IOException;

import static com.mnasat.nashmi.courier.utilis.ConstantsKt.USER_ACCESS_TOKEN;

public class SplashActivity extends BaseActivity {

    Intent mainIntent;
    FrameLayout forceUpdateContainer;
    Button btnUpdate;
    int SPLASH_DISPLAY_LENGTH = 2500;
    ForceUpdateAsync mTask;
    String currentVersion, latestVersion;
    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        Fabric.with(this, new Crashlytics());




        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        UIUtilsKt.enableFullScreen(this);
        setContentView(R.layout.activity_splash);

        forceUpdateContainer = findViewById(R.id.forceUpdateContainer);
        btnUpdate = findViewById(R.id.btnUpdate);
        Trace myTrace = FirebasePerformance.getInstance().newTrace("test_trace");
        myTrace.start();

//        forceUpdateContainer.setVisibility(View.VISIBLE);

        getCurrentVersion();
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName())));
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (mTask != null && mTask.getStatus() != AsyncTask.Status.FINISHED)
            mTask.cancel(true);
        super.onDestroy();
        UIUtilsKt.disableFullScreen(this);

    }



    private void launchActivity(){
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "") != null && FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").length() > 0) {
                    mainIntent = new Intent(SplashActivity.this, MainActivity.class);

                } else {
                    mainIntent = new Intent(SplashActivity.this, LoginActivity.class);
                }
                SplashActivity.this.startActivity(mainIntent);
                SplashActivity.this.finish();
            }
        }, SPLASH_DISPLAY_LENGTH);
    }


    private void getCurrentVersion(){
        PackageManager pm = this.getPackageManager();
        PackageInfo pInfo = null;

        try {
            pInfo =  pm.getPackageInfo(this.getPackageName(),0);

        } catch (PackageManager.NameNotFoundException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
        if (pInfo != null) {
            currentVersion = pInfo.versionName;
        }

        mTask = (ForceUpdateAsync) new ForceUpdateAsync(currentVersion,this).execute();


    }



    public class ForceUpdateAsync extends AsyncTask<String, String, JSONObject> {

        private String latestVersion;
        private String currentVersion;
        private Context context;
        public ForceUpdateAsync(String currentVersion, Context context){
            this.currentVersion = currentVersion;
            this.context = context;
        }

        @Override
        protected JSONObject doInBackground(String... params) {

            try {
                latestVersion = Jsoup.connect("https://play.google.com/store/apps/details?id="+context.getPackageName()+"&hl=en")
                        .timeout(30000)
                        .userAgent("Mozilla/5.0 (Windows; U; WindowsNT 5.1; en-US; rv1.8.1.6) Gecko/20070725 Firefox/2.0.0.6")
                        .referrer("http://www.google.com")
                        .get()
                        .select("div[itemprop=softwareVersion]")
                        .first()
                        .ownText();

            } catch (IOException e) {
                e.printStackTrace();
            }
            return new JSONObject();
        }

        @Override
        protected void onPostExecute(JSONObject jsonObject) {
            if(latestVersion!=null){
                if(!currentVersion.equalsIgnoreCase(latestVersion)){
                    if(!(context instanceof SplashActivity)) {
                        if(!((SplashActivity)context).isFinishing()){
                            forceUpdateContainer.setVisibility(View.VISIBLE);
                        }
                    }
                }else {
                    launchActivity();
                }
            }else {
                launchActivity();
            }
            super.onPostExecute(jsonObject);
        }

    }
}
