
package com.mnasat.nashmi.courier.model.chat;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Body implements Serializable
{

    @SerializedName("orderId")
    @Expose
    private String orderId;
    @SerializedName("message")
    @Expose
    private String message;
    private final static long serialVersionUID = -3390905902601133449L;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
