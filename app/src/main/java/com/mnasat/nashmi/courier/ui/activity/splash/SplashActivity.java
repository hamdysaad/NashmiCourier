package com.mnasat.nashmi.courier.ui.activity.splash;

import android.arch.lifecycle.Observer;
import android.arch.lifecycle.ViewModelProviders;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.constraint.ConstraintLayout;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.appizona.yehiahd.fastsave.FastSave;
import com.crashlytics.android.Crashlytics;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.dynamiclinks.DynamicLink;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.PendingDynamicLinkData;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.mnasat.nashmi.courier.R;

import com.mnasat.nashmi.courier.ui.activity.PendingActivity;
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity;
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity;
import com.mnasat.nashmi.courier.ui.activity.verification.VerificationActivity;
import com.mnasat.nashmi.courier.utilis.ConstantsKt;
import com.mnasat.nashmi.courier.utilis.NetworkingUtils;
import com.mnasat.nashmi.courier.utilis.UIUtilsKt;
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity;
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity;
import io.fabric.sdk.android.Fabric;
import com.google.firebase.perf.FirebasePerformance;
import com.google.firebase.perf.metrics.Trace;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import java.io.IOException;

import static com.mnasat.nashmi.courier.utilis.ConstantsKt.IS_MOBILE_VERIFIED;
import static com.mnasat.nashmi.courier.utilis.ConstantsKt.USER_ACCESS_TOKEN;
import static com.mnasat.nashmi.courier.utilis.FirebaseUtilsKt.logEvent;
import static com.mnasat.nashmi.courier.utilis.FirebaseUtilsKt.logView;
import static com.mnasat.nashmi.courier.utilis.ToastUtilsKt.showErrorToast;
import static com.mnasat.nashmi.courier.utilis.UIUtilsKt.restartApp;

public class SplashActivity extends BaseActivity {

    private static final String TAG = SplashActivity.class.getSimpleName();
    Intent mainIntent;
    FrameLayout forceUpdateContainer;
    Button btnUpdate;
    Button btnRetry;
    int SPLASH_DISPLAY_LENGTH = 2500;
    ForceUpdateAsync mTask;
    String currentVersion;
    SplashActivityViewModel viewModel;
    FrameLayout noInternetLayoutContainer;
    ImageView ivSplashImage;


    private FirebaseAnalytics mFirebaseAnalytics;
    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        Fabric.with(this, new Crashlytics());
        UIUtilsKt.enableFullScreen(this);
        setContentView(R.layout.activity_splash);


        forceUpdateContainer = findViewById(R.id.forceUpdateContainer);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnRetry = findViewById(R.id.btnRetry);
        ivSplashImage = findViewById(R.id.ivSplashImage);
        noInternetLayoutContainer = findViewById(R.id.noInternetLayoutContainer);
        Trace myTrace = FirebasePerformance.getInstance().newTrace("test_trace");
        myTrace.start();

        // Obtain the FirebaseAnalytics instance.
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        logEvent(mFirebaseAnalytics,this, "Analytic events",new Bundle());
        logView(mFirebaseAnalytics,this);



