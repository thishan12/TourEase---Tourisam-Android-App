package entity;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "verify_table")
public class Verification implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "verified_status", nullable = false, length = 45)
    private String verifiedStatus;

    @ManyToOne
    @JoinColumn(name = "users_id", nullable = false)
    private UserNew user;

    public Verification() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getVerifiedStatus() {
        return verifiedStatus;
    }

    public void setVerifiedStatus(String verifiedStatus) {
        this.verifiedStatus = verifiedStatus;
    }

    public UserNew getUser() {
        return user;
    }

    public void setUser(UserNew user) {
        this.user = user;
    }

    @Override
    public String toString() {
        return "Verification{id=" + id + ", verifiedStatus='" + verifiedStatus + "', user=" + user + "}";
    }
}
