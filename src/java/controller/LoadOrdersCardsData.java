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
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "LoadOrdersCardsData", urlPatterns = {"/LoadOrdersCardsData"})
public class LoadOrdersCardsData extends HttpServlet {

    private static final int MAX_RESULT = 5;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        int firstResult = Integer.parseInt(request.getParameter("fr"));

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        User user = (User) request.getSession().getAttribute("user");

        // Orders
        Criteria c1 = s.createCriteria(Orders.class);
        c1.add(Restrictions.eq("user", user));
        c1.addOrder(Order.desc("created_at"));
        responseObject.addProperty("orderCount", c1.list().size());

        if (c1.list().isEmpty()) {
            responseObject.addProperty("message", "empty");
        } else {

            c1.setFirstResult(firstResult);
            c1.setMaxResults(MAX_RESULT);

            List<OrderItem> allOrderItemsList = new ArrayList<>();

            List<Orders> allOrdersList = c1.list();
            for (Orders orders : allOrdersList) {
                // Order Items
                Criteria c2 = s.createCriteria(OrderItem.class);
                c2.add(Restrictions.eq("order", orders));
                List<OrderItem> orderItems = c2.list();

                for (OrderItem orderItem : orderItems) {
                    orderItem.getOrder().setUser(null);
                    orderItem.getProduct().setUser(null);
                    allOrderItemsList.add(orderItem);
                }

                orders.setUser(null);
            }

            responseObject.add("orderList", gson.toJsonTree(allOrdersList));
            responseObject.add("orderItemList", gson.toJsonTree(allOrderItemsList));
            responseObject.addProperty("status", true);

        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
        s.close();

    }

}
