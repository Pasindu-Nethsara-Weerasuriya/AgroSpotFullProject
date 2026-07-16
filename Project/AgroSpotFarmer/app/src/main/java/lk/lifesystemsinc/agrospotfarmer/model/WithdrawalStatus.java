package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class WithdrawalStatus implements Serializable {

    private String withdrawalStatusId;

    private String withdrawalStatusName;

    public WithdrawalStatus() {
    }

    public String getWithdrawalStatusId() {
        return withdrawalStatusId;
    }

    public void setWithdrawalStatusId(String withdrawalStatusId) {
        this.withdrawalStatusId = withdrawalStatusId;
    }

    public String getWithdrawalStatusName() {
        return withdrawalStatusName;
    }

    public void setWithdrawalStatusName(String withdrawalStatusName) {
        this.withdrawalStatusName = withdrawalStatusName;
    }
}
