package com.mnasat.nashmi.courier.model.issue_invoice;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class IssueInvoiceModel implements Serializable
{

    @SerializedName("orderId")
    @Expose
    private String orderId;
    @SerializedName("invoicePrice")
    @Expose
    private Integer invoicePrice;
    @SerializedName("invoicePicture")
    @Expose
    private String invoicePicture;
    private final static long serialVersionUID = -3065848944810965903L;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Integer getInvoicePrice() {
        return invoicePrice;
    }

    public void setInvoicePrice(Integer invoicePrice) {
        this.invoicePrice = invoicePrice;
    }

    public String getInvoicePicture() {
        return invoicePicture;
    }

    public void setInvoicePicture(String invoicePicture) {
        this.invoicePicture = invoicePicture;
    }

}
