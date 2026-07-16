package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class Invoice implements Serializable {

    private String pkInvoiceId;

    private String invoiceId;

    private String issuedDate;

    private Product product; //item name

    private Buyer buyer; //invoice for

    private Farmer farmer; //seller name

    private Orders orders;

    private double productQuantity;

    private double productTotal;

    private double productPerKiloPrice;

    public Invoice() {
    }

    public String getPkInvoiceId() {
        return pkInvoiceId;
    }

    public void setPkInvoiceId(String pkInvoiceId) {
        this.pkInvoiceId = pkInvoiceId;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(String issuedDate) {
        this.issuedDate = issuedDate;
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

    public Orders getOrders() {
        return orders;
    }

    public void setOrders(Orders orders) {
        this.orders = orders;
    }

    public double getProductQuantity() {
        return productQuantity;
    }

    public void setProductQuantity(double productQuantity) {
        this.productQuantity = productQuantity;
    }

    public double getProductTotal() {
        return productTotal;
    }

    public void setProductTotal(double productTotal) {
        this.productTotal = productTotal;
    }

    public double getProductPerKiloPrice() {
        return productPerKiloPrice;
    }

    public void setProductPerKiloPrice(double productPerKiloPrice) {
        this.productPerKiloPrice = productPerKiloPrice;
    }
}
