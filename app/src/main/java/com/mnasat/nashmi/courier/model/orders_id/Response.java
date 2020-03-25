
package com.mnasat.nashmi.courier.model.orders_id;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response implements Serializable
{

    @SerializedName("id")
    @Expose
    private String id;
    @SerializedName("orderNumber")
    @Expose
    private String orderNumber;
    private final static long serialVersionUID = -8660375480157366656L;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

}
