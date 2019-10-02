
package com.mnasat.nashmi.courier.model.bank_account.set_bank_acc_primary;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SetBankAccAsPrimaryModel implements Serializable
{

    @SerializedName("id")
    @Expose
    private String id;
    private final static long serialVersionUID = 1829720291779901336L;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

}
