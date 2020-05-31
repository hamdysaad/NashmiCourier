package com.mnasat.nashmi.courier.model.bank_account.create_bank_account;
import java.io.Serializable;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class BankAccountModel implements Serializable
{

    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("bankName")
    @Expose
    private String bankName;
    @SerializedName("currencyId")
    @Expose
    private String currencyId;
    @SerializedName("number")
    @Expose
    private String number;
    @SerializedName("iban")
    @Expose
    private String iban;
    @SerializedName("bankId")
    @Expose
    private String bankId;

    private final static long serialVersionUID = -1315099024757140692L;

    public String getName() {
        return name;
    }

    public String getBankId() {
        return bankId;
    }

    public void setBankId(String bankId) {
        this.bankId = bankId;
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

    public String getCurrencyId() {
        return currencyId;
    }

    public void setCurrencyId(String currencyId) {
        this.currencyId = currencyId;
    }
}