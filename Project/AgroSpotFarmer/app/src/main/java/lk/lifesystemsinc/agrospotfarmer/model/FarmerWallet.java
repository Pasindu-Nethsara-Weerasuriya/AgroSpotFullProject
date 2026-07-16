package lk.lifesystemsinc.agrospotfarmer.model;

import java.io.Serializable;

public class FarmerWallet implements Serializable {

    private String fwalletId;

    private double todaySellings;

    private double totalSellings;

    private Farmer farmer;

    public FarmerWallet() {
    }

    public String getFwalletId() {
        return fwalletId;
    }

    public void setFwalletId(String fwalletId) {
        this.fwalletId = fwalletId;
    }

    public double getTodaySellings() {
        return todaySellings;
    }

    public void setTodaySellings(double todaySellings) {
        this.todaySellings = todaySellings;
    }

    public double getTotalSellings() {
        return totalSellings;
    }

    public void setTotalSellings(double totalSellings) {
        this.totalSellings = totalSellings;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public void setFarmer(Farmer farmer) {
        this.farmer = farmer;
    }
}
