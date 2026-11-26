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
import hibernate.User;
import java.io.IOException;
import java.util.Iterator;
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
@WebServlet(name = "LoadProductTableData", urlPatterns = {"/LoadProductTableData"})
public class LoadProductTableData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        User user = (User) request.getSession().getAttribute("user");

        Criteria c = s.createCriteria(Product.class);
        c.addOrder(Order.desc("id"));
        c.add(Restrictions.eq("user_id", user));
        List<Product> productList = c.list();

        if (productList.isEmpty()) {
            responseObject.addProperty("message", "empty");
        } else {

            Gson gson = new Gson();

            c.setFirstResult(0);
            c.setMaxResults(5);

            List<Product> allProductList = productList;
            for (Product product : allProductList) {
                product.setUser(null);
            }

            responseObject.addProperty("productCount", allProductList.size());
            responseObject.add("productList", gson.toJsonTree(allProductList));

            responseObject.addProperty("status", true);

            String toJson = gson.toJson(responseObject);
            response.setContentType("application/json");
            response.getWriter().write(toJson);
            s.close();

        }

    }

}
