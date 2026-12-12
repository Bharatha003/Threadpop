/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.util.ArrayList;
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
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "RemoveFromCart", urlPatterns = { "/RemoveFromCart" })
public class RemoveFromCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String prId = request.getParameter("prId");

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (!Util.isInteger(prId)) {
            responseObject.addProperty("message", "Invalid product Id!");
        } else {

            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            Transaction tr = s.beginTransaction();                
            
            Product product = (Product) s.get(Product.class, Integer.valueOf(prId));

            if (product == null) {
                responseObject.addProperty("message", "Product not found!");
            } else {
                User user = (User) request.getSession().getAttribute("user");

                if (user != null) {
                    // Logged User
                    Criteria c = s.createCriteria(Cart.class);
                    c.add(Restrictions.eq("user", user));
                    c.add(Restrictions.eq("product", product));

                    List<Cart> cartList = c.list();

                    if (!cartList.isEmpty()) {

                        for (Cart cart : cartList) {
                            s.delete(cart);
                        }

                        tr.commit();

                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Cart item Successfully Removed");

                    } else {
                        responseObject.addProperty("message", "There is no product like this in your Cart!");
                        responseObject.addProperty("message", "user=" + user + ", prId=" + prId);
                    }

                } else {
                    // Guest User
                    HttpSession ses = request.getSession();
                    Cart foundedCart = null;

                    if (ses.getAttribute("sessionCart") != null) {

                        ArrayList<Cart> sessionList = (ArrayList<Cart>) ses.getAttribute("sessionCart");

                        for (Cart cart : sessionList) {
                            if (cart.getProduct().getId() == product.getId()) {
                                foundedCart = cart;
                                break;
                            }
                        }

                        if (foundedCart != null) {
                            sessionList.remove(foundedCart);
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Cart item Successfully Removed");
                        } else {
                            responseObject.addProperty("message", "There is no product like this in your Cart!");
                        }

                    } else {
                        responseObject.addProperty("message", "There is no product like this in your Cart!");
                    }

                }
            }

            s.close();

        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);

    }

}
