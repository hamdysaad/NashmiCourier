package base.shgardi.basestructure.base;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.util.Log;

import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

public class FusedLocation {

    private static final int MY_PERMISSIONS_REQUEST_LOCATION = 999;

    private static String tag = "FusedLocation";
    private final Activity activity;
    private final Context context;
    private Fragment fragment;


    private OnSuccessListener<Location> onSuccessListener;
    private FusedLocationProviderClient fusedLocationClient;

    public FusedLocation(Activity activity) {
        this.activity = activity;
        context = activity;
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity);
    }

    public FusedLocation(Fragment fragment) {
        this.activity = fragment.getActivity();
        this.fragment = fragment;
        this.context = fragment.getContext();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity);
    }

    @SuppressLint("LogNotTimber")
    public void getLocation(OnSuccessListener<Location> onSuccessListener) {

        Log.e(tag, "getLocation");

        this.onSuccessListener = onSuccessListener;

        if (activity == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkLocationPermission()) {
                getLastKnownLocation();
            } else
                requestRuntimeLocationPermission();
        } else
            getLastKnownLocation();
    }


    private void getLastKnownLocation() {
        if (onSuccessListener == null) return;
        if (ActivityCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(activity, onSuccessListener);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED ;
    }


    @RequiresApi(api = Build.VERSION_CODES.M)
    private void requestRuntimeLocationPermission() {

        if(fragment != null){
            fragment.requestPermissions(
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    MY_PERMISSIONS_REQUEST_LOCATION);
            return;
        }

        activity.requestPermissions(
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                MY_PERMISSIONS_REQUEST_LOCATION);
    }

    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {

        if(requestCode == MY_PERMISSIONS_REQUEST_LOCATION){

            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                getLastKnownLocation();
            }
        }
    }

}
