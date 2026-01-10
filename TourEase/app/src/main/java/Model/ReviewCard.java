package Model;

public class ReviewCard {

    public ReviewCard(String name, String stars, String review, String date) {
        this.name = name;
        this.stars = stars;
        this.review = review;
        this.date = date;
    }

    private String name;
    private String stars;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStars() {
        return stars;
    }

    public void setStars(String stars) {
        this.stars = stars;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    private String date;
    private String review;
}
