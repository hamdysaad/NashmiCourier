
package com.mnasat.nashmi.courier.model.list_queue.recieve_list_queue;

import java.io.Serializable;
import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ListQueueResponse implements Serializable
{

    @SerializedName("id")
    @Expose
    private String id;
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
    private Object imageBase64String;
    @SerializedName("imageUrl")
    @Expose
    private Object imageUrl;
    @SerializedName("promoCode")
    @Expose
    private Object promoCode;
    @SerializedName("buyerInfo")
    @Expose
    private BuyerInfo buyerInfo;
    @SerializedName("items")
    @Expose
    private List<Object> items = null;
    @SerializedName("distance")
    @Expose
    private Double distance;
    @SerializedName("orderNumber")
    @Expose
    private String orderNumber;
    @SerializedName("deliveryFee")
    @Expose
    private Double deliveryFee;
    @SerializedName("deliveryFeeAfterDiscount")
    @Expose
    private Double deliveryFeeAfterDiscount;
    @SerializedName("notes")
    @Expose
    private String notes;
    @SerializedName("extraFee")
    @Expose
    private Double extraFee;
    @SerializedName("extraStoreFee")
    @Expose
    private Double extraStoreFee;
    @SerializedName("orderType")
    @Expose
    private Integer orderType;
    @SerializedName("paymentType")
    @Expose
    private Integer paymentType;
    @SerializedName("areaId")
    @Expose
    private Integer areaId;
    @SerializedName("areaOfWorkId")
    @Expose
    private Integer areaOfWorkId;
    @SerializedName("buyerId")
    @Expose
    private String buyerId;
    private final static long serialVersionUID = -6096992793905560398L;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public PickupLocation getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(PickupLocation pickupLocation) {
        this.pickupLocation = pickupLocation;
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

    public Object getImageBase64String() {
        return imageBase64String;
    }

    public void setImageBase64String(Object imageBase64String) {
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

    public BuyerInfo getBuyerInfo() {
        return buyerInfo;
    }

    public void setBuyerInfo(BuyerInfo buyerInfo) {
        this.buyerInfo = buyerInfo;
    }

    public List<Object> getItems() {
        return items;
    }

    public void setItems(List<Object> items) {
        this.items = items;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Double getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(Double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public Double getDeliveryFeeAfterDiscount() {
        return deliveryFeeAfterDiscount;
    }

    public void setDeliveryFeeAfterDiscount(Double deliveryFeeAfterDiscount) {
        this.deliveryFeeAfterDiscount = deliveryFeeAfterDiscount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Double getExtraFee() {
        return extraFee;
    }

    public void setExtraFee(Double extraFee) {
        this.extraFee = extraFee;
    }

    public Double getExtraStoreFee() {
        return extraStoreFee;
    }

    public void setExtraStoreFee(Double extraStoreFee) {
        this.extraStoreFee = extraStoreFee;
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

    public Integer getAreaId() {
        return areaId;
    }

    public void setAreaId(Integer areaId) {
        this.areaId = areaId;
    }

    public Integer getAreaOfWorkId() {
        return areaOfWorkId;
    }

    public void setAreaOfWorkId(Integer areaOfWorkId) {
        this.areaOfWorkId = areaOfWorkId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

}
