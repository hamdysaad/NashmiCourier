
package com.mnasat.nashmi.courier.model.send_driver_location;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SendDriverLocationModel implements Serializable
{

    @SerializedName("location")
    @Expose
    private Location location;
    private final static long serialVersionUID = 6401887158344124664L;

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

}
