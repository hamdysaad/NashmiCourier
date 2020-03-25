package com.mnasat.nashmi.courier.model.cancellation_reason;

import com.google.gson.annotations.SerializedName;

public class CancellationReasonsModel {

    @SerializedName("name")
    private String reason;
    @SerializedName("id")
    private int id;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
