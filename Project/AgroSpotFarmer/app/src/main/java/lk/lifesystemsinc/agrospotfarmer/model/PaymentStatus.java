package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class PaymentStatus implements Serializable {

    private String paymentStatusId;
    private String paymentStatusName;

    public PaymentStatus() {
    }

    public String getPaymentStatusId() {
        return paymentStatusId;
    }

    public void setPaymentStatusId(String paymentStatusId) {
        this.paymentStatusId = paymentStatusId;
    }

    public String getPaymentStatusName() {
        return paymentStatusName;
    }

    public void setPaymentStatusName(String paymentStatusName) {
        this.paymentStatusName = paymentStatusName;
    }
}
