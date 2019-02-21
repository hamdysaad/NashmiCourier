
package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response implements Serializable
{

    @SerializedName("isOnline")
    @Expose
    private Boolean isOnline;
    private final static long serialVersionUID = 8407556529993334448L;

    public Boolean getIsOnline() {
        return isOnline;
    }

    public void setIsOnline(Boolean isOnline) {
        this.isOnline = isOnline;
    }

}
