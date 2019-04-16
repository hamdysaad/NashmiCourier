
package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.regions;

import java.io.Serializable;
import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RegionResponse implements Serializable
{

    @SerializedName("cities")
    @Expose
    private List<RegionResponse> cities = null;
    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("name")
    @Expose
    private String name;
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
