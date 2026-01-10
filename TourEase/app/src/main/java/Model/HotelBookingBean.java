package Model;

public class HotelBookingBean {

    private String image;
    private String name;
    private String onb;

    public String getNumber() {
        return number;
    }

    public String getSc() {
        return sc;
    }

    public void setSc(String sc) {
        this.sc = sc;
    }

    public HotelBookingBean(String image, String name, String onb, String number, String rooms, String out, String sc) {
        this.image = image;
        this.name = name;
        this.onb = onb;
        this.number = number;
        this.rooms = rooms;
        this.out = out;
        this.sc = sc;
    }

    private String sc;


    public void setNumber(String number) {
        this.number = number;
    }

    private String number;

    public String getRooms() {
        return rooms;
    }

    public void setRooms(String rooms) {
        this.rooms = rooms;
    }

    private String rooms;

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getOnb() {
        return onb;
    }

    public void setOnb(String onb) {
        this.onb = onb;
    }

    public String getOut() {
        return out;
    }

    public void setOut(String out) {
        this.out = out;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    private String out;

}
