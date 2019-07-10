package com.mnasat.nashmi.courier.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.net.Uri;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;

import com.mnasat.nashmi.courier.R;

public class Test extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);




    }



    }



    /**
     * Check if the connection is fast
     * @param type
     * @param subType
     * @return
     */


    /*private BroadcastReceiver gpsReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().matches(LocationManager.PROVIDERS_CHANGED_ACTION)) {
                final LocationManager manager = (LocationManager) context.getSystemService(LOCATION_SERVICE);
                if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    //do something
                    //  connectivityReceiverListener.onStateChanged(true);

                    showInfoLabel(false);
                    if (getMyLocation()) {
                        if (mMap != null) {

                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    currentPosition = new LatLng(((MainAppActivity) getActivity()).getLatitude(), ((MainAppActivity) getActivity()).getLangitude());
//                                currentPosition = new LatLng(latitude, longitude);
//                            BitmapDescriptor mapMarker = (BitmapDescriptorFactory.fromBitmap
//                                    (BitmapFactory.decodeResource(getActivity().getResources(), R.drawable.map_icon_blue)));
                                    mMap.addMarker(new MarkerOptions().position(currentPosition).icon(mapMarker));
//                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentPosition, 15));
                                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentPosition, 5));
                                    //reAlocate.setVisibility(View.GONE);

                                    getNearByService();
                                }
                            },3000);
//                            if (((MainAppActivity) getActivity()).getLatitude() != 0.0) {

//                            }
                        }
                    }

                } else {
                    showInfoLabel(true);
                    //do something else
                    //  connectivityReceiverListener.onStateChanged(false);

                }
            }
        }
    };
*/




