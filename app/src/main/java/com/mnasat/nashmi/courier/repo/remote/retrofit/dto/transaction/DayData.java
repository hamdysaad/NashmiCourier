
package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class DayData implements Serializable
{

    @SerializedName("description")
    @Expose
    private String description;
    @SerializedName("amount")
    @Expose
    private Double amount;
    @SerializedName("orderId")
    @Expose
    private Object orderId;
    @SerializedName("paymentId")
    @Expose
    private Object paymentId;
    @SerializedName("createdAt")
    @Expose
    private String createdAt;
    @SerializedName("transactionType")
    @Expose
    private String transactionType;
    @SerializedName("transactionTypeId")
    @Expose
    private Integer transactionTypeId;
    @SerializedName("transactionNumber")
    @Expose
    private Object transactionNumber;

    private final static long serialVersionUID = 8458487235227501216L;

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Object getOrderId() {
        return orderId;
    }

    public void setOrderId(Object orderId) {
        this.orderId = orderId;
    }

    public Object getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Object paymentId) {
        this.paymentId = paymentId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public Integer getTransactionTypeId() {
        return transactionTypeId;
    }

    public void setTransactionTypeId(Integer transactionTypeId) {
        this.transactionTypeId = transactionTypeId;
    }

    public Object getTransactionNumber() {
        return transactionNumber;
    }

    public void setTransactionNumber(Object transactionNumber) {
        this.transactionNumber = transactionNumber;
    }


}
