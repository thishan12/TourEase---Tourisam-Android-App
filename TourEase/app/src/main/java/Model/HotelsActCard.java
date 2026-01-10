package Model;

import java.io.Serializable;

public class HotelsActCard  implements InterfaceRecycler {

    private String date;

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getOnboardingdatentime() {
        return onboardingdatentime;
    }

    public void setOnboardingdatentime(String onboardingdatentime) {
        this.onboardingdatentime = onboardingdatentime;
    }

    public String getOutdatentime() {
        return outdatentime;
    }

    public void setOutdatentime(String outdatentime) {
        this.outdatentime = outdatentime;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getRoomno() {
        return roomno;
    }

    public void setRoomno(String roomno) {
        this.roomno = roomno;
    }

    public String getSecretCode() {
        return secretCode;
    }

    public void setSecretCode(String secretCode) {
        this.secretCode = secretCode;
    }

    public String getMap() {
        return map;
    }

    public void setMap(String map) {
        this.map = map;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    private String time;

    private String onboardingdatentime;
    private String outdatentime;
    private String details;
    private String roomno;





    private String secretCode;
    private String map;

    public HotelsActCard(String date, String time, String onboardingdatentime, String details, String outdatentime, String roomno, String secretCode, String map, String hotelnumber, String total, String hotelname) {
        this.date = date;
        this.time = time;
        this.onboardingdatentime = onboardingdatentime;
        this.details = details;
        this.outdatentime = outdatentime;
        this.roomno = roomno;
        this.secretCode = secretCode;
        this.map = map;
        this.hotelnumber = hotelnumber;
        this.total = total;
        this.hotelname = hotelname;
    }

    private String total;

    private String hotelname;

    public String getHotelname() {
        return hotelname;
    }

    public void setHotelname(String hotelname) {
        this.hotelname = hotelname;
    }

    public String getHotelnumber() {
        return hotelnumber;
    }

    public void setHotelnumber(String hotelnumber) {
        this.hotelnumber = hotelnumber;
    }

    private String hotelnumber;
    @Override
    public int getItemType() {
        return 1;
    }
}
