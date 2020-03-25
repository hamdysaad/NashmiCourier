
package com.mnasat.nashmi.courier.model.complete_profile;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response implements Serializable
{

    @SerializedName("access_token")
    @Expose
    private String accessToken;
    private final static long serialVersionUID = 3639125144684640909L;

    @SerializedName("refreshToken")
    @Expose
    private String refreshToken;
    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }


    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
