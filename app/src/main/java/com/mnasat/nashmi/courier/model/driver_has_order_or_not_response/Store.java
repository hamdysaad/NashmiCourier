
package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response;

import androidx.annotation.Nullable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Store implements Serializable
{

    @SerializedName("id")
    @Expose
    @Nullable
    private String id;
    @SerializedName("fullName")
    @Expose
    @Nullable
    private String fullName;
    @SerializedName("phoneNumber")
    @Expose
    @Nullable
    private String phoneNumber;
    @SerializedName("profilePictureUrl")
    @Expose
    @Nullable
    private String profilePictureUrl;
    @SerializedName("rate")
    @Expose
    @Nullable
    private Double rate;
    private final static long serialVersionUID = 8912477373123327983L;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public Double getRate() {
        return rate;
    }

    public void setRate(Double rate) {
        this.rate = rate;
    }

}
