package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.UserNew;
import entity.Verification;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;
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

@WebServlet(name = "Verifycode", urlPatterns = {"/Verifycode"})
public class Verifycode extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String id = req.getParameter("id");
        String code = req.getParameter("code");

        System.out.println(code +" "+ id);
        JsonObject job = new JsonObject();
        job.addProperty("status", false);

        Gson gson = new Gson();
        Session session = null;
        Transaction transaction = null;

        try {
            if (!id.isEmpty() && !code.isEmpty()) {

                session = HibernateUtil.getSessionFactory().openSession();
                transaction = session.beginTransaction();

                UserNew user = (UserNew) session.createCriteria(UserNew.class)
                        .add(Restrictions.eq("firebaseId", id))
                        .uniqueResult();

                Verification veri = (Verification) session.createCriteria(Verification.class)
                        .add(Restrictions.eq("user", user))
                        .add(Restrictions.eq("verifiedStatus", code))
                        .uniqueResult();

                if (veri == null) {
                    job.addProperty("content", "There is An Error: ");
                } else {

                    veri.setVerifiedStatus("Verified");
                    session.merge(veri);

                    job.addProperty("status", true);
                }

                transaction.commit();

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
