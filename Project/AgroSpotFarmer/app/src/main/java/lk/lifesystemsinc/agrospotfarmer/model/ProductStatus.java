package lk.lifesystemsinc.agrospotfarmer.model;

public class ProductStatus {

    private String pStatusId;
    private String pStatusName;

    public ProductStatus() {
    }

    public ProductStatus(String pStatusId, String pStatusName) {

        this.pStatusId = pStatusId;
        this.pStatusName = pStatusName;

    }


    public String getpStatusId() {
        return pStatusId;
    }

    public void setpStatusId(String pStatusId) {
        this.pStatusId = pStatusId;
    }

    public String getpStatusName() {
        return pStatusName;
    }

    public void setpStatusName(String pStatusName) {
        this.pStatusName = pStatusName;
    }
}
