/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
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
@WebServlet(name = "AddToCart", urlPatterns = {"/AddToCart"})
public class AddToCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String prId = request.getParameter("prId");
        String qty = request.getParameter("qty");

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (!Util.isInteger(prId)) {
            responseObject.addProperty("message", "Invalid product Id!");
        } else if (!Util.isInteger(qty)) {
            responseObject.addProperty("message", "Invalid product Quantity!");
        } else {

            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            Transaction tr = s.beginTransaction();

            try {

                Product product = (Product) s.get(Product.class, Integer.valueOf(prId));

                if (product == null) {
                    responseObject.addProperty("message", "Product not found!");
                } else {
                    User user = (User) request.getSession().getAttribute("user");

                    if (user != null) {
                        // Logged User
                        Criteria c1 = s.createCriteria(Cart.class);
                        c1.add(Restrictions.eq("user", user));
                        c1.add(Restrictions.eq("product", product));

                        if (c1.list().isEmpty()) {
                            // Cart add
                            if (Integer.parseInt(qty) <= product.getQty()) {
                                Cart cart = new Cart();
                                cart.setQty(Integer.parseInt(qty));
                                cart.setUser(user);
                                cart.setProduct(product);

                                s.save(cart);
                                responseObject.addProperty("status", true);
                                responseObject.addProperty("message", "Product added to Cart Successfully");
                            } else {
                                responseObject.addProperty("message", "Insufficient Prodcut Quantity!");
                            }

                        } else {
                            // Cart update
                            Cart cart = (Cart) c1.uniqueResult();
                            int newQty = cart.getQty() + Integer.parseInt(qty);

                            if (newQty <= product.getQty()) {
                                cart.setQty(newQty);
                                s.update(cart);
                                responseObject.addProperty("status", true);
                                responseObject.addProperty("message", "Product Cart Successfully Updated");
                            } else {
                                responseObject.addProperty("message", "Insufficient Prodcut Quantity!");
                            }

                        }

                    } else {
                        // Guest User
                        HttpSession ses = request.getSession();

                        if (ses.getAttribute("sessionCart") == null) {
                            // Do not have Session Cart
                            if (Integer.parseInt(qty) <= product.getQty()) {
                                ArrayList<Cart> sessCarts = new ArrayList<>();
                                Cart cart = new Cart();
                                cart.setQty(Integer.parseInt(qty));
                                cart.setUser(null);
                                cart.setProduct(product);
                                sessCarts.add(cart);
                                ses.setAttribute("sessionCart", sessCarts);
                                responseObject.addProperty("status", true);
                                responseObject.addProperty("message", "Product added to Cart Successfully");
                            } else {
                                responseObject.addProperty("message", "Insufficient Prodcut Quantity!");
                            }

                        } else {
                            // Session Cart have
                            ArrayList<Cart> sessionList = (ArrayList<Cart>) ses.getAttribute("sessionCart");
                            Cart foundedCart = null;

                            for (Cart cart : sessionList) {
                                if (cart.getProduct().getId() == product.getId()) {
                                    foundedCart = cart;
                                    break;
                                }
                            }

                            if (foundedCart != null) {
                                // Cart update
                                int newQty = foundedCart.getQty() + Integer.parseInt(qty);

                                if (newQty <= product.getQty()) {
                                    foundedCart.setUser(null);
                                    foundedCart.setQty(newQty);
                                    responseObject.addProperty("status", true);
                                    responseObject.addProperty("message", "Product Cart Successfully Updated");
                                } else {
                                    responseObject.addProperty("message", "Insufficient Prodcut Quantity!");
                                }

                            } else {
                                // Cart add
                                if (Integer.parseInt(qty) <= product.getQty()) {
                                    foundedCart = new Cart();
                                    foundedCart.setQty(Integer.parseInt(qty));
                                    foundedCart.setUser(null);
                                    foundedCart.setProduct(product);
                                    sessionList.add(foundedCart);
                                    responseObject.addProperty("status", true);
                                    responseObject.addProperty("message", "Product added to Cart Successfully");
                                } else {
                                    responseObject.addProperty("message", "Insufficient Prodcut quantity!");
                                }

                            }

                        }

                    }
                }
                tr.commit();
            } catch (Exception e) {
                tr.rollback();
                e.printStackTrace();
                responseObject.addProperty("message", "Add to cart failed!");
            } finally {
                s.close();
            }

        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);

    }

}
