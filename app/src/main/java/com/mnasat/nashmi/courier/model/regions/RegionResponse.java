
package com.mnasat.nashmi.courier.model.regions;

import java.io.Serializable;
import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RegionResponse implements Serializable
{
    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("cities")
    @Expose
    private List<RegionResponse> cities = null;

    private final static long serialVersionUID = -3549011772433390371L;

    public List<RegionResponse> getCities() {
        return cities;
    }

    public void setCities(List<RegionResponse> cities) {
        this.cities = cities;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
