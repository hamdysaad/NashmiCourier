
package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction;

import java.io.Serializable;
import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response implements Serializable
{

    @SerializedName("monthData")
    @Expose
    private List<MonthData> monthData = null;
    @SerializedName("year")
    @Expose
    private Integer year;
    private final static long serialVersionUID = -7912534075547901031L;

    public List<MonthData> getMonthData() {
        return monthData;
    }

    public void setMonthData(List<MonthData> monthData) {
        this.monthData = monthData;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

}
