/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Status;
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
@WebServlet(name = "LoadHomeData", urlPatterns = {"/LoadHomeData"})
public class LoadHomeData extends HttpServlet {

    private static final int ACTIVE_STATUS_ID = 1;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        Status status = (Status) s.get(Status.class, LoadHomeData.ACTIVE_STATUS_ID);

        // Feature Products
        Criteria c1 = s.createCriteria(Product.class);
        c1.add(Restrictions.eq("status", status));
        c1.addOrder(Order.desc("price"));
        c1.setFirstResult(0);
        c1.setMaxResults(4);

        List<Product> featureList = c1.list();
        for (Product featureProduct : featureList) {
            featureProduct.setUser(null);
        }
        responseObject.add("featureList", gson.toJsonTree(featureList));

        // Trending Products
        Criteria c2 = s.createCriteria(Product.class);
        c2.add(Restrictions.eq("status", status));
        c2.addOrder(Order.asc("qty"));
        c2.setFirstResult(0);
        c2.setMaxResults(4);

        List<Product> trendingList = c2.list();
        for (Product trendingProduct : trendingList) {
            trendingProduct.setUser(null);
        }
        responseObject.add("trendingList", gson.toJsonTree(trendingList));

        responseObject.addProperty("status", true);

        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
        s.close();

    }

}
