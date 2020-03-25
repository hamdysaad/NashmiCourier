
package com.mnasat.nashmi.courier.model.recieve_order;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class OrderRequestData implements Serializable
{



    @SerializedName("Id")
    @Expose
    private String id;
    @SerializedName("Details")
    @Expose
    private String details;
    @SerializedName("PickupLocation")
    @Expose
    private PickupLocation pickupLocation;
    @SerializedName("PickupLocationDetails")
    @Expose
    private String pickupLocationDetails;
    @SerializedName("PickupGeoLocation")
    @Expose
    private String pickupGeoLocation;
    @SerializedName("DropOffLocation")
    @Expose
    private DropOffLocation dropOffLocation;
    @SerializedName("DropOffLocationDetails")
    @Expose
    private String dropOffLocationDetails;
    @SerializedName("DropOffGeoLocation")
    @Expose
    private String dropOffGeoLocation;
    @SerializedName("ImageBase64String")
    @Expose
    private Object imageBase64String;
    @SerializedName("PromoCode")
    @Expose
    private Object promoCode;
    private final static long serialVersionUID = 1296779367723308097L;

    public String getId() {
        return id;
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

    public Object getPromoCode() {
        return promoCode;
    }

    public void setPromoCode(Object promoCode) {
        this.promoCode = promoCode;
    }


    @Override
    public String toString() {
        return "{" +
                "id='" + id + '\'' +
                ", details='" + details + '\'' +
                ", pickupLocation=" + pickupLocation +
                ", pickupLocationDetails='" + pickupLocationDetails + '\'' +
                ", pickupGeoLocation='" + pickupGeoLocation + '\'' +
                ", dropOffLocation=" + dropOffLocation +
                ", dropOffLocationDetails='" + dropOffLocationDetails + '\'' +
                ", dropOffGeoLocation='" + dropOffGeoLocation + '\'' +
                ", imageBase64String=" + imageBase64String +
                ", promoCode=" + promoCode +
                '}';
    }
}
