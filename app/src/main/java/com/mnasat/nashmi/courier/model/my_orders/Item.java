package com.mnasat.nashmi.courier.model.my_orders;

import java.io.Serializable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.mnasat.nashmi.courier.presentation.utiles.Parser;

public class Item implements Serializable {

    @SerializedName("id")
    @Expose
    private String id;
    @SerializedName("orderStatus")
    @Expose
    private Integer orderStatus;
    @SerializedName("pickup_Details")
    @Expose
    private String pickupDetails;
    @SerializedName("dropOff_Details")
    @Expose
    private String dropOffDetails;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("finalTotal")
    @Expose
    private Double finalTotal;
    @SerializedName("orderType")
    @Expose
    private Integer orderType;
    @SerializedName("paymentType")
    @Expose
    private Integer paymentType;
    @SerializedName("orderNumber")
    @Expose
    private String orderNumber;
    @SerializedName("dropOffAddress")
    @Expose
    private String dropOffAddress;
    @SerializedName("createdAt")
    @Expose
    private String createdAt;
    private final static long serialVersionUID = 5688208770844133407L;

    public String getDropOffAddress() {
        return dropOffAddress;
    }

    public void setDropOffAddress(String dropOffAddress) {
        this.dropOffAddress = dropOffAddress;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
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

    public String handleDropOffDetails() {
        return Parser.INSTANCE.handleOrderDropOff(dropOffDetails);
    }

    public void setDropOffDetails(String dropOffDetails) {
        this.dropOffDetails = dropOffDetails;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getFinalTotal() {
        return finalTotal;
    }

    public void setFinalTotal(Double finalTotal) {
        this.finalTotal = finalTotal;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }

    public Integer getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(Integer paymentType) {
        this.paymentType = paymentType;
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