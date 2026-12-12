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
import java.util.Iterator;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "RemoveAllFromCart", urlPatterns = {"/RemoveAllFromCart"})
public class RemoveAllFromCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        Transaction tr = s.beginTransaction();            
        
        User user = (User) request.getSession().getAttribute("user");

        if (user != null) {
            // Logged User
            Criteria c = s.createCriteria(Cart.class);
            c.add(Restrictions.eq("user", user));

            List<Cart> cartList = c.list();

            if (!cartList.isEmpty()) {

                for (Cart cart : cartList) {
                    s.delete(cart);
                }
                tr.commit();

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "All Cart items Successfully Removed");

            } else {
                responseObject.addProperty("message", "There are no products in your Cart!");
            }

        } else {
            // Guest User
            HttpSession ses = request.getSession();

            if (ses.getAttribute("sessionCart") != null) {

                ArrayList<Cart> sessionList = (ArrayList<Cart>) ses.getAttribute("sessionCart");

                // Stackoverflaw(ConcurrentModificationException)
                for (Iterator<Cart> iterator = sessionList.iterator(); iterator.hasNext();) {
                    Cart cart = iterator.next();
                    if (cart != null) {
                        iterator.remove();
                    }
                }

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "All Cart items Successfully Removed");

            } else {
                responseObject.addProperty("message", "There are no products in your Cart!");
            }

        }

        s.close();
        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);

    }

}
