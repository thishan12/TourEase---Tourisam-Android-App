package entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "travel_guide_has_users")
public class TravelGuideHasUsers {

    @EmbeddedId
    private TravelGuideUserId id;

    @MapsId("travelGuideId")
    @ManyToOne
    @JoinColumn(name = "travel_guide_id")
    private TravelGuide travelGuide;

    @MapsId("userId")
    @ManyToOne
    @JoinColumn(name = "users_id")
    private UserNew user;

    public TravelGuideHasUsers() {}

    // Getters and setters...

    @Embeddable
    public static class TravelGuideUserId implements Serializable {
        @Column(name = "travel_guide_id")
        private int travelGuideId;

        @Column(name = "users_id")
        private int userId;

        // equals() and hashCode()...
    }

    /**
     * @return the travelGuide
     */
    public TravelGuide getTravelGuide() {
        return travelGuide;
    }

    /**
     * @param travelGuide the travelGuide to set
     */
    public void setTravelGuide(TravelGuide travelGuide) {
        this.travelGuide = travelGuide;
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