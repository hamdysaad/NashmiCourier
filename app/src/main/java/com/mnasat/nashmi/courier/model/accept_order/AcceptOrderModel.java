package com.mnasat.nashmi.courier.model.accept_order;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class AcceptOrderModel implements Serializable
{

    @SerializedName("orderId")
    @Expose
    private String orderId;
    private final static long serialVersionUID = 1758724687606079212L;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

}
