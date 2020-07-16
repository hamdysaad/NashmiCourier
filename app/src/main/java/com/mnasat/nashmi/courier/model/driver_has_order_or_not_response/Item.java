package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response;
import androidx.annotation.Nullable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Item implements Serializable
{

    @SerializedName("orderId")
    @Expose
    @Nullable
    private String orderId;
    @SerializedName("name")
    @Expose
    @Nullable
    private String name;
    @SerializedName("quantity")
    @Expose
    @Nullable
    private Integer quantity;
    @SerializedName("imageUrl")
    @Expose
    @Nullable
    private String imageUrl;

    @SerializedName("isExtra")
    @Expose
    @Nullable
    private Boolean isExtra;

    public Boolean getFromCatalog() {
        return isFromCatalog;
    }

    public void setFromCatalog(Boolean fromCatalog) {
        isFromCatalog = fromCatalog;
    }

    @SerializedName("isFromCatalog")
    @Expose
    @Nullable
    private Boolean isFromCatalog;

    @SerializedName("note")
    @Expose
    @Nullable
    private Object note;
    private final static long serialVersionUID = 6074804418469143350L;

    public Boolean getExtra() {
        return isExtra;
    }

    public void setExtra(Boolean extra) {
        isExtra = extra;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Object getNote() {
        return note;
    }

    public void setNote(Object note) {
        this.note = note;
    }

}
