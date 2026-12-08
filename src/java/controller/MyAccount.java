/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "MyAccount", urlPatterns = {"/MyAccount"})
public class MyAccount extends HttpServlet {

    // Search User Details
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession ses = request.getSession(false);
        if (ses != null && ses.getAttribute("user") != null) {

            User user = (User) ses.getAttribute("user");
            JsonObject responseObject = new JsonObject();
            responseObject.addProperty("firstName", user.getFirst_name());
            responseObject.addProperty("lastName", user.getLast_name());
            responseObject.addProperty("mobile", user.getMobile());
            responseObject.addProperty("email", user.getEmail());
            responseObject.addProperty("password", user.getPassword());

            String since = new SimpleDateFormat("yyyy-MM-dd").format(user.getCreated_at());
            responseObject.addProperty("since", since);

            Gson gson = new Gson();
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria c = s.createCriteria(Address.class);
            c.addOrder(Order.desc("id"));
            c.add(Restrictions.eq("user", user));
            if (!c.list().isEmpty()) {
                List<Address> addressList = c.list();
                responseObject.add("addressList", gson.toJsonTree(addressList));
            } else {
                responseObject.addProperty("message", "empty");
            }

            String toJson = gson.toJson(responseObject);
            response.setContentType("application/json");
            response.getWriter().write(toJson);
            s.close();

        }

    }

    // Save or Update User Details
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject userData = gson.fromJson(request.getReader(), JsonObject.class);

        String firstName = userData.get("firstName").getAsString();
        String lastName = userData.get("lastName").getAsString();
        String email = userData.get("email").getAsString();
        String mobile = userData.get("mobile").getAsString();
        String lineOne = userData.get("lineOne").getAsString();
        String lineTwo = userData.get("lineTwo").getAsString();
        String postalCode = userData.get("postalCode").getAsString();
        int cityId = userData.get("cityId").getAsInt();
        String currentPassword = userData.get("currentPassword").getAsString();
        String newPassword = userData.get("newPassword").getAsString();
        String confirmPassword = userData.get("confirmPassword").getAsString();
        System.out.println(cityId);
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        //Validations
        if (firstName.isEmpty()) {
            responseObject.addProperty("message", "Please enter your First Name!");
        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message", "Please enter your Last Name!");
        } else if (email.isEmpty()) {
            responseObject.addProperty("message", "Please enter your Email!");
        } else if (mobile.isEmpty()) {
            responseObject.addProperty("message", "Please enter your Mobile Number!");
        } else if (!Util.isMobileValid(mobile)) {
            responseObject.addProperty("message", "Please enter Valid Mobile Number!");
        } else if (lineOne.isEmpty()) {
            responseObject.addProperty("message", "Please enter your Address Line 1 !");
        } else if (lineTwo.isEmpty()) {
            responseObject.addProperty("message", "Please enter your Address Line 2 !");
        } else if (postalCode.isEmpty()) {
            responseObject.addProperty("message", "Please enter your Postal Code!");
        } else if (!Util.isCodeValid(postalCode)) {
            responseObject.addProperty("message", "Please enter a valid Postal Code!");
        } else if (cityId == 0) {
            responseObject.addProperty("message", "Please select your City!");
        } else if (currentPassword.isEmpty()) {
            responseObject.addProperty("message", "Please select your Current Password!");
        } else if (!newPassword.isEmpty() && !Util.isPasswordValid(newPassword)) {
            responseObject.addProperty("message", "Your password must contains at least letter,"
                    + " number with minimum eight characters long!");
        } else if (!newPassword.isEmpty() && newPassword.equals(currentPassword)) {
            responseObject.addProperty("message", "Your New Password cannot be the same as Current Password!");
        } else if (!confirmPassword.isEmpty() && !Util.isPasswordValid(confirmPassword)) {
            responseObject.addProperty("message", "The password must contains at least letter,"
                    + " number with minimum eight characters long!");
        } else if (!confirmPassword.equals(newPassword)) {
            responseObject.addProperty("message", "Your Confirmed Password does not match with entered New Password!");
        } else {
            HttpSession ses = request.getSession();
            if (ses.getAttribute("user") != null) {
                User u = (User) ses.getAttribute("user");

                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session s = sf.openSession();

                Criteria c = s.createCriteria(User.class);
                c.add(Restrictions.eq("email", u.getEmail()));
                if (!c.list().isEmpty()) {
                    User u1 = (User) c.list().get(0);
                    u1.setFirst_name(firstName);
                    u1.setLast_name(lastName);
                    u1.setEmail(email);
                    u1.setMobile(mobile);

                    if (!confirmPassword.isEmpty()) {
                        u1.setPassword(confirmPassword);
                    } else {
                        u1.setPassword(currentPassword);
                    }

                    City city = (City) s.load(City.class, cityId);

                    Criteria c1 = s.createCriteria(Address.class);
                    c1.addOrder(Order.desc("id"));
                    c1.add(Restrictions.eq("user", u1));
                    c1.add(Restrictions.eq("line1", lineOne.trim()).ignoreCase());
                    c1.add(Restrictions.eq("line2", lineTwo.trim()).ignoreCase());
                    c1.add(Restrictions.eq("postal_code", postalCode.trim()));
                    c1.add(Restrictions.eq("city", city));

                    List<Address> list = c1.list();

                    if (!list.isEmpty()) {
                        //Duplicate Address
                        Address address = list.get(0);
                        address.setLine1(lineOne);
                        address.setLine2(lineTwo);
                        address.setPostal_code(postalCode);
                        address.setCity(city);

                        s.saveOrUpdate(address);
                    } else {
                        //New Address
                        Address address = new Address();
                        address.setLine1(lineOne);
                        address.setLine2(lineTwo);
                        address.setPostal_code(postalCode);
                        address.setCity(city);
                        address.setUser(u1);

                        s.save(address);
                    }

                    ses.setAttribute("user", u1);
                    s.merge(u1);

                    s.beginTransaction().commit();
                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "success");
                    s.close();

                }
            }
        }

        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);

    }

}
