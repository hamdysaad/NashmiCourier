/*
package com.mnasat.nashmi.courier.ui.activity.mapbox;

import android.location.Location;
import android.support.annotation.NonNull;

import com.mapbox.android.core.location.LocationEngineCallback;
import com.mapbox.android.core.location.LocationEngineResult;

import java.lang.ref.WeakReference;

class LocationListeningCallback implements LocationEngineCallback<LocationEngineResult> {

    private final WeakReference<MapBoxActivity> activityWeakReference;
    private Location lastLocation;

    LocationListeningCallback(MapBoxActivity activity) {
        this.activityWeakReference = new WeakReference<>(activity);
    }

    @Override
    public void onSuccess(LocationEngineResult result) {
        // The LocationEngineCallback interface's method which fires when the device's location has changed.
        lastLocation = result.getLastLocation();


    }

    @Override
    public void onFailure(@NonNull Exception exception) {
        // The LocationEngineCallback interface's method which fires when the device's location can not be captured

    }

    public Location getLastLocation() {
        return lastLocation;
    }
}
*/
