package entity;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "ac_status")
public class AcStatus implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "status", nullable = false, length = 45)
    private String status;

    public AcStatus() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "AcStatus{id=" + id + ", status='" + status + "'}";
    }
}
