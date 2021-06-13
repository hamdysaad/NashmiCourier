
package com.mnasat.nashmi.courier.model.order_details;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.DriverOrderResponse;

public class OrderDetailsResponse {

    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("response")
    @Expose
    private DriverOrderResponse driverOrderResponse;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public DriverOrderResponse getResponse() {
        return driverOrderResponse;
    }

    public void setResponse(DriverOrderResponse driverOrderResponse) {
        this.driverOrderResponse = driverOrderResponse;
    }

}
