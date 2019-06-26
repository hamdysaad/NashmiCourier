
package com.mnasat.nashmi.courier.model.rate;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RatingDetailsDto implements Serializable
{

    @SerializedName("rateValue")
    @Expose
    private Float rateValue;
    @SerializedName("comment")
    @Expose
    private String comment;
    private final static long serialVersionUID = 8113590191847008100L;

    public Float getRateValue() {
        return rateValue;
    }

    public void setRateValue(Float rateValue) {
        this.rateValue = rateValue;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

}
