
package com.mnasat.nashmi.courier.domain.models.responses;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class GetDriverStatusResponse implements Serializable
{

    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("response")
    @Expose
    private DriverStatusResponse driverStatusResponse;
    private final static long serialVersionUID = -5988645306658254520L;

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

    public DriverStatusResponse getResponse() {
        return driverStatusResponse;
    }

    public void setResponse(DriverStatusResponse driverStatusResponse) {
        this.driverStatusResponse = driverStatusResponse;
    }

}
