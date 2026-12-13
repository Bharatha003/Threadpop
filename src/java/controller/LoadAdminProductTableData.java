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
import org.hibernate.Transaction;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "LoadAdminProductTableData", urlPatterns = {"/LoadAdminProductTableData"})
public class LoadAdminProductTableData extends HttpServlet {

    private static final int MAX_RESULT = 5;
    private static final int STATUS_ACTIVE = 1;
    private static final int STATUS_INACTIVE = 2;

    // Load Product Management
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);

        String searchText = requestJsonObject.get("searchText").getAsString();
        String sortValue = requestJsonObject.get("sortValue").getAsString();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        Status activeStatus = (Status) s.get(Status.class, LoadAdminProductTableData.STATUS_ACTIVE);
        Status inactiveStatus = (Status) s.get(Status.class, LoadAdminProductTableData.STATUS_INACTIVE);

        // All Products
        Criteria c = s.createCriteria(Product.class);

        // Text Search
        if (!searchText.isEmpty()) {
            c.add(Restrictions.or(
                    Restrictions.ilike("title", searchText, MatchMode.ANYWHERE),
                    Restrictions.ilike("description", searchText, MatchMode.ANYWHERE)
            ));
        }

        // Sort Search
        if (!sortValue.isEmpty()) {

            if (sortValue.equals("All")) {
                c.addOrder(Order.asc("id"));
            } else if (sortValue.equals("Active Products Only")) {
                c.add(Restrictions.eq("status", activeStatus));
            } else if (sortValue.equals("Inactive Products Only")) {
                c.add(Restrictions.eq("status", inactiveStatus));
            } else if (sortValue.equals("Quantity: Low to High")) {
                c.addOrder(Order.asc("qty"));
            } else if (sortValue.equals("Quantity: High to Low")) {
                c.addOrder(Order.desc("qty"));
            } else if (sortValue.equals("Price: Low to High")) {
                c.addOrder(Order.asc("price"));
            } else if (sortValue.equals("Price: High to Low")) {
                c.addOrder(Order.desc("price"));
            }
        }

        // Product Count
        responseObject.addProperty("allProductsCount", c.list().size());

        // Pagination
        if (requestJsonObject.has("firstResult")) {
            int firstResult = requestJsonObject.get("firstResult").getAsInt();
            c.setFirstResult(firstResult);
            c.setMaxResults(LoadAdminProductTableData.MAX_RESULT);
        }

        List<Product> allProductsList = c.list();
        for (Product product : allProductsList) {
            product.setUser(null);
        }

        responseObject.add("allProductsList", gson.toJsonTree(allProductsList));
        responseObject.addProperty("status", true);

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
        s.close();

    }

    // Change Product Status
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);

        String productId = requestJsonObject.get("productId").getAsString();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        Transaction tr = s.beginTransaction();

        Status activeStatus = (Status) s.get(Status.class, LoadAdminProductTableData.STATUS_ACTIVE);
        Status inactiveStatus = (Status) s.get(Status.class, LoadAdminProductTableData.STATUS_INACTIVE);

        Criteria c = s.createCriteria(Product.class);
        c.add(Restrictions.eq("id", Integer.valueOf(productId)));
        List<Product> productList = c.list();

        if (!productList.isEmpty()) {
            if (productList.get(0).getStatus() == activeStatus) {
                Product product = productList.get(0);
                product.setStatus(inactiveStatus);
                s.update(product);
            } else {
                Product product = productList.get(0);
                product.setStatus(activeStatus);
                s.update(product);
            }
            tr.commit();
            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "Product status successfully updated");
        } else {
            responseObject.addProperty("message", "Invalid product!");
        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
        s.close();

    }

}
