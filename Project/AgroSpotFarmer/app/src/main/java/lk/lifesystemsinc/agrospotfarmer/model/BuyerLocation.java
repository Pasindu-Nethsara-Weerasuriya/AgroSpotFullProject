package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class BuyerLocation implements Serializable {

    private String BuyerLocationId;

    private String address;

    private double latitude;

    private double longitude;

    private String cityName;

    public BuyerLocation() {
    }

    public String getBuyerLocationId() {
        return BuyerLocationId;
    }

    public void setBuyerLocationId(String buyerLocationId) {
        BuyerLocationId = buyerLocationId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }
}
