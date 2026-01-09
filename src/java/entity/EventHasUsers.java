package entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "event_has_users")
public class EventHasUsers {

    @EmbeddedId
    private EventUserId id;

    @MapsId("eventId")
    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @MapsId("userId")
    @ManyToOne
    @JoinColumn(name = "users_id")
    private UserNew user;

    public EventHasUsers() {}

    // Getters
    public Event getEvent() { return event; }
    public UserNew getUser() { return user; }

    // Setters
    public void setEvent(Event event) { this.event = event; }
    public void setUser(UserNew user) { this.user = user; }

    @Embeddable
    public static class EventUserId implements Serializable {
        @Column(name = "event_id")
        private int eventId;

        @Column(name = "users_id")
        private int userId;

        public EventUserId() {}

        public EventUserId(int eventId, int userId) {
            this.eventId = eventId;
            this.userId = userId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            EventUserId that = (EventUserId) o;
            return eventId == that.eventId && userId == that.userId;
        }

        @Override
        public int hashCode() {
            return Objects.hash(eventId, userId);
        }
    }
}