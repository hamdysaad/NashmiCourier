
package com.mnasat.nashmi.courier.model.rate;

import java.io.Serializable;
import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RateUserModel implements Serializable
{

    @SerializedName("orderId")
    @Expose
    private String orderId;
    @SerializedName("ratingDetailsDto")
    @Expose
    private List<RatingDetailsDto> ratingDetailsDto = null;
    private final static long serialVersionUID = -3657936064859838562L;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public List<RatingDetailsDto> getRatingDetailsDto() {
        return ratingDetailsDto;
    }

    public void setRatingDetailsDto(List<RatingDetailsDto> ratingDetailsDto) {
        this.ratingDetailsDto = ratingDetailsDto;
    }

}
