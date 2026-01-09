package entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "hotel_has_users")
public class HotelHasUsers {

    /**
     * @return the hotel
     */
    public Hotel getHotel() {
        return hotel;
    }

    /**
     * @param hotel the hotel to set
     */
    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }

    /**
     * @return the user
     */
    public UserNew getUser() {
        return user;
    }

    /**
     * @param user the user to set
     */
    public void setUser(UserNew user) {
        this.user = user;
    }

    @EmbeddedId
    private HotelUserId id;

    @MapsId("hotelId")
    @ManyToOne
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;

    @MapsId("userId")
    @ManyToOne
    @JoinColumn(name = "users_id")
    private UserNew user;

    public HotelHasUsers() {}

    // Getters and setters...

    @Embeddable
    public static class HotelUserId implements Serializable {
        @Column(name = "hotel_id")
        private int hotelId;

        @Column(name = "users_id")
        private int userId;

        // equals() and hashCode()...
    }
}