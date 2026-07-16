package lk.lifesystemsinc.agrospot.model;

import java.io.Serializable;

public class Farmer implements Serializable {

    private String farmerId;

    private String farmerEmailAddress;

    private String farmerMobileNumber;

    private String farmerUserName;

    private String farmerBankAccountNumber;

    private String farmerBankAccountName;

    private String farmerAccountBank;

    private boolean agreedToTermsCondition; ///this true or false

    private String agreedTimeStamp;

    public Farmer() {
    }

    public String getFarmerId() {
        return farmerId;
    }

    public void setFarmerId(String farmerId) {
        this.farmerId = farmerId;
    }

    public String getFarmerEmailAddress() {
        return farmerEmailAddress;
    }

    public void setFarmerEmailAddress(String farmerEmailAddress) {
        this.farmerEmailAddress = farmerEmailAddress;
    }

    public String getFarmerMobileNumber() {
        return farmerMobileNumber;
    }

    public void setFarmerMobileNumber(String farmerMobileNumber) {
        this.farmerMobileNumber = farmerMobileNumber;
    }

    public String getFarmerUserName() {
        return farmerUserName;
    }

    public void setFarmerUserName(String farmerUserName) {
        this.farmerUserName = farmerUserName;
    }

    public String getFarmerBankAccountNumber() {
        return farmerBankAccountNumber;
    }

    public void setFarmerBankAccountNumber(String farmerBankAccountNumber) {
        this.farmerBankAccountNumber = farmerBankAccountNumber;
    }

    public String getFarmerBankAccountName() {
        return farmerBankAccountName;
    }

    public void setFarmerBankAccountName(String farmerBankAccountName) {
        this.farmerBankAccountName = farmerBankAccountName;
    }

    public String getFarmerAccountBank() {
        return farmerAccountBank;
    }

    public void setFarmerAccountBank(String farmerAccountBank) {
        this.farmerAccountBank = farmerAccountBank;
    }

    public boolean isAgreedToTermsCondition() {
        return agreedToTermsCondition;
    }

    public void setAgreedToTermsCondition(boolean agreedToTermsCondition) {
        this.agreedToTermsCondition = agreedToTermsCondition;
    }

    public String getAgreedTimeStamp() {
        return agreedTimeStamp;
    }

    public void setAgreedTimeStamp(String agreedTimeStamp) {
        this.agreedTimeStamp = agreedTimeStamp;
    }
}
