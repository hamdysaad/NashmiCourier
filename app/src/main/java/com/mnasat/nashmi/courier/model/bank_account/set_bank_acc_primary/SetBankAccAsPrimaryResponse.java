
package com.mnasat.nashmi.courier.model.bank_account.set_bank_acc_primary;

import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SetBankAccAsPrimaryResponse implements Serializable
{

    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("bankName")
    @Expose
    private String bankName;
    @SerializedName("number")
    @Expose
    private String number;
    @SerializedName("iban")
    @Expose
    private String iban;
    @SerializedName("isPrimary")
    @Expose
    private Boolean isPrimary;
    @SerializedName("isActive")
    @Expose
    private Boolean isActive;
    @SerializedName("id")
    @Expose
    private String id;
    private final static long serialVersionUID = -5055161062159004917L;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        this.iban = iban;
    }

    public Boolean getIsPrimary() {
        return isPrimary;
    }

    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

}
