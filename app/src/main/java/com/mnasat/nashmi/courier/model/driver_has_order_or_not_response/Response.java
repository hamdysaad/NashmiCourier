
package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response implements Serializable
{

    @SerializedName("order")
    @Expose
    private Order order;
    @SerializedName("user")
    @Expose
    private User user;

    private boolean disableCancelOrder;

    private final static long serialVersionUID = -6406791333799998258L;

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isDisableCancelOrder() {
        return disableCancelOrder;
    }

    public void setDisableCancelOrder(boolean disableCancelOrder) {
        this.disableCancelOrder = disableCancelOrder;
    }
}
