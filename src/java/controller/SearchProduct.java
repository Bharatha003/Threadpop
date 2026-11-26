/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Category;
import hibernate.HibernateUtil;
import hibernate.Material;
import hibernate.Product;
import hibernate.Size;
import hibernate.Status;
import java.io.IOException;
import java.io.PrintWriter;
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
@WebServlet(name = "SearchProduct", urlPatterns = {"/SearchProduct"})
public class SearchProduct extends HttpServlet {

    private static final int MAX_RESULT = 6;
    private static final int ACTIVE_ID = 1;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject resposeObject = new JsonObject();
        resposeObject.addProperty("status", false);

        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        Criteria c1 = s.createCriteria(Product.class);

        if (requestJsonObject.has("brandName")) {
            String brandName = requestJsonObject.get("brandName").getAsString();

            Criteria c2 = s.createCriteria(Brand.class);
            c2.add(Restrictions.eq("name", brandName));
            Brand brand = (Brand) c2.uniqueResult();

            c1.add(Restrictions.eq("brand", brand));
        }

        if (requestJsonObject.has("categoryName")) {
            String categoryName = requestJsonObject.get("categoryName").getAsString();

            Criteria c3 = s.createCriteria(Category.class);
            c3.add(Restrictions.eq("name", categoryName));
            Category category = (Category) c3.uniqueResult();

            c1.add(Restrictions.eq("category", category));
        }

        if (requestJsonObject.has("materialName")) {
            String materialName = requestJsonObject.get("materialName").getAsString();

            Criteria c4 = s.createCriteria(Material.class);
            c4.add(Restrictions.eq("name", materialName));
            Material material = (Material) c4.uniqueResult();

            c1.add(Restrictions.eq("material", material));
        }

        if (requestJsonObject.has("sizeValue")) {
            String sizeValue = requestJsonObject.get("sizeValue").getAsString();

            Criteria c5 = s.createCriteria(Size.class);
            c5.add(Restrictions.eq("value", sizeValue));
            Size size = (Size) c5.uniqueResult();

            c1.add(Restrictions.eq("size", size));
        }

        if (requestJsonObject.has("priceStart") && requestJsonObject.has("priceEnd")) {
            double priceStart = requestJsonObject.get("priceStart").getAsDouble();
            double priceEnd = requestJsonObject.get("priceEnd").getAsDouble();

            c1.add(Restrictions.ge("price", priceStart));
            c1.add(Restrictions.le("price", priceEnd));
        }

        if (requestJsonObject.has("sortValue")) {
            String sortValue = requestJsonObject.get("sortValue").getAsString();
            if (sortValue.equals("Newest First")) {
                c1.addOrder(Order.desc("id"));
            } else if (sortValue.equals("Oldest First")) {
                c1.addOrder(Order.asc("id"));
            } else if (sortValue.equals("Name: A to Z")) {
                c1.addOrder(Order.asc("title"));
            } else if (sortValue.equals("Name: Z to A")) {
                c1.addOrder(Order.desc("title"));
            } else if (sortValue.equals("Price: Low to High")) {
                c1.addOrder(Order.asc("price"));
            } else if (sortValue.equals("Price: High to Low")) {
                c1.addOrder(Order.desc("price"));
            }
        }

        Status status = (Status) s.get(Status.class, SearchProduct.ACTIVE_ID);
        c1.add(Restrictions.eq("status", status));

        resposeObject.addProperty("allProductCount", c1.list().size());

        if (requestJsonObject.has("firstResult")) {
            int firstResult = requestJsonObject.get("firstResult").getAsInt();
            c1.setFirstResult(firstResult);
            c1.setMaxResults(SearchProduct.MAX_RESULT);
        }

        List<Product> productList = c1.list();
        for (Product product : productList) {
            product.setUser(null);
        }

        s.close();

        resposeObject.add("productList", gson.toJsonTree(productList));
        resposeObject.addProperty("status", true);
        response.setContentType("application/json");
        String toJson = gson.toJson(resposeObject);
        response.getWriter().write(toJson);

    }

}
