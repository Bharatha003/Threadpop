/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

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
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "CheckSessionCart", urlPatterns = {"/CheckSessionCart"})
public class CheckSessionCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        User user = (User) request.getSession().getAttribute("user");

        if (user != null) {
            ArrayList<Cart> sessionCart = (ArrayList<Cart>) request.getSession().getAttribute("sessionCart");

            if (sessionCart != null) {

                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session s = sf.openSession();
                Transaction tr = s.beginTransaction();

                for (Cart sesCart : sessionCart) {

                    Product product = (Product) s.get(Product.class, sesCart.getProduct().getId());

                    Criteria c = s.createCriteria(Cart.class);
                    c.add(Restrictions.eq("user", user));
                    c.add(Restrictions.eq("product", sesCart.getProduct()));

                    if (c.list().isEmpty()) {
                        Cart newCart = new Cart();
                        newCart.setUser(user);
                        newCart.setProduct(product);
                        newCart.setQty(sesCart.getQty());
                        s.save(newCart);
//                        sesCart.setUser(user);
//                        s.save(sesCart);
                    } else {
                        Cart dbCart = (Cart) c.uniqueResult();
                        int newQty = sesCart.getQty() + dbCart.getQty();

                        if (newQty <= product.getQty()) {
                            dbCart.setQty(newQty);
                            dbCart.setUser(user);
                            s.update(dbCart);
                        }
                    }

                }
                tr.commit();

                request.getSession().setAttribute("sessionCart", null);
//                request.getSession().removeAttribute("sessionCart");
                s.close();
            }
        }

    }

}
