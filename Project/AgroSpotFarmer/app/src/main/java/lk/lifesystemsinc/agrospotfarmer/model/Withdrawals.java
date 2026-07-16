package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class Withdrawals implements Serializable {

    private String withdrawalsId;

    private String withdrawalsRequestId;

    private String withdrawalReqDate;

    private double withdrawalAmount;

    private WithdrawalStatus withdrawalStatus;

    private Farmer farmer;

    public Withdrawals() {
    }

    public String getWithdrawalsId() {
        return withdrawalsId;
    }

    public void setWithdrawalsId(String withdrawalsId) {
        this.withdrawalsId = withdrawalsId;
    }

    public String getWithdrawalsRequestId() {
        return withdrawalsRequestId;
    }

    public void setWithdrawalsRequestId(String withdrawalsRequestId) {
        this.withdrawalsRequestId = withdrawalsRequestId;
    }

    public String getWithdrawalReqDate() {
        return withdrawalReqDate;
    }

    public void setWithdrawalReqDate(String withdrawalReqDate) {
        this.withdrawalReqDate = withdrawalReqDate;
    }

    public double getWithdrawalAmount() {
        return withdrawalAmount;
    }

    public void setWithdrawalAmount(double withdrawalAmount) {
        this.withdrawalAmount = withdrawalAmount;
    }

    public WithdrawalStatus getWithdrawalStatus() {
        return withdrawalStatus;
    }

    public void setWithdrawalStatus(WithdrawalStatus withdrawalStatus) {
        this.withdrawalStatus = withdrawalStatus;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public void setFarmer(Farmer farmer) {
        this.farmer = farmer;
    }
}
