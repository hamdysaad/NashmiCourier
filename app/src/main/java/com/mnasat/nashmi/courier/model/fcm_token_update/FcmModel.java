
package com.mnasat.nashmi.courier.model.fcm_token_update;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class FcmModel implements Serializable
{

    @SerializedName("fcmToken")
    @Expose
    private String fcmToken;
    private final static long serialVersionUID = 1794883518260895143L;

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }

}
