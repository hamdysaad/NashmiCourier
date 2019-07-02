
package com.mnasat.nashmi.courier.model.rate;

import java.io.Serializable;
import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RateUserModel implements Serializable
{


    @SerializedName("ratingDetailsDto")
    @Expose
    private List<RatingDetailsDto> ratingDetailsDto = null;

    @SerializedName("orderId")
    @Expose
    private String orderId;

   /* @SerializedName("orderDriverId")
    @Expose
    private String orderDriverId;
    @SerializedName("orderUserId")
    @Expose
    private String orderUserId;
    @SerializedName("value")
    @Expose
    private Integer value;
    @SerializedName("comment")
    @Expose
    private String comment;*/
    private final static long serialVersionUID = -3657936064859838562L;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

  /*  public String getOrderDriverId() {
        return orderDriverId;
    }

    public void setOrderDriverId(String orderDriverId) {
        this.orderDriverId = orderDriverId;
    }

    public String getOrderUserId() {
        return orderUserId;
    }

    public void setOrderUserId(String orderUserId) {
        this.orderUserId = orderUserId;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }*/

     public List<RatingDetailsDto> getRatingDetailsDto() {
        return ratingDetailsDto;
    }

    public void setRatingDetailsDto(List<RatingDetailsDto> ratingDetailsDto) {
        this.ratingDetailsDto = ratingDetailsDto;
    }

}
