
package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response;

import java.io.Serializable;
import java.util.List;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Order implements Serializable
{

    @SerializedName("id")
    @Expose
    private String id;
    @SerializedName("details")
    @Expose
    private String details;

    @SerializedName("orderNumber")
    @Expose
    private String orderNumber;

    @SerializedName("pickupLocation")
    @Expose
    private PickupLocation pickupLocation;
    @SerializedName("pickupLocationDetails")
    @Expose
    private String pickupLocationDetails;
    @SerializedName("pickupGeoLocation")
    @Expose
    private String pickupGeoLocation;
    @SerializedName("dropOffLocation")
    @Expose
    private DropOffLocation dropOffLocation;
    @SerializedName("dropOffLocationDetails")
    @Expose
    private String dropOffLocationDetails;
    @SerializedName("dropOffGeoLocation")
    @Expose
    private String dropOffGeoLocation;
    @SerializedName("imageBase64String")
    @Expose
    private String imageBase64String;
    @SerializedName("imageUrl")
    @Expose
    private Object imageUrl;
    @SerializedName("promoCode")
    @Expose
    private Object promoCode;
    @SerializedName("orderStatus")
    @Expose
    private Integer orderStatus;

    @SerializedName("distance")
    @Expose
    private Double distance;
    @SerializedName("price")
    @Expose
    private Double price;

    @SerializedName("deliveryFee")
    @Expose
    private Double deliveryFee;

    @SerializedName("notes")
    @Expose
    private String notes;

    @SerializedName("items")
    @Expose
    private List<Item> items = null;


    private final static long serialVersionUID = -2993482903897103729L;

    public String getId() {
        return id;
    }

    public Double getDistance() {
        return distance;
    }

    public List<Item> getItems() {
        return items;
    }

    public Double getPrice() {
        return price;
    }

    public Double getDeliveryFee() {
        return deliveryFee;
    }

    public String getNotes() {
        return notes;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public PickupLocation getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(PickupLocation pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getPickupLocationDetails() {
        return pickupLocationDetails;
    }

    public void setPickupLocationDetails(String pickupLocationDetails) {
        this.pickupLocationDetails = pickupLocationDetails;
    }

    public String getPickupGeoLocation() {
        return pickupGeoLocation;
    }

    public void setPickupGeoLocation(String pickupGeoLocation) {
        this.pickupGeoLocation = pickupGeoLocation;
    }

    public DropOffLocation getDropOffLocation() {
        return dropOffLocation;
    }

    public void setDropOffLocation(DropOffLocation dropOffLocation) {
        this.dropOffLocation = dropOffLocation;
    }

    public String getDropOffLocationDetails() {
        return dropOffLocationDetails;
    }

    public void setDropOffLocationDetails(String dropOffLocationDetails) {
        this.dropOffLocationDetails = dropOffLocationDetails;
    }

    public String getDropOffGeoLocation() {
        return dropOffGeoLocation;
    }

    public void setDropOffGeoLocation(String dropOffGeoLocation) {
        this.dropOffGeoLocation = dropOffGeoLocation;
    }

    public String getImageBase64String() {
        return imageBase64String;
    }

    public void setImageBase64String(String imageBase64String) {
        this.imageBase64String = imageBase64String;
    }

    public Object getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(Object imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Object getPromoCode() {
        return promoCode;
    }

    public void setPromoCode(Object promoCode) {
        this.promoCode = promoCode;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

}
