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
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.MatchMode;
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
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);

        String searchText = requestJsonObject.get("searchText").getAsString();
        String categoryName = requestJsonObject.get("categoryName").getAsString();
        String brandName = requestJsonObject.get("brandName").getAsString();
        String materialName = requestJsonObject.get("materialName").getAsString();
        String sizeValue = requestJsonObject.get("sizeValue").getAsString();
        String minPriceStr = requestJsonObject.get("minPrice").getAsString();
        String maxPriceStr = requestJsonObject.get("maxPrice").getAsString();
        String sortValue = requestJsonObject.get("sortValue").getAsString();

        Double minPrice = (minPriceStr != null && !minPriceStr.isEmpty()) ? Double.valueOf(minPriceStr) : null;
        Double maxPrice = (maxPriceStr != null && !maxPriceStr.isEmpty()) ? Double.valueOf(maxPriceStr) : null;

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        // All Products
        Criteria c1 = s.createCriteria(Product.class);

        // Text Search
        if (!searchText.isEmpty()) {
            c1.add(Restrictions.or(
                    Restrictions.ilike("title", searchText, MatchMode.ANYWHERE),
                    Restrictions.ilike("description", searchText, MatchMode.ANYWHERE)
            ));
        }

        // Category Search
        if (!categoryName.isEmpty() && !categoryName.equals("All")) {

            Criteria c2 = s.createCriteria(Category.class);
            c2.add(Restrictions.eq("name", categoryName));
            Category category = (Category) c2.uniqueResult();

            c1.add(Restrictions.eq("category", category));
        }

        // Brand Search
        if (!brandName.isEmpty() && !brandName.equals("All")) {

            Criteria c3 = s.createCriteria(Brand.class);
            c3.add(Restrictions.eq("name", brandName));
            Brand brand = (Brand) c3.uniqueResult();

            c1.add(Restrictions.eq("brand", brand));
        }

        // Material Search
        if (!materialName.isEmpty() && !materialName.equals("All")) {

            Criteria c4 = s.createCriteria(Material.class);
            c4.add(Restrictions.eq("name", materialName));
            Material material = (Material) c4.uniqueResult();

            c1.add(Restrictions.eq("material", material));
        }

        // Size Search
        if (!sizeValue.isEmpty() && !sizeValue.equals("All")) {

            Criteria c5 = s.createCriteria(Size.class);
            c5.add(Restrictions.eq("value", sizeValue));
            Size size = (Size) c5.uniqueResult();

            c1.add(Restrictions.eq("size", size));
        }

        // Price Search
        if (minPrice != null && minPrice > 0) {
            c1.add(Restrictions.ge("price", minPrice));
        }

        if (maxPrice != null && maxPrice > 0) {
            c1.add(Restrictions.le("price", maxPrice));
        }
        //        if (requestJsonObject.has("minPrice") || requestJsonObject.has("maxPrice")) {
//
//            if (minPrice == 0 && maxPrice == 0 && minPrice < maxPrice) {
//                c1.add(Restrictions.ge("price", minPrice));
//                c1.add(Restrictions.le("price", maxPrice));
//            } else {
//                responseObject.addProperty("message", "Enter price values correctly!");
//            }
//        }

        // Sort Search
        if (!sortValue.isEmpty()) {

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

        // Product Status
        Status status = (Status) s.get(Status.class, SearchProduct.ACTIVE_ID);
        c1.add(Restrictions.eq("status", status));

        // Product Count
        responseObject.addProperty("allProductCount", c1.list().size());

        // Pagination
        if (requestJsonObject.has("firstResult")) {
            int firstResult = requestJsonObject.get("firstResult").getAsInt();
            c1.setFirstResult(firstResult);
            c1.setMaxResults(SearchProduct.MAX_RESULT);
        }

        List<Product> productList = c1.list();
        for (Product product : productList) {
            product.setUser(null);
        }

        responseObject.add("productList", gson.toJsonTree(productList));
        responseObject.addProperty("status", true);

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
        s.close();

    }

}
