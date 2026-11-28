/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "LoadAddressData", urlPatterns = {"/LoadAddressData"})
public class LoadAddressData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        JsonObject responseJsonObject = new JsonObject();
        responseJsonObject.addProperty("status", false);
        Gson gson = new Gson();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        User user = (User) request.getSession().getAttribute("user");

        Criteria c = s.createCriteria(Address.class);
        c.addOrder(Order.desc("id"));
        c.add(Restrictions.eq("user", user));
        List<Address> addressList = c.list();

        if (addressList.isEmpty()) {
            responseJsonObject.addProperty("message", "empty");
        } else {
            for (Address ads : addressList) {
                ads.setUser(null);
            }
            
            responseJsonObject.add("addressList", gson.toJsonTree(addressList));
            System.out.println(gson.toJson(responseJsonObject));
            responseJsonObject.addProperty("status", true);
        }

        String toJson = gson.toJson(responseJsonObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
        s.close();

    }

}
