package Model;

import java.util.List;

public class TourGuideCard {

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImgId() {
        return imgId;
    }

    public String getBirth() {
        return birth;
    }

    public void setBirth(String birth) {
        this.birth = birth;
    }

    public String getLanguages() {
        return language;
    }

    public void setLanguages(String languages) {
        this.language = languages;
    }

    public String getReviews() {
        return reviews;
    }

    public void setReviews(String reviews) {
        this.reviews = reviews;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    private int id;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setImgId(String imgId) {
        this.imgId = imgId;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    private String imgId;
    private String name;
    private String birth;
    private String language;

    private String reviews;
    private String location;
    private boolean isSaved;

    public TourGuideCard(int id, String imgId, String name, String birth, String languages, String reviews, boolean isSaved) {
        this.id = id;
        this.imgId = imgId;
        this.name = name;
        this.birth = birth;
        this.language = languages;
        this.reviews = reviews;
        this.isSaved = isSaved;
    }

    public boolean isSaved() {
        return isSaved;
    }

    public void setSaved(boolean saved) {
        isSaved = saved;
    }
}
