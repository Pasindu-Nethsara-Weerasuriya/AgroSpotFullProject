package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class Orders implements Serializable {

    private String PkOrdersId;

    private String OrderedDate;

    private String orderId;

    private Product product; //item name

    private Buyer buyer; //buyer name

    private Farmer farmer; //farmer name

    private double orderQuantity;

    private double orderTotal;

    private double pricePreKilo;

    private OrderStatus orderStatus;

    private PaymentStatus paymentStatus;

    public Orders() {
    }

    public String getPkOrdersId() {
        return PkOrdersId;
    }

    public void setPkOrdersId(String pkOrdersId) {
        PkOrdersId = pkOrdersId;
    }

    public String getOrderedDate() {
        return OrderedDate;
    }

    public void setOrderedDate(String orderedDate) {
        OrderedDate = orderedDate;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Buyer getBuyer() {
        return buyer;
    }

    public void setBuyer(Buyer buyer) {
        this.buyer = buyer;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public void setFarmer(Farmer farmer) {
        this.farmer = farmer;
    }

    public double getOrderQuantity() {
        return orderQuantity;
    }

    public void setOrderQuantity(double orderQuantity) {
        this.orderQuantity = orderQuantity;
    }

    public double getOrderTotal() {
        return orderTotal;
    }

    public void setOrderTotal(double orderTotal) {
        this.orderTotal = orderTotal;
    }

    public double getPricePreKilo() {
        return pricePreKilo;
    }

    public void setPricePreKilo(double pricePreKilo) {
        this.pricePreKilo = pricePreKilo;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
