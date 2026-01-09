package entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "place_has_users")
public class PlaceHasUsers {

    @EmbeddedId
    private PlaceUserId id;

    @MapsId("placeId")
    @ManyToOne
    @JoinColumn(name = "place_id")
    private Place place;

    @MapsId("userId")
    @ManyToOne
    @JoinColumn(name = "users_id")
    private UserNew user;

    public PlaceHasUsers() {}

    // Getters and setters...

    @Embeddable
    public static class PlaceUserId implements Serializable {
        @Column(name = "place_id")
        private int placeId;

        @Column(name = "users_id")
        private int userId;

        // equals() and hashCode()...
    }

    /**
     * @return the place
     */
    public Place getPlace() {
        return place;
    }

    /**
     * @param place the place to set
     */
    public void setPlace(Place place) {
        this.place = place;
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
}