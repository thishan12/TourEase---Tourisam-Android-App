package Model;

public class Carousal {

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getGif() {
        return gif;
    }

    public void setGif(int gif) {
        this.gif = gif;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getButton() {
        return button;
    }

    public void setButton(String button) {
        this.button = button;
    }

    public Carousal(String title, int gif, String description, String button) {
        this.title = title;
        this.gif = gif;
        this.description = description;
        this.button = button;
    }

    private String title;
    private int gif;

    private String description;

    private String button;
}
