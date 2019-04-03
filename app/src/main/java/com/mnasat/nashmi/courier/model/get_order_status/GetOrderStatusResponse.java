
package com.mnasat.nashmi.courier.model.get_order_status;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class GetOrderStatusResponse implements Serializable
{

    @SerializedName("order")
    @Expose
    private Order order;
    @SerializedName("driver")
    @Expose
    private Driver driver;
    private final static long serialVersionUID = 8155826907490159519L;

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

}
