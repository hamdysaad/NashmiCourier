
package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction;

import java.io.Serializable;
import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class MonthData implements Serializable
{

    @SerializedName("dayData")
    @Expose
    private List<DayData> dayData = null;
    @SerializedName("month")
    @Expose
    private Integer month;
    private final static long serialVersionUID = 5243322700430535352L;

    public List<DayData> getDayData() {
        return dayData;
    }

    public void setDayData(List<DayData> dayData) {
        this.dayData = dayData;
    }

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

}
