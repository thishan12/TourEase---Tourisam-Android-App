package Model;

import java.io.Serializable;

public class HotelCardBeen implements Serializable {

    public String getHname() {
        return hname;
    }

    public void setHname(String hname) {
        this.hname = hname;
    }

    public String getHreviwes() {
        return hreviwes;
    }

    public void setHreviwes(String hreviwes) {
        this.hreviwes = hreviwes;
    }

    public String getHamenities() {
        return hamenities;
    }

    public void setHamenities(String hamenities) {
        this.hamenities = hamenities;
    }

    public String gethPrice() {
        return hPrice;
    }

    public void sethPrice(String hPrice) {
        this.hPrice = hPrice;
    }

    public String getHimgid() {
        return himgid;
    }

    public void setHimgid(String himgid) {
        this.himgid = himgid;
    }

    private String himgid;
    private String hname;
    private String hreviwes;
    private String hamenities;
    private String hPrice;

    public HotelCardBeen(String himgid, String hname, String hreviwes, String hamenities, String hPrice, int id, boolean isSaved) {
        this.himgid = himgid;
        this.hname = hname;
        this.hreviwes = hreviwes;
        this.hamenities = hamenities;
        this.hPrice = hPrice;
        this.id = id;
        this.isSaved = isSaved;
    }

    public int getId() {
        return id;
    }

    public boolean isSaved() {
        return isSaved;
    }

    public void setSaved(boolean saved) {
        isSaved = saved;
    }

    public void setId(int id) {
        this.id = id;
    }

    private int id;
    private boolean isSaved;

}
