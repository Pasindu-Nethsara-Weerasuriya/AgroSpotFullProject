package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class Buyer implements Serializable {

    private String BuyerId;
    private String EmailAddress;

    private String MobileNumber;

    private String UserName;

    private BuyerLocation buyerLocation;

    private boolean agreedToTermsCondition; ///this true or false

    private String agreedTimeStamp;

    private String fcmToken;

    public Buyer() {
    }

    public String getBuyerId() {
        return BuyerId;
    }

    public void setBuyerId(String buyerId) {
        BuyerId = buyerId;
    }

    public String getEmailAddress() {
        return EmailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        EmailAddress = emailAddress;
    }

    public String getMobileNumber() {
        return MobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        MobileNumber = mobileNumber;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }

    public BuyerLocation getBuyerLocation() {
        return buyerLocation;
    }

    public void setBuyerLocation(BuyerLocation buyerLocation) {
        this.buyerLocation = buyerLocation;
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

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }
}
