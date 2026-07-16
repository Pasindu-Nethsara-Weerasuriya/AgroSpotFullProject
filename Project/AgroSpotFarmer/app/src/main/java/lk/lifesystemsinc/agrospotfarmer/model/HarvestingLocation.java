package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class HarvestingLocation implements Serializable {

    private String harvestingLocationId;

    private String address;

    private double latitude;

    private double longitude;

    private String cityName;

    public HarvestingLocation() {
    }

    public String getHarvestingLocationId() {
        return harvestingLocationId;
    }

    public void setHarvestingLocationId(String harvestingLocationId) {
        this.harvestingLocationId = harvestingLocationId;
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
