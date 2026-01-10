package Model;

public class EventCardBeen {

    public String getImgId() {
        return imgId;
    }

    public void setImgId(String imgId) {
        this.imgId = imgId;
    }

    public String getParticipents() {
        return participents;
    }

    public void setParticipents(String participents) {
        this.participents = participents;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isSaved() {
        return isSaved;
    }

    public void setSaved(boolean saved) {
        isSaved = saved;
    }

    private int id;

    public EventCardBeen(int id, boolean isSaved, String imgId, String participents, String title, String date) {
        this.id = id;
        this.isSaved = isSaved;
        this.imgId = imgId;
        this.participents = participents;
        this.title = title;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    private boolean isSaved;
    private String imgId;
    private String participents;
    private String title;
    private String date;


}
