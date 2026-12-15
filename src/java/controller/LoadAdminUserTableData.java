/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Status;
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
import org.hibernate.Transaction;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "LoadAdminUserTableData", urlPatterns = {"/LoadAdminUserTableData"})
public class LoadAdminUserTableData extends HttpServlet {

    private static final int MAX_RESULT = 5;
    private static final int STATUS_ACTIVE = 1;
    private static final int STATUS_INACTIVE = 2;

    // Load Product Management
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

        Status activeStatus = (Status) s.get(Status.class, LoadAdminUserTableData.STATUS_ACTIVE);
        Status inactiveStatus = (Status) s.get(Status.class, LoadAdminUserTableData.STATUS_INACTIVE);

        User currentUser = (User) request.getSession().getAttribute("user");

        // All Users
        Criteria c = s.createCriteria(User.class);

        // Text Search
        if (!searchText.isEmpty()) {
            c.add(Restrictions.or(
                    Restrictions.ilike("first_name", searchText, MatchMode.ANYWHERE),
                    Restrictions.ilike("last_name", searchText, MatchMode.ANYWHERE),
                    Restrictions.ilike("email", searchText, MatchMode.ANYWHERE),
                    Restrictions.ilike("mobile", searchText, MatchMode.ANYWHERE)
            ));
        }

        // Sort Search
        if (!sortValue.isEmpty()) {

            if (sortValue.equals("Old Users First")) {
                c.addOrder(Order.asc("id"));
            } else if (sortValue.equals("New Users First")) {
                c.addOrder(Order.desc("id"));
            } else if (sortValue.equals("Active Users Only")) {
                c.add(Restrictions.eq("status", activeStatus));
            } else if (sortValue.equals("Inactive Users Only")) {
                c.add(Restrictions.eq("status", inactiveStatus));
            } else if (sortValue.equals("Name: A to Z")) {
                c.addOrder(Order.asc("first_name"));
            } else if (sortValue.equals("Name: Z to A")) {
                c.addOrder(Order.desc("first_name"));
            }
        }

        // Remove Current User
        c.add(Restrictions.ne("id", currentUser.getId()));

        // User Count
        responseObject.addProperty("allUserCount", c.list().size());

        // Pagination
        if (requestObject.has("firstResult")) {
            int firstResult = requestObject.get("firstResult").getAsInt();
            c.setFirstResult(firstResult);
            c.setMaxResults(LoadAdminUserTableData.MAX_RESULT);
        }

        List<User> allUserList = c.list();
        for (User user : allUserList) {
            user.setPassword(null);
            user.setVerification(null);
        }

        responseObject.add("allUserList", gson.toJsonTree(allUserList));
        responseObject.addProperty("status", true);

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
        s.close();

    }

    // Change User Status
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        JsonObject requestObject = gson.fromJson(request.getReader(), JsonObject.class);

        String userId = requestObject.get("userId").getAsString();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        Transaction tr = s.beginTransaction();

        Status activeStatus = (Status) s.get(Status.class, LoadAdminUserTableData.STATUS_ACTIVE);
        Status inactiveStatus = (Status) s.get(Status.class, LoadAdminUserTableData.STATUS_INACTIVE);

        Criteria c = s.createCriteria(User.class);
        c.add(Restrictions.eq("id", Integer.valueOf(userId)));
        List<User> userList = c.list();

        if (!userList.isEmpty()) {
            if (userList.get(0).getStatus() == activeStatus) {
                User user = userList.get(0);
                user.setStatus(inactiveStatus);
                s.update(user);
            } else {
                User user = userList.get(0);
                user.setStatus(activeStatus);
                s.update(user);
            }
            tr.commit();
            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "User status successfully updated");
        } else {
            responseObject.addProperty("message", "Invalid user!");
        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
        s.close();

    }

}