        btnRetry.setOnClickListener(v -> {
            if (NetworkingUtils.INSTANCE.isNetworkConnected()) {
               startActivity(new Intent(SplashActivity.this,SplashActivity.class));
               finish();
            }else {
                showErrorToast(this,getString(R.string.no_internet_connection));
            }
        });
        viewModel = ViewModelProviders.of(this).get(SplashActivityViewModel.class);
        getDeepLink();
        getCurrentVersion();
        btnUpdate.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName()))));

    }


    private void getDeepLink(){
        FirebaseDynamicLinks.getInstance()
                .getDynamicLink(getIntent())
                .addOnSuccessListener(this, pendingDynamicLinkData -> {
                    // Get deep link from result (may be null if no link is found)
                    Uri deepLink = null;
                    if (pendingDynamicLinkData != null) {
                        deepLink = pendingDynamicLinkData.getLink();
                        if (deepLink.getPath() != null && deepLink.getPath().length() >0){
                            startActivity(new Intent(SplashActivity.this,CompleteProfileActivity.class));
                        }
                    }



                })
                .addOnFailureListener(this, e ->
                        Log.w(TAG, "getDynamicLink:onFailure", e));
    }

    @Override
    protected void onDestroy() {
        if (mTask != null && mTask.getStatus() != AsyncTask.Status.FINISHED)
            mTask.cancel(true);
        super.onDestroy();
        UIUtilsKt.disableFullScreen(this);
    }

    private void observeDriverActivationState() {
        if (NetworkingUtils.INSTANCE.isNetworkConnected()) {
            viewModel.getDriverActivationState().observe(this, driverStatusResponse -> {
                if (driverStatusResponse != null) {

                    boolean isCompleted;

                    boolean isActivated = driverStatusResponse.getResponse().isActivated();
                    boolean isSuspended = driverStatusResponse.getResponse().isSuspended();
                    String userAccessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "");

                    if (userAccessToken.length() > 0) {

                        if (!FastSave.getInstance().getString(IS_MOBILE_VERIFIED, "").equals("true")){
                            new Handler().postDelayed(() -> {
                                startActivity(new Intent(SplashActivity.this, VerificationActivity.class));
                                finish();
                            }, 3000);
                        }else {

                            isCompleted = FastSave.getInstance().getBoolean(ConstantsKt.IS_PROFILE_COMPLETED, false);

                            if (!isCompleted) {
                                new Handler().postDelayed(() -> {
                                    startActivity(new Intent(SplashActivity.this, CompleteProfileActivity.class));
                                    finish();
                                }, 3000);
                            } else if (isActivated && !isSuspended) {
                                launchActivity();
                            } else if (!isActivated) {
                                startActivity(new Intent(SplashActivity.this, PendingActivity.class));
                                finish();
                            } else if (isSuspended) {
                                new Handler().postDelayed(() -> {
                                    startActivity(new Intent(SplashActivity.this, PendingActivity.class)
                                            .putExtra(ConstantsKt.getIS_SUSPENDED(), "1"));
                                    finish();
                                }, 3000);

                            }
                        }
                    } else {
                        new Handler().postDelayed(() ->
                                restartApp(getApplication()), 2500);
                    }

                } else {
                    new Handler().postDelayed(() ->
                            restartApp(getApplication()), 2500);
                }
            });

            viewModel.getStatusCode().observe(this, integer -> {
                if (integer != null && (integer.equals(401) || integer.equals(500))) {
                    new Handler().postDelayed(() -> {
                        startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                        finish();

                    }, 2500);
                }
            });

        } else {
            showErrorToast(this, getString(R.string.no_internet_connection));
            ivSplashImage.setVisibility(View.GONE);
            noInternetLayoutContainer.setVisibility(View.VISIBLE);
        }
    }

    //customize this intent
    private void launchActivity() {
        new Handler().postDelayed(() -> {
            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "") != null && FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").length() > 0) {
                mainIntent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                mainIntent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(mainIntent);
            finish();
        }, SPLASH_DISPLAY_LENGTH);
    }


    private void getCurrentVersion() {
        PackageManager pm = this.getPackageManager();
        PackageInfo pInfo = null;
        try {
            pInfo = pm.getPackageInfo(this.getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e1) {
            e1.printStackTrace();
        }
        if (pInfo != null) {
            currentVersion = pInfo.versionName;
        }
        mTask = (ForceUpdateAsync) new ForceUpdateAsync(currentVersion, this).execute();
    }


    public class ForceUpdateAsync extends AsyncTask<String, String, JSONObject> {

        private String latestVersion;
        private String currentVersion;
        private Context context;

        public ForceUpdateAsync(String currentVersion, Context context) {
            this.currentVersion = currentVersion;
            this.context = context;
        }

        @Override
        protected JSONObject doInBackground(String... params) {

            try {
                latestVersion = Jsoup.connect("https://play.google.com/store/apps/details?id=" + context.getPackageName() + "&hl=en")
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
            if (latestVersion != null) {
                if (!currentVersion.equalsIgnoreCase(latestVersion)) {
                    if (!(context instanceof SplashActivity)) {
                        if (!((SplashActivity) context).isFinishing()) {
                            forceUpdateContainer.setVisibility(View.VISIBLE);
                        }
                    }
                } else {
                    checkValidation();
                }
            } else {
                checkValidation();
            }
            super.onPostExecute(jsonObject);
        }

    }

    private void checkValidation() {
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").length() > 0)
            observeDriverActivationState();
        else {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        }
    }
}
