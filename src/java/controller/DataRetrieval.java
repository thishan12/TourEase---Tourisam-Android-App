package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import entity.*;
import model.HibernateUtil;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import model.HibernateCacheUtil;

@WebServlet(name = "DataRetrieval", urlPatterns = {"/DataRetrieval"})
public class DataRetrieval extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        System.out.println("Requesting");
        String userId = req.getParameter("id");
        System.out.println(userId);
        Gson gson = new Gson();
        JsonObject responseJson = new JsonObject();

        Session session = null;
        Transaction transaction = null;

        try {

            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();

            AcStatus ac = (AcStatus) session.createCriteria(AcStatus.class).add(Restrictions.eq("id", 1)).uniqueResult();

            UserNew user = (UserNew) session.createCriteria(UserNew.class).add(Restrictions.eq("firebaseId", userId)).uniqueResult();

            List<Place> places = session.createCriteria(Place.class)
                    .add(Restrictions.eq("acStatus", ac))
                    .list();

            JsonArray placesArray = new JsonArray();
            for (Place place : places) {
                JsonObject placeJson = new JsonObject();
                placeJson.addProperty("id", place.getId());
                placeJson.addProperty("name", place.getName());
                placeJson.addProperty("description", place.getDescription());
                placeJson.addProperty("ticketPrice", place.getTicketPrice());
                placeJson.add("image", gson.toJsonTree(place.getImage()));
                placeJson.add("phone", gson.toJsonTree(place.getPhone()));
                placeJson.add("location", gson.toJsonTree(place.getLocation()));

                Criteria placeHasUserCriteria = session.createCriteria(PlaceHasUsers.class);
                placeHasUserCriteria.add(Restrictions.eq("place", place));
                placeHasUserCriteria.add(Restrictions.eq("user", user));
                boolean isWatchlisted = !placeHasUserCriteria.list().isEmpty();
                placeJson.addProperty("watchlist", isWatchlisted);

                placesArray.add(placeJson);
            }

            List<Hotel> hotels = session.createCriteria(Hotel.class)
                  .add(Restrictions.eq("acStatus", ac))
                    .list();
            JsonArray hotelsArray = new JsonArray();
            for (Hotel hotel : hotels) {
                JsonObject hotelJson = new JsonObject();
                hotelJson.addProperty("id", hotel.getId());
                hotelJson.addProperty("name", hotel.getName());
                hotelJson.addProperty("amenities", hotel.getAmenities());
                hotelJson.addProperty("price", hotel.getPrice());
                hotelJson.add("image", gson.toJsonTree(hotel.getImage()));
                hotelJson.add("phone", gson.toJsonTree(hotel.getPhone()));
                hotelJson.add("location", gson.toJsonTree(hotel.getLocation()));
                Criteria hotelHasUserCriteria = session.createCriteria(HotelHasUsers.class);
                hotelHasUserCriteria.add(Restrictions.eq("hotel", hotel));
                hotelHasUserCriteria.add(Restrictions.eq("user", user));
                boolean isWatchlisted = !hotelHasUserCriteria.list().isEmpty();
                hotelJson.addProperty("watchlist", isWatchlisted);

                hotelsArray.add(hotelJson);
            }

            List<Event> events = session.createCriteria(Event.class)
                    .add(Restrictions.eq("acStatus", ac))
                    .list();
            JsonArray eventsArray = new JsonArray();
            for (Event event : events) {
                JsonObject eventJson = new JsonObject();
                eventJson.addProperty("id", event.getId());
                eventJson.addProperty("name", event.getName());
                eventJson.addProperty("description", event.getDescription());
                eventJson.addProperty("venue", event.getVenue());
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String formattedDate = sdf.format(event.getDateTime());
                eventJson.addProperty("dateTime", formattedDate);
                eventJson.addProperty("price", event.getPrice());
                eventJson.add("phone", gson.toJsonTree(event.getPhone()));
                eventJson.add("location", gson.toJsonTree(event.getLocation()));

                Criteria eventHasUserCriteria = session.createCriteria(EventHasUsers.class);
                eventHasUserCriteria.add(Restrictions.eq("event", event));
                eventHasUserCriteria.add(Restrictions.eq("user", user));
                boolean isWatchlisted = !eventHasUserCriteria.list().isEmpty();
                eventJson.addProperty("watchlist", isWatchlisted);

                eventsArray.add(eventJson);
            }

            List<TravelGuide> travelGuides = session.createCriteria(TravelGuide.class)
                    .add(Restrictions.eq("acStatus", ac))
                    .list();
            JsonArray travelGuidesArray = new JsonArray();
            for (TravelGuide guide : travelGuides) {
                JsonObject guideJson = new JsonObject();
                guideJson.addProperty("id", guide.getId());
                guideJson.addProperty("name", guide.getName());
                guideJson.addProperty("description", guide.getDescription());
                guideJson.addProperty("price", String.valueOf(guide.getPrice()));
                guideJson.add("language", gson.toJsonTree(guide.getLanguage()));
                guideJson.add("district", gson.toJsonTree(guide.getDistrict()));
                guideJson.add("phone", gson.toJsonTree(guide.getPhone()));

                Criteria guideHasUserCriteria = session.createCriteria(TravelGuideHasUsers.class);
                guideHasUserCriteria.add(Restrictions.eq("travelGuide", guide));
                guideHasUserCriteria.add(Restrictions.eq("user", user));
                boolean isWatchlisted = !guideHasUserCriteria.list().isEmpty();
                guideJson.addProperty("watchlist", isWatchlisted);

                travelGuidesArray.add(guideJson);
            }

            transaction.commit();

            responseJson.addProperty("status", true);
            responseJson.add("places", placesArray);
            responseJson.add("hotels", hotelsArray);
            responseJson.add("events", eventsArray);
            responseJson.add("travelGuides", travelGuidesArray);

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            responseJson.addProperty("status", false);
            responseJson.addProperty("message", "Error retrieving data: " + e.getMessage());
        } finally {
            if (session != null) {
                session.close();
            }
        }

        resp.setContentType("application/json");
        resp.getWriter().write(gson.toJson(responseJson));
    }
}
