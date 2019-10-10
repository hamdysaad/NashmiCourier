
package com.mnasat.nashmi.courier.model.my_orders;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response implements Serializable
{

    @SerializedName("id")
    @Expose
    private String id;
    @SerializedName("orderStatus")
    @Expose
    private String orderStatus;
    @SerializedName("pickup_Details")
    @Expose
    private String pickupDetails;
    @SerializedName("dropOff_Details")
    @Expose
    private String dropOffDetails;
    @SerializedName("name")
    @Expose
    private Object name;
    @SerializedName("finalTotal")
    @Expose
    private Double finalTotal;
    @SerializedName("orderNumber")
    @Expose
    private String orderNumber;
    @SerializedName("createdAt")
    @Expose
    private String createdAt;
    @SerializedName("orderType")
    @Expose
    private String orderType;
    @SerializedName("extraFee")
    @Expose
    private String extraFee;
    private final static long serialVersionUID = -731527462332311882L;

    public String getId() {
        return id;
    }


    public String getOrderType() {
        return orderType;
    }

    public String getExtraFee() {
        return extraFee;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPickupDetails() {
        return pickupDetails;
    }

    public void setPickupDetails(String pickupDetails) {
        this.pickupDetails = pickupDetails;
    }

    public String getDropOffDetails() {
        return dropOffDetails;
    }

    public void setDropOffDetails(String dropOffDetails) {
        this.dropOffDetails = dropOffDetails;
    }

    public Object getName() {
        return name;
    }

    public void setName(Object name) {
        this.name = name;
    }

    public Double getFinalTotal() {
        return finalTotal;
    }

    public void setFinalTotal(Double finalTotal) {
        this.finalTotal = finalTotal;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

}
