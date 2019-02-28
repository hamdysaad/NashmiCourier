
package com.mnasat.nashmi.courier.model.receive_user;

import java.io.Serializable;
import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Body implements Serializable
{

    @SerializedName("driversIds")
    @Expose
    private List<Object> driversIds = null;
    @SerializedName("OrderRequest")
    @Expose
    private OrderRequest orderRequest;
    private final static long serialVersionUID = 9115518169598290677L;

    public List<Object> getDriversIds() {
        return driversIds;
    }

    public void setDriversIds(List<Object> driversIds) {
        this.driversIds = driversIds;
    }

    public OrderRequest getOrderRequest() {
        return orderRequest;
    }

    public void setOrderRequest(OrderRequest orderRequest) {
        this.orderRequest = orderRequest;
    }

}
