package entity;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "destricts")
public class District implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "district", nullable = false, length = 100)
    private String district;

    public District() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    @Override
    public String toString() {
        return "District{id=" + id + ", district='" + district + "'}";
    }
}