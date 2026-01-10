package Model;

public class EventActCard implements InterfaceRecycler{
    @Override
    public int getItemType() {
        return 3;
    }

    private String edate;

    public String getEtime() {
        return etime;
    }

    public void setEtime(String etime) {
        this.etime = etime;
    }

    public String getEdate() {
        return edate;
    }

    public void setEdate(String edate) {
        this.edate = edate;
    }

    public String getEname() {
        return ename;
    }

    public void setEname(String ename) {
        this.ename = ename;
    }

    public String getEcode() {
        return ecode;
    }


    public EventActCard(String edate, String etime, String ename, String ecode, String etotal, String etickets, String enumber, String edatentime,String lat, String lng) {
        this.edate = edate;
        this.etime = etime;
        this.ename = ename;
        this.ecode = ecode;
        this.etotal = etotal;
        this.etickets = etickets;
        this.enumber = enumber;
        this.edatentime = edatentime;
        this.lat = lat;
        this.lng = lng;
    }

    public void setEcode(String ecode) {
        this.ecode = ecode;
    }

    public String getEtickets() {
        return etickets;
    }

    public void setEtickets(String etickets) {
        this.etickets = etickets;
    }

    public String getEtotal() {
        return etotal;
    }

    public void setEtotal(String etotal) {
        this.etotal = etotal;
    }


    public String getEnumber() {
        return enumber;
    }

    public void setEnumber(String enumber) {
        this.enumber = enumber;
    }

    public String getEdatentime() {
        return edatentime;
    }

    public void setEdatentime(String edatentime) {
        this.edatentime = edatentime;
    }

    private String etime;
    private String ename;
    private String ecode;
    private String etickets;
    private String etotal;

    private String enumber;
    private String edatentime;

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

}
