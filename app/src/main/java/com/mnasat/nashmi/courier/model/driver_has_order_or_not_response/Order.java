
package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class Order implements Serializable {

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
    private String imageUrl;

    @SerializedName("buyerId")
    @Expose
    private String buyerId;

    @SerializedName("invoiceImageUrl")
    @Expose
    private String invoiceImageUrl;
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

    @SerializedName("buyerInfo")
    @Expose
    private User buyerInfo;

    @SerializedName("storeInfo")
    @Expose
    private Store store;

    @SerializedName("deliveryFeeAfterDiscount")
    @Expose
    private Double deliveryFeeAfterDiscount;

    @SerializedName("notes")
    @Expose
    private String notes;

    @SerializedName("orderType")
    @Expose
    private String orderType;

    @SerializedName("extraFee")
    @Expose
    private Double extraFee = 0d;

    @SerializedName("storeDiscount")
    @Expose
    public Double storeDiscount;

    @SerializedName("finalTotal")
    @Expose
    public Double finalTotal;

    @SerializedName("storeReceivables")
    @Expose
    public Double storeReceivables = 0d;

    @SerializedName("extraStoreFee")
    @Expose
    private double extraStoreFee;
    @SerializedName("items")
    @Expose
    private List<Item> items = null;

    @SerializedName("isDelivered")
    @Expose
    boolean isDelivered;

    @SerializedName("isPaid")
    @Expose
    boolean isPaid;

    @SerializedName("paymentType")
    @Expose
    int paymentType;

    public int getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(int paymentType) {
        this.paymentType = paymentType;
    }

    private List<Item> extraStoreItems = null;

    public List<Item> getExtraStoreItems() {
        return extraStoreItems;
    }

    public void setExtraStoreItems(List<Item> extraStoreItems) {
        this.extraStoreItems = extraStoreItems;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public double getExtraStoreFee() {
        return extraStoreFee;
    }

    public void setExtraStoreFee(double extraStoreFee) {
        this.extraStoreFee = extraStoreFee;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getInvoiceImageUrl() {
        return invoiceImageUrl;
    }

    public void setInvoiceImageUrl(String invoiceImageUrl) {
        this.invoiceImageUrl = invoiceImageUrl;
    }

    public Double getDeliveryFeeAfterDiscount() {
        return deliveryFeeAfterDiscount;
    }

    public void setDeliveryFeeAfterDiscount(Double deliveryFeeAfterDiscount) {
        this.deliveryFeeAfterDiscount = deliveryFeeAfterDiscount;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public void setDeliveryFee(Double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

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

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public double getExtraFee() {
        return extraFee;
    }

    public void setExtraFee(double extraFee) {
        this.extraFee = extraFee;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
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

    public boolean isPaid() {
        return isPaid;
    }

    public boolean isDelivered() {
        return isDelivered;
    }
    public User getBuyerInfo() {
        return buyerInfo;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }
}
