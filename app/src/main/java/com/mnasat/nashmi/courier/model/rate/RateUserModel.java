
package com.mnasat.nashmi.courier.model.rate;

import java.io.Serializable;
import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RateUserModel implements Serializable
{

    @SerializedName("orderId")
    @Expose
    private String orderId;
    @SerializedName("value")
    @Expose
    private Float value;
    @SerializedName("comment")
    @Expose
    private String comment;

    @SerializedName("orderUserId")
    @Expose
    private String userId;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Float getValue() {
        return value;
    }

    public void setValue(Float value) {
        this.value = value;
    }

    public String getComment() {
        return comment;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

}
