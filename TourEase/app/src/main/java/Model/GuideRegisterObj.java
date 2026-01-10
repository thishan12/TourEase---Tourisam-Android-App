package Model;

import java.io.Serializable;

public class GuideRegisterObj implements Serializable {

    private String id;
    private String title;
    private String description;

    private String price;

    public GuideRegisterObj(String id, String title, String description, String price, String phone, String uri, String language, String district) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.phone = phone;
        this.uri = uri;
        this.language = language;
        this.district = district;
    }

    private String phone;
    private String uri;

    private String language;
    private String district;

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

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }
}
