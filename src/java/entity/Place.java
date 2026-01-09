package entity;

import java.io.Serializable;
import javax.persistence.*;

/**
 * The Place entity class that maps to the place table in the database.
 */
@Entity
@Table(name = "place")
public class Place implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "ticketprice", nullable = false)
    private double ticketPrice;

    // Many-to-one relationship with Image entity
    @ManyToOne
    @JoinColumn(name = "images_id", nullable = false)
    private Image image;

    // Many-to-one relationship with Phone entity
    @ManyToOne
    @JoinColumn(name = "phone_id", nullable = false)
    private Phone phone;

    // Many-to-one relationship with Location entity
    @ManyToOne
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    // Many-to-one relationship with User entity
    @ManyToOne
    @JoinColumn(name = "users_id", nullable = false)
    private UserNew user;

    // Many-to-one relationship with AcStatus entity
    @ManyToOne
    @JoinColumn(name = "ac_status_id", nullable = false)
    private AcStatus acStatus;

    public Place() {}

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

    public double getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(double ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image image) {
        this.image = image;
    }

    public Phone getPhone() {
        return phone;
    }

    public void setPhone(Phone phone) {
        this.phone = phone;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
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
        return "Place{id=" + id + ", name='" + name + "', description='" + description + "', ticketPrice=" + ticketPrice + "}";
    }
}
