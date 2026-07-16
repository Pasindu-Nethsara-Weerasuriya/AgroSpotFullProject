package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class Product implements Serializable {

    private String productId;

    private String productName;

    private double productQuantity;

    private double productPricePerKilo;

    private double productPriceTotal;

    private String productHarvestingDate;

    private HarvestingLocation harvestingLocation;

    private String imageUrl;

    private ProductStatus productStatus; //product status id for get product;

    private Farmer farmer; //product farmer id

    public Product() {
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getProductQuantity() {
        return productQuantity;
    }

    public void setProductQuantity(double productQuantity) {
        this.productQuantity = productQuantity;
    }

    public double getProductPricePerKilo() {
        return productPricePerKilo;
    }

    public void setProductPricePerKilo(double productPricePerKilo) {
        this.productPricePerKilo = productPricePerKilo;
    }

    public double getProductPriceTotal() {
        return productPriceTotal;
    }

    public void setProductPriceTotal(double productPriceTotal) {
        this.productPriceTotal = productPriceTotal;
    }

    public String getProductHarvestingDate() {
        return productHarvestingDate;
    }

    public void setProductHarvestingDate(String productHarvestingDate) {
        this.productHarvestingDate = productHarvestingDate;
    }

    public HarvestingLocation getHarvestingLocation() {
        return harvestingLocation;
    }

    public void setHarvestingLocation(HarvestingLocation harvestingLocation) {
        this.harvestingLocation = harvestingLocation;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public ProductStatus getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(ProductStatus productStatus) {
        this.productStatus = productStatus;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public void setFarmer(Farmer farmer) {
        this.farmer = farmer;
    }
}