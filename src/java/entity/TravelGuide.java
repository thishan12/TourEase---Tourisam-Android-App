package entity;

import java.io.Serializable;
import javax.persistence.*;

/**
 * The TravelGuide entity class that maps to the travel_guide table in the database.
 */
@Entity
@Table(name = "travel_guide")
public class TravelGuide implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "price", nullable = false)
    private double price;

    // Many-to-one relationship with Language entity
    @ManyToOne
    @JoinColumn(name = "languages_id", nullable = false)
    private Language language;

    // Many-to-one relationship with District entity
    @ManyToOne
    @JoinColumn(name = "destricts_id", nullable = false)
    private District district;

    // Many-to-one relationship with Phone entity
    @ManyToOne
    @JoinColumn(name = "phone_id", nullable = false)
    private Phone phone;

    // Many-to-one relationship with User entity
    @ManyToOne
    @JoinColumn(name = "users_id", nullable = false)
    private UserNew user;

    // Many-to-one relationship with AcStatus entity
    @ManyToOne
    @JoinColumn(name = "ac_status_id", nullable = false)
    private AcStatus acStatus;

    public TravelGuide() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language language) {
        this.language = language;
    }

    public District getDistrict() {
        return district;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public Phone getPhone() {
        return phone;
    }

    public void setPhone(Phone phone) {
        this.phone = phone;
    }

    public UserNew getUser() {
        return user;
    }

    public void setUser(UserNew user) {
        this.user = user;
    }

    public AcStatus getAcStatus() {
        return acStatus;
    }

    public void setAcStatus(AcStatus acStatus) {
        this.acStatus = acStatus;
    }

    @Override
    public String toString() {
        return "TravelGuide{id=" + id + ", name='" + name + "', description='" + description + "', price=" + price + "}";
    }
}
