
package com.mnasat.nashmi.courier.model.receive_user;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class OrderRequest implements Serializable
{

    @SerializedName("cost")
    @Expose
    private Integer cost;
    @SerializedName("PickupLatitude")
    @Expose
    private Double pickupLatitude;
    @SerializedName("PickupLongitude")
    @Expose
    private Double pickupLongitude;
    @SerializedName("DropOffLatitude")
    @Expose
    private Double dropOffLatitude;
    @SerializedName("DropOffLongitude")
    @Expose
    private Double dropOffLongitude;
    @SerializedName("OrderId")
    @Expose
    private String orderId;
    @SerializedName("Username")
    @Expose
    private String username;
    @SerializedName("UserRate")
    @Expose
    private Integer userRate;
    @SerializedName("DistanceToPickup")
    @Expose
    private Integer distanceToPickup;
    @SerializedName("DistanceToDropOff")
    @Expose
    private Integer distanceToDropOff;
    private final static long serialVersionUID = 835561852172306521L;

    public Integer getCost() {
        return cost;
    }

    public void setCost(Integer cost) {
        this.cost = cost;
    }

    public Double getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(Double pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public Double getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(Double pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }

    public Double getDropOffLatitude() {
        return dropOffLatitude;
    }

    public void setDropOffLatitude(Double dropOffLatitude) {
        this.dropOffLatitude = dropOffLatitude;
    }

    public Double getDropOffLongitude() {
        return dropOffLongitude;
    }

    public void setDropOffLongitude(Double dropOffLongitude) {
        this.dropOffLongitude = dropOffLongitude;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getUserRate() {
        return userRate;
    }

    public void setUserRate(Integer userRate) {
        this.userRate = userRate;
    }

    public Integer getDistanceToPickup() {
        return distanceToPickup;
    }

    public void setDistanceToPickup(Integer distanceToPickup) {
        this.distanceToPickup = distanceToPickup;
    }

    public Integer getDistanceToDropOff() {
        return distanceToDropOff;
    }

    public void setDistanceToDropOff(Integer distanceToDropOff) {
        this.distanceToDropOff = distanceToDropOff;
    }

}
