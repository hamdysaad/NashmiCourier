
package com.mnasat.nashmi.courier.model.send_driver_location;

import android.location.Location;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SendDriverLocationModel implements Serializable
{

    @SerializedName("orderId")
    @Expose
    private String orderId;
    @SerializedName("location")
    @Expose
    private LocationLatLng location;
    private final static long serialVersionUID = 3413041275527502832L;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public LocationLatLng getLocation() {
        return location;
    }

    public void setLocation(LocationLatLng location) {
        this.location = location;
    }

}
