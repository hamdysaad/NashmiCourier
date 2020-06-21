package com.mnasat.nashmi.courier.model.cancel_order;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class CancelOrderModel implements Serializable
{

    @SerializedName("orderId")
    @Expose
    private String orderId;
    @SerializedName("cancellationReasonId")
    @Expose
    private String cancellationReasonId;
    private final static long serialVersionUID = -566193703154586375L;

    @SerializedName("CancellationReasonDesc")
    @Expose
    public String CancellationReasonDesc;

    public String getCancellationReasonDesc() {
        return CancellationReasonDesc;
    }

    public void setCancellationReasonDesc(String cancellationReasonDesc) {
        CancellationReasonDesc = cancellationReasonDesc;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCancellationReasonId() {
        return cancellationReasonId;
    }

    public void setCancellationReasonId(String cancellationReasonId) {
        this.cancellationReasonId = cancellationReasonId;
    }

}