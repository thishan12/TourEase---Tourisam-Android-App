package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import entity.UserNew;
import entity.Verification;
import java.io.IOException;
import java.io.PrintWriter;
import static java.lang.Math.random;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.HibernateUtil;
import model.Mail;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "Verify", urlPatterns = {"/Verify"})
public class Verify extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String id = req.getParameter("id");
        String email = req.getParameter("email");

        JsonObject job = new JsonObject();
        job.addProperty("status", false);

        System.out.println(id + " " + email);

        Gson gson = new Gson();
        Session session = null;
        Transaction transaction = null;

        try {
            if (!id.isEmpty() && !email.isEmpty()) {

                session = HibernateUtil.getSessionFactory().openSession();
                transaction = session.beginTransaction();

                UserNew user = (UserNew) session.createCriteria(UserNew.class)
                        .add(Restrictions.eq("firebaseId", id))
                        .uniqueResult();

                if (user == null) {
                    UserNew newUser = new UserNew();
                    newUser.setFirebaseId(id);
                    session.save(newUser);
                    session.flush();

                    user = (UserNew) session.createCriteria(UserNew.class)
                            .add(Restrictions.eq("firebaseId", id))
                            .uniqueResult();
                }

                Verification veri = (Verification) session.createCriteria(Verification.class)
                        .add(Restrictions.eq("user", user))
                        .uniqueResult();

                Random random = new Random();
                int code = 100_000 + random.nextInt(900_000);

                if (veri != null) {
                    veri.setVerifiedStatus(String.valueOf(code));
                    session.merge(veri); // Correct way to update
                } else {
                    Verification ver = new Verification();
                    ver.setUser(user);
                    ver.setVerifiedStatus(String.valueOf(code));
                    session.save(ver);
                }

                Mail.sendMail(email, "Your Verification Code", String.valueOf(code));

                transaction.commit();
                job.addProperty("status", true);
            }

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            job.addProperty("content", "There is An Error: " + e.getMessage());
        } finally {
            if (session != null) {
                session.close();
            }
        }

        resp.setContentType("application/json");
        resp.getWriter().write(gson.toJson(job));
    }
}
