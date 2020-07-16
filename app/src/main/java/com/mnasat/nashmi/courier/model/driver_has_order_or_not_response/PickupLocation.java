
package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response;

import androidx.annotation.Nullable;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PickupLocation implements Serializable
{

    @SerializedName("latitude")
    @Expose
    @Nullable
    private Double latitude;
    @SerializedName("longitude")
    @Expose
    @Nullable
    private Double longitude;
    private final static long serialVersionUID = -1459641024931568216L;

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

}
