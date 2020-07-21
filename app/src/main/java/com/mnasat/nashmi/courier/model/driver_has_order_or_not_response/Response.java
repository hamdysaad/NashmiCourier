
package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response;

import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.List;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class Response implements Serializable {

    @SerializedName("order")
    @Expose
    @Nullable
    private Order order;

    @SerializedName("user")
    @Expose
    @Nullable
    private User user;


    @SerializedName("storeInfo")
    @Expose
    @Nullable
    private Store store;

    @SerializedName("items")
    @Expose
    @Nullable
    private List<Item> items = null;

    @SerializedName("distance")
    @Expose
    @Nullable
    private Double distance;
    @SerializedName("price")
    @Expose
    @Nullable
    private Double price;

    @SerializedName("deliveryFee")
    @Expose
    @Nullable
    private Double deliveryFee;
    @SerializedName("orderNumber")
    @Expose
    @Nullable
    private String orderNumber;
    @SerializedName("notes")
    @Expose
    @Nullable
    private String notes;


    @Nullable
    private int stepNumber;


    private boolean disableCancelOrder;

    private final static long serialVersionUID = -6406791333799998258L;

    public Order getOrder() {
        return order;
    }

    public Double getDeliveryFee() {
        return deliveryFee;
    }

    public String getNotes() {
        return notes;
    }


    public void setOrder(Order order) {
        this.order = order;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public boolean isDisableCancelOrder() {
        return disableCancelOrder;
    }

    public void setDisableCancelOrder(boolean disableCancelOrder) {
        this.disableCancelOrder = disableCancelOrder;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public List<Item> getItems() {
        return items;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(int stepNumber) {
        this.stepNumber = stepNumber;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }


}
