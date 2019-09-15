package com.mnasat.nashmi.courier.utilis;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.Marker;
import com.mnasat.nashmi.courier.R;

public class MapCustomInfoWindowAdapter implements GoogleMap.InfoWindowAdapter {

    private final View mWindow;
    private Context mContext;
    private Marker customMarker;

    public MapCustomInfoWindowAdapter(Context mContext) {
        this.mContext = mContext;
        mWindow = LayoutInflater.from(mContext).inflate(R.layout.map_custom_window_info,null);
    }


    private void renderWindowText(Marker marker, View view){
        String locationInfo = marker.getTitle();
        TextView tvLocationInfo = view.findViewById(R.id.tvLocationInfo);
        if (!locationInfo.equals("")){
            tvLocationInfo.setText(locationInfo);
        }
    }

    @Override
    public View getInfoWindow(Marker marker) {
        renderWindowText(marker,mWindow);
        return mWindow;
    }

    @Override
    public View getInfoContents(Marker marker) {
        renderWindowText(marker,mWindow);
        return mWindow;
    }
}
