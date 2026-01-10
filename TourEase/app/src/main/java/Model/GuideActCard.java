package Model;

public class GuideActCard implements InterfaceRecycler{
    @Override
    public int getItemType() {
        return 2;
    }

    private String gname;

    public String getGnumber() {
        return gnumber;
    }

    public void setGnumber(String gnumber) {
        this.gnumber = gnumber;
    }

    public String getGname() {
        return gname;
    }

    public void setGname(String gname) {
        this.gname = gname;
    }

    public String getGdate() {
        return gdate;
    }

    public void setGdate(String gdate) {
        this.gdate = gdate;
    }

    public String getGtime() {
        return gtime;
    }

    public void setGtime(String gtime) {
        this.gtime = gtime;
    }

    public String getGbookeddate() {
        return gbookeddate;
    }

    public void setGbookeddate(String gbookeddate) {
        this.gbookeddate = gbookeddate;
    }

    public String getGcode() {
        return gcode;
    }

    public void setGcode(String gcode) {
        this.gcode = gcode;
    }

    public String getGprice() {
        return gprice;
    }

    public void setGprice(String gprice) {
        this.gprice = gprice;
    }

    private String gnumber;
    private String gdate;
    private String gtime;
    private String gbookeddate;
    private String gcode;

    private String gprice;

    public GuideActCard(String gnumber, String gname, String gtime, String gdate, String gbookeddate, String gcode, String gprice) {
        this.gnumber = gnumber;
        this.gname = gname;
        this.gtime = gtime;
        this.gdate = gdate;
        this.gbookeddate = gbookeddate;
        this.gcode = gcode;
        this.gprice = gprice;
    }
}
