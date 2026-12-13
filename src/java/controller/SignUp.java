/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Status;
import hibernate.User;
import hibernate.UserType;
import java.io.IOException;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Mail;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "SignUp", urlPatterns = {"/SignUp"})
public class SignUp extends HttpServlet {

    private static final int USER_TYPE_USER = 1;
    private static final int STATUS_ACTIVE = 1;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject user = gson.fromJson(request.getReader(), JsonObject.class);
        String firstName = user.get("firstName").getAsString();
        String lastName = user.get("lastName").getAsString();
        final String email = user.get("email").getAsString();
        String password = user.get("password").getAsString();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (firstName.isEmpty()) {
            responseObject.addProperty("message", "Please enter your First Name!");
        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message", "Please enter your Last Name!");
        } else if (email.isEmpty()) {
            responseObject.addProperty("message", "Please enter your Email");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Please enter a valid Email!");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message", "Please enter your Password!");
        } else if (!Util.isPasswordValid(password)) {
            responseObject.addProperty("message", "The password must contains at least letter,"
                    + " number with minimum eight characters long!");
        } else {

            SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
            Session s = sessionFactory.openSession();

            UserType userType = (UserType) s.get(UserType.class, SignUp.USER_TYPE_USER);
            Status status = (Status) s.get(Status.class, SignUp.STATUS_ACTIVE);

            Criteria criteria = s.createCriteria(User.class);

            criteria.add(Restrictions.eq("email", email));

            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("message", "Another User already exists with this Email!");
            } else {
                User u1 = new User();
                u1.setFirst_name(firstName);
                u1.setLast_name(lastName);
                u1.setEmail(email);
                u1.setPassword(password);

                final String verificationCode = Util.generateCode();
                u1.setVerification(verificationCode);

                u1.setCreated_at(new Date());
                u1.setUser_type(userType);
                u1.setStatus(status);

                s.save(u1);
                s.beginTransaction().commit();

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Mail.sendMail(email,
                                "THREADPOP - Verification Code",
                                "<div style=\"max-width:420px;margin:0 auto;padding:32px;font-family:Arial,sans-serif;"
                                + "text-align:center;border:1px solid #eee;border-top:6px solid #FFC107;border-radius:8px;\">"
                                + "<h2 style=\"margin:0 0 8px;color:#222;\">THREADPOP</h2>"
                                + "<p style=\"color:#666;margin:0 0 24px;\">Your verification code is</p>"
                                + "<div style=\"font-size:32px;font-weight:bold;letter-spacing:6px;color:#222;"
                                + "background:#FFF8DC;padding:14px;border-radius:8px;\">" + verificationCode + "</div>"
                                + "<p style=\"color:#999;font-size:12px;margin:24px 0 0;\">&copy; 2025 THREADPOP</p>"
                                + "</div>");
                    }
                }).start();

                HttpSession ses = request.getSession();
                ses.setAttribute("email", email);

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "success");
            }

            s.close();
        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }

}
