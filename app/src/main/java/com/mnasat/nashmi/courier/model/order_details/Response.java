
package com.mnasat.nashmi.courier.model.order_details;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response {

    @SerializedName("id")
    @Expose
    private String id;
    @SerializedName("orderStatus")
    @Expose
    private Integer orderStatus;
    @SerializedName("items")
    @Expose
    private List<Item> items = null;
    @SerializedName("buyerId")
    @Expose
    private String buyerId;
    @SerializedName("driverId")
    @Expose
    private Object driverId;
    @SerializedName("driver")
    @Expose
    private Object driver;
    @SerializedName("pickup_Latitude")
    @Expose
    private Double pickupLatitude;
    @SerializedName("pickup_Longitude")
    @Expose
    private Double pickupLongitude;
    @SerializedName("pickup_Details")
    @Expose
    private String pickupDetails;
    @SerializedName("pickup_Address")
    @Expose
    private String pickupAddress;
    @SerializedName("dropOff_Latitude")
    @Expose
    private Double dropOffLatitude;
    @SerializedName("dropOff_Longitude")
    @Expose
    private Double dropOffLongitude;
    @SerializedName("dropOff_Details")
    @Expose
    private String dropOffDetails;
    @SerializedName("dropOff_Address")
    @Expose
    private String dropOffAddress;
    @SerializedName("price")
    @Expose
    private Double price;
    @SerializedName("deliveryFee")
    @Expose
    private Integer deliveryFee;
    @SerializedName("deliveryFeeAfterDiscount")
    @Expose
    private Integer deliveryFeeAfterDiscount;
    @SerializedName("finalTotal")
    @Expose
    private Double finalTotal;
    @SerializedName("promoCode")
    @Expose
    private Object promoCode;
    @SerializedName("cancellationReasonId")
    @Expose
    private Object cancellationReasonId;
    @SerializedName("notes")
    @Expose
    private String notes;
    @SerializedName("userRating")
    @Expose
    private Integer userRating;
    @SerializedName("driverRating")
    @Expose
    private Integer driverRating;
    @SerializedName("orderNumber")
    @Expose
    private String orderNumber;
    @SerializedName("distance")
    @Expose
    private Double distance;
    @SerializedName("customerName")
    @Expose
    private Object customerName;
    @SerializedName("courierName")
    @Expose
    private Object courierName;
    @SerializedName("invoicePrice")
    @Expose
    private Integer invoicePrice;
    @SerializedName("invoicePicture")
    @Expose
    private Object invoicePicture;
    @SerializedName("createdAt")
    @Expose
    private String createdAt;
    @SerializedName("createdBy")
    @Expose
    private String createdBy;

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

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public Object getDriverId() {
        return driverId;
    }

    public void setDriverId(Object driverId) {
        this.driverId = driverId;
    }

    public Object getDriver() {
        return driver;
    }

    public void setDriver(Object driver) {
        this.driver = driver;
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

    public String getPickupDetails() {
        return pickupDetails;
    }

    public void setPickupDetails(String pickupDetails) {
        this.pickupDetails = pickupDetails;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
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

    public String getDropOffDetails() {
        return dropOffDetails;
    }

    public void setDropOffDetails(String dropOffDetails) {
        this.dropOffDetails = dropOffDetails;
    }

    public String getDropOffAddress() {
        return dropOffAddress;
    }

    public void setDropOffAddress(String dropOffAddress) {
        this.dropOffAddress = dropOffAddress;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(Integer deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public Integer getDeliveryFeeAfterDiscount() {
        return deliveryFeeAfterDiscount;
    }

    public void setDeliveryFeeAfterDiscount(Integer deliveryFeeAfterDiscount) {
        this.deliveryFeeAfterDiscount = deliveryFeeAfterDiscount;
    }

    public Double getFinalTotal() {
        return finalTotal;
    }

    public void setFinalTotal(Double finalTotal) {
        this.finalTotal = finalTotal;
    }

    public Object getPromoCode() {
        return promoCode;
    }

    public void setPromoCode(Object promoCode) {
        this.promoCode = promoCode;
    }

    public Object getCancellationReasonId() {
        return cancellationReasonId;
    }

    public void setCancellationReasonId(Object cancellationReasonId) {
        this.cancellationReasonId = cancellationReasonId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Integer getUserRating() {
        return userRating;
    }

    public void setUserRating(Integer userRating) {
        this.userRating = userRating;
    }

    public Integer getDriverRating() {
        return driverRating;
    }

    public void setDriverRating(Integer driverRating) {
        this.driverRating = driverRating;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Object getCustomerName() {
        return customerName;
    }

    public void setCustomerName(Object customerName) {
        this.customerName = customerName;
    }

    public Object getCourierName() {
        return courierName;
    }

    public void setCourierName(Object courierName) {
        this.courierName = courierName;
    }

    public Integer getInvoicePrice() {
        return invoicePrice;
    }

    public void setInvoicePrice(Integer invoicePrice) {
        this.invoicePrice = invoicePrice;
    }

    public Object getInvoicePicture() {
        return invoicePicture;
    }

    public void setInvoicePicture(Object invoicePicture) {
        this.invoicePicture = invoicePicture;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

}
