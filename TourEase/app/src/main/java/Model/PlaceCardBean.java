package Model;

import java.io.Serializable;

public class PlaceCardBean implements Serializable {

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getImgId() {
        return imgId;
    }

    public void setImgId(String imgId) {
        this.imgId = imgId;
    }




    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    private int id;

    public boolean isSaved() {
        return isSaved;
    }

    public PlaceCardBean(int id, boolean isSaved, String imgId, String name, String location) {
        this.id = id;
        this.isSaved = isSaved;
        this.imgId = imgId;
        this.name = name;
        this.location = location;
    }

    public void setSaved(boolean saved) {
        isSaved = saved;
    }

    private boolean isSaved;

    private String imgId;
    private String name;
    private String location;
}
