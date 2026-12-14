/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItem;
import hibernate.OrderStatus;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "LoadAdminOrderTableData", urlPatterns = {"/LoadAdminOrderTableData"})
public class LoadAdminOrderTableData extends HttpServlet {

    private static final int MAX_RESULT = 10;
    private static final int STATUS_DELIVERED = 1;
    private static final int STATUS_SHIPPED = 2;
    private static final int STATUS_PROCESSING = 3;
    private static final int STATUS_CANCELED = 4;
    private static final int STATUS_PENDING = 5;

    // Load Order Management
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        JsonObject requestObject = gson.fromJson(request.getReader(), JsonObject.class);

        String searchText = requestObject.get("searchText").getAsString();
        String sortValue = requestObject.get("sortValue").getAsString();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        OrderStatus deliveredStatus = (OrderStatus) s.get(OrderStatus.class, LoadAdminOrderTableData.STATUS_DELIVERED);
        OrderStatus shippedStatus = (OrderStatus) s.get(OrderStatus.class, LoadAdminOrderTableData.STATUS_SHIPPED);
        OrderStatus processingStatus = (OrderStatus) s.get(OrderStatus.class, LoadAdminOrderTableData.STATUS_PROCESSING);
        OrderStatus canceledStatus = (OrderStatus) s.get(OrderStatus.class, LoadAdminOrderTableData.STATUS_CANCELED);
        OrderStatus pendingStatus = (OrderStatus) s.get(OrderStatus.class, LoadAdminOrderTableData.STATUS_PENDING);

        // All Products
        Criteria c1 = s.createCriteria(OrderItem.class);

        // Join Product Tabel
        c1.createAlias("product", "products");

        // Text Search
        if (!searchText.isEmpty()) {
            c1.add(Restrictions.or(
                    Restrictions.ilike("products.title", searchText, MatchMode.ANYWHERE),
                    Restrictions.ilike("products.description", searchText, MatchMode.ANYWHERE)
            ));
        }

        // Sort Search
        if (!sortValue.isEmpty()) {

            if (sortValue.equals("All")) {
                c1.addOrder(Order.asc("id"));
            } else if (sortValue.equals("Delivered Products Only")) {
                c1.add(Restrictions.eq("orderStatus", deliveredStatus));
            } else if (sortValue.equals("Shipped Products Only")) {
                c1.add(Restrictions.eq("orderStatus", shippedStatus));
            } else if (sortValue.equals("processing Products Only")) {
                c1.add(Restrictions.eq("orderStatus", processingStatus));
            } else if (sortValue.equals("Canceled Products Only")) {
                c1.add(Restrictions.eq("orderStatus", canceledStatus));
            } else if (sortValue.equals("Pending Products Only")) {
                c1.add(Restrictions.eq("orderStatus", pendingStatus));
            }
        }

        // Order Item Count
        responseObject.addProperty("allOrderCount", c1.list().size());

        // Pagination
        if (requestObject.has("firstResult")) {
            int firstResult = requestObject.get("firstResult").getAsInt();
            c1.setFirstResult(firstResult);
            c1.setMaxResults(LoadAdminOrderTableData.MAX_RESULT);
        }

        List<OrderItem> allOrderItemList = c1.list();
        for (OrderItem orderItem : allOrderItemList) {
            orderItem.getProduct().setUser(null);
            orderItem.getOrder().getUser().setCreated_at(null);
            orderItem.getOrder().getUser().setEmail(null);
            orderItem.getOrder().getUser().setFirst_name(null);
            orderItem.getOrder().getUser().setLast_name(null);
            orderItem.getOrder().getUser().setMobile(null);
            orderItem.getOrder().getUser().setPassword(null);
            orderItem.getOrder().getUser().setStatus(null);
            orderItem.getOrder().getUser().setUser_type(null);
            orderItem.getOrder().getUser().setVerification(null);
        }

        responseObject.add("allOrderItemList", gson.toJsonTree(allOrderItemList));

        responseObject.addProperty("status", true);

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
        s.close();

    }

    // Load Status in Modal
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        String orderStatusId = request.getParameter("osid");
        String orderItemId = request.getParameter("oiid");

        if (!Util.isInteger(orderStatusId)) {
            responseObject.addProperty("mesage", "Invalid status id!");
        } else if (!Util.isInteger(orderItemId)) {
            responseObject.addProperty("mesage", "Invalid item id!");
        } else {

            // Order Status List
            Criteria c2 = s.createCriteria(OrderStatus.class);
            c2.addOrder(Order.asc("id"));
            List<OrderStatus> statusList = c2.list();

            responseObject.addProperty("orderStatusId", Integer.valueOf(orderStatusId));
            responseObject.addProperty("orderItemId", Integer.valueOf(orderItemId));
            responseObject.add("statusList", gson.toJsonTree(statusList));
            responseObject.addProperty("status", true);

        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
        s.close();

    }

    // Change Order Status in Model
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        JsonObject requestObject = gson.fromJson(request.getReader(), JsonObject.class);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        Transaction tr = s.beginTransaction();

        String orderItemId = requestObject.get("orderItemId").getAsString();
        String orderStatusId = requestObject.get("orderStatusId").getAsString();

        OrderStatus orderStatus = (OrderStatus) s.get(OrderStatus.class, Integer.valueOf(orderStatusId));

        Criteria c3 = s.createCriteria(OrderItem.class);
        c3.add(Restrictions.eq("id", Integer.valueOf(orderItemId)));
        List<OrderItem> orderItemList = c3.list();

        if (!orderItemList.isEmpty()) {
            OrderItem orderItem = orderItemList.get(0);
            orderItem.setOrderStatus(orderStatus);
            s.update(orderItem);

            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "Order status successfully updated");
        } else {
            responseObject.addProperty("message", "Invalid status!");
        }
        tr.commit();
        s.close();

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);

    }

}
