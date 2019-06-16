
package com.mnasat.nashmi.courier.model.fcm;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response implements Serializable
{

    @SerializedName("fcmToken")
    @Expose
    private String fcmToken;
    private final static long serialVersionUID = -7147603570479372790L;

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

}
