
package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response;

import androidx.annotation.Nullable;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class GetDriverOrderStatesResponse implements Serializable
{

    @SerializedName("status")
    @Expose
    @Nullable
    private String status;
    @SerializedName("message")
    @Expose
    @Nullable
    private String message;
    @SerializedName("response")
    @Expose
    @Nullable
    private Response response;
    private final static long serialVersionUID = 6005405930104284947L;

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

    public Response getResponse() {
        return response;
    }

    public void setResponse(Response response) {
        this.response = response;
    }

}
