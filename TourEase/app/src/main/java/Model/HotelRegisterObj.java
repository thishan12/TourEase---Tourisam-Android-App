package Model;

import java.io.Serializable;

public class HotelRegisterObj implements Serializable {

    private String id;
    private String title;
    private String description;

    private String price;
    private String phone;
    private String uri;

    private String lat;
    private String lng;

    public String getAme() {
        return ame;
    }

    public void setAme(String ame) {
        this.ame = ame;
    }

    private String ame;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public String getLng() {
        return lng;
    }

    public void setLng(String lng) {
        this.lng = lng;
    }

    public HotelRegisterObj(String id, String title, String description,String ame, String price, String phone, String uri, String lat, String lng) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.phone = phone;
        this.uri = uri;
        this.lat = lat;
        this.lng = lng;
        this.ame = ame;
    }
}
