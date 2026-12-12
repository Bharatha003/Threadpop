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
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "UpdateCartQty", urlPatterns = {"/UpdateCartQty"})
public class UpdateCartQty extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String prId = request.getParameter("prId");
        String crtQty = request.getParameter("crtQty");

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (!Util.isInteger(prId)) {
            responseObject.addProperty("message", "Invalid cart Id!");
        } else if (!Util.isInteger(crtQty)) {
            responseObject.addProperty("message", "Invalid cart Quantity!");
        } else {

            int updatedQty = Integer.parseInt(crtQty);

            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            Transaction tr = s.beginTransaction();

            Product product = (Product) s.get(Product.class, Integer.valueOf(prId));

            if (product == null) {
                responseObject.addProperty("message", "Cart item not found!");
            } else {
                User user = (User) request.getSession().getAttribute("user");

                if (user != null) {
                    // Logged User
                    Criteria c = s.createCriteria(Cart.class);
                    c.add(Restrictions.eq("user", user));
                    c.add(Restrictions.eq("product", product));
                    c.addOrder(Order.desc("id"));
                    List<Cart> cartList = c.list();

                    if (cartList.isEmpty()) {
                        responseObject.addProperty("message", "There is no product like this in your Cart!");
                    } else {

                        if (updatedQty <= product.getQty()) {
                            Cart cart = cartList.get(0);
                            cart.setQty(updatedQty);
                            s.update(cart);

                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "success");
                        } else {
                            responseObject.addProperty("message", "Insufficient Product Quantity!");
                        }

                    }

                } else {
                    // Guest User
                    HttpSession ses = request.getSession();

                    if (ses.getAttribute("sessionCart") == null) {
                        responseObject.addProperty("message",
                                "Something went wrong, Please add the product to cart again!");
                    } else {

                        ArrayList<Cart> sessionList = (ArrayList<Cart>) ses.getAttribute("sessionCart");
                        Cart foundedCart = null;

                        for (Cart cart : sessionList) {
                            if (cart.getProduct().getId() == product.getId()) {
                                foundedCart = cart;
                                break;
                            }
                        }

                        if (foundedCart != null) {

                            if (updatedQty <= product.getQty()) {
                                foundedCart.setQty(updatedQty);
                                foundedCart.setUser(null);
                                responseObject.addProperty("status", true);
                                responseObject.addProperty("message", "success");
                            } else {
                                responseObject.addProperty("message", "Insufficient Product Quantity!");
                            }

                        } else {
                            responseObject.addProperty("message", "There is no product like this in your Cart!");
                        }

                    }

                }
            }

            tr.commit();
            s.close();

        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);

    }

}
