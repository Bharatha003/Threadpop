/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItem;
import hibernate.Orders;
import hibernate.Product;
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

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "LoadDashboardData", urlPatterns = {"/LoadDashboardData"})
public class LoadDashboardData extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        // Product Count
        Criteria c1 = s.createCriteria(Product.class);
        c1.addOrder(Order.asc("qty"));
        responseObject.addProperty("productCount", c1.list().size());

        // Order Count
        Criteria c2 = s.createCriteria(Orders.class);
        responseObject.addProperty("orderCount", c2.list().size());

        //User Count
        Criteria c3 = s.createCriteria(User.class);
        responseObject.addProperty("userCount", c3.list().size());
        
        // Total Sales
        Criteria c4 = s.createCriteria(OrderItem.class);
        responseObject.add("orderItemsList", gson.toJsonTree(c4.list()));

        // Low Stock
        if (!c1.list().isEmpty()) {
            
            c1.setFirstResult(0);
            c1.setMaxResults(5);
            
            List<Product> lowStockList = c1.list();
            for (Product product : lowStockList) {
                product.setUser(null);
            }
            
            responseObject.add("lowStockList", gson.toJsonTree(lowStockList));
            
        }
        
        responseObject.addProperty("status", true);
        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
        s.close();
        
    }
    
}
