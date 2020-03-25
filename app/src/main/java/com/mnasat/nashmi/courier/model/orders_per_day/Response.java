
package com.mnasat.nashmi.courier.model.orders_per_day;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response implements Serializable
{

    @SerializedName("id")
    @Expose
    private String id;
    @SerializedName("orderNumber")
    @Expose
    private String orderNumber;
    @SerializedName("orderStatusValue")
    @Expose
    private String orderStatusValue;
    @SerializedName("orderStatus")
    @Expose
    private Integer orderStatus;
    @SerializedName("price")
    @Expose
    private Double price;
    @SerializedName("deliveryFee")
    @Expose
    private Double deliveryFee;
    @SerializedName("pickupLocation")
    @Expose
    private PickupLocation pickupLocation;
    @SerializedName("dropOffLocation")
    @Expose
    private DropOffLocation dropOffLocation;
    @SerializedName("pickupLocationDetails")
    @Expose
    private String pickupLocationDetails;
    @SerializedName("dropOffLocationDetails")
    @Expose
    private String dropOffLocationDetails;
    private final static long serialVersionUID = 3093418767726519037L;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getOrderStatusValue() {
        return orderStatusValue;
    }

    public void setOrderStatusValue(String orderStatusValue) {
        this.orderStatusValue = orderStatusValue;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Double getPrice() {
        return price;
    }

    public Double getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(Double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public PickupLocation getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(PickupLocation pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public DropOffLocation getDropOffLocation() {
        return dropOffLocation;
    }

    public void setDropOffLocation(DropOffLocation dropOffLocation) {
        this.dropOffLocation = dropOffLocation;
    }

    public String getPickupLocationDetails() {
        return pickupLocationDetails;
    }

    public void setPickupLocationDetails(String pickupLocationDetails) {
        this.pickupLocationDetails = pickupLocationDetails;
    }

    public String getDropOffLocationDetails() {
        return dropOffLocationDetails;
    }

    public void setDropOffLocationDetails(String dropOffLocationDetails) {
        this.dropOffLocationDetails = dropOffLocationDetails;
    }

}
