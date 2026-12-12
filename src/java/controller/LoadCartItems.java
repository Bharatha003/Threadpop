/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "LoadCartItems", urlPatterns = {"/LoadCartItems"})
public class LoadCartItems extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        User user = (User) request.getSession().getAttribute("user");

        if (user != null) {

            // Load from DB
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria c = s.createCriteria(Cart.class);
            c.add(Restrictions.eq("user", user));
            try {
                List<Cart> cartList = c.list();

                if (cartList.isEmpty()) {
                    responseObject.addProperty("message", "empty");
                } else {
                    for (Cart cart : cartList) {
                        cart.getProduct().setUser(null);
                        cart.setUser(null);
                    }

                    responseObject.addProperty("status", true);
                    responseObject.add("cartList", gson.toJsonTree(cartList));
                }
            } catch (Exception e) {
                e.printStackTrace();
                responseObject.addProperty("message", "Cart loading failed!");
            } finally {
                s.close();
            }
            
        } else {
            // Load from Session Cart
            ArrayList<Cart> sessionCart = (ArrayList<Cart>) request.getSession().getAttribute("sessionCart");

            if (sessionCart != null) {

                if (sessionCart.isEmpty()) {
                    responseObject.addProperty("message", "empty");
                } else {
                    for (Cart sesCart : sessionCart) {
                        sesCart.getProduct().setUser(null);
                        sesCart.setUser(null);
                    }

                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Cart items successfully loaded");
                    responseObject.add("cartList", gson.toJsonTree(sessionCart));
                }

            } else {
                responseObject.addProperty("message", "empty");
            }

        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);

    }

}
