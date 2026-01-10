package Model;

import java.io.Serializable;

public class PlacesActCard implements InterfaceRecycler {

    private String date;

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    public String getTickets() {
        return tickets;
    }

    public void setTickets(String tickets) {
        this.tickets = tickets;
    }


    private String time;

    private String code;
    private String total;


    private String tickets;

    private String lat;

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

    private String lng;

    public String getPname() {
        return pname;
    }

    public void setPname(String pname) {
        this.pname = pname;
    }

    public PlacesActCard(String date, String time, String code, String tickets, String total,String pname, String pnumber,String lat, String lng) {
        this.date = date;
        this.time = time;
        this.code = code;
        this.tickets = tickets;
        this.total = total;
        this.lat = lat;
        this.lng = lng;
        this.pname = pname;
        this.pnumber = pnumber;
    }

    private String pname;

    public String getPnumber() {
        return pnumber;
    }

    public void setPnumber(String pnumber) {
        this.pnumber = pnumber;
    }

    private String pnumber;
    @Override
    public int getItemType() {
        return 0;
    }
}
