/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.HibernateUtil;
import hibernate.Orders;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "LoadOverviewData", urlPatterns = {"/LoadOverviewData"})
public class LoadOverviewData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Gson gson = new Gson();

        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        Session s = sessionFactory.openSession();

        User user = (User) request.getSession().getAttribute("user");

        //Product Count
        Criteria c1 = s.createCriteria(Product.class);
        c1.add(Restrictions.eq("user", user));
        responseObject.addProperty("productCount", c1.list().size());

        //Order Count
        Criteria c2 = s.createCriteria(Orders.class);
        c2.add(Restrictions.eq("user", user));
        responseObject.addProperty("orderCount", c2.list().size());

        //Address Count
        Criteria c3 = s.createCriteria(Address.class);
        c3.add(Restrictions.eq("user", user));
        responseObject.addProperty("addressCount", c3.list().size());

        responseObject.addProperty("status", true);

        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
        s.close();

    }

}
