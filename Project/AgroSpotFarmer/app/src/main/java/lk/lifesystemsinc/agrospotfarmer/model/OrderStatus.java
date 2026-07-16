package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class OrderStatus implements Serializable {

    private String orderStatusId;

    private String orderStatusName;

    public OrderStatus() {
    }

    public String getOrderStatusId() {
        return orderStatusId;
    }

    public void setOrderStatusId(String orderStatusId) {
        this.orderStatusId = orderStatusId;
    }

    public String getOrderStatusName() {
        return orderStatusName;
    }

    public void setOrderStatusName(String orderStatusName) {
        this.orderStatusName = orderStatusName;
    }
}
