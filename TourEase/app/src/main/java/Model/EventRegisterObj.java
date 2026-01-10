package Model;

import java.io.Serializable;

public class EventRegisterObj implements Serializable {

    private String id;
    private String title;
    private String description;

    private String price;
    private String phone;
    private String uri;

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

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDatentime() {
        return datentime;
    }

    public void setDatentime(String datentime) {
        this.datentime = datentime;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getLng() {
        return lng;
    }

    public void setLng(String lng) {
        this.lng = lng;
    }

    public EventRegisterObj(String title, String id, String description, String price, String phone, String uri, String datentime, String venue, String lat, String lng) {
        this.title = title;
        this.id = id;
        this.description = description;
        this.price = price;
        this.phone = phone;
        this.uri = uri;
        this.datentime = datentime;
        this.venue = venue;
        this.lat = lat;
        this.lng = lng;
    }

    private String datentime;

    private String venue;
    private String lat;
    private String lng;
}
