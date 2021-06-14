
package com.mnasat.nashmi.courier.model.balance;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response implements Serializable
{

    @SerializedName("balance")
    @Expose
    private Double balance;
    private final static long serialVersionUID = 3492217731355998163L;

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

}
