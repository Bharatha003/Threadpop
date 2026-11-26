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
import hibernate.User;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@MultipartConfig
@WebServlet(name = "SaveProduct", urlPatterns = {"/SaveProduct"})
public class SaveProduct extends HttpServlet {

    private static final int PENDING_STAUTUS_ID = 1;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String title = request.getParameter("title");
        String brandId = request.getParameter("brandId");
        String price = request.getParameter("price");
        String qty = request.getParameter("qty");
        String categoryId = request.getParameter("categoryId");
        String materialId = request.getParameter("materialId");
        String sizeId = request.getParameter("sizeId");
        String description = request.getParameter("description");

        Part part1 = request.getPart("image1");
        Part part2 = request.getPart("image2");
        Part part3 = request.getPart("image3");

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        if (request.getSession().getAttribute("user") == null) {
            responseObject.addProperty("message", "Please Sign In!");

        } else if (title.isEmpty()) {
            responseObject.addProperty("message", "Product title can not be empty!");

        } else if (!Util.isInteger(brandId)) {
            responseObject.addProperty("message", "Invalid Brand!");

        } else if (Integer.parseInt(brandId) == 0) {
            responseObject.addProperty("message", "Please select a Brand!");

        } else if (!Util.isDouble(price)) {
            responseObject.addProperty("message", "Invalid Price!");

        } else if (Double.parseDouble(price) <= 0) {
            responseObject.addProperty("message", "Price must be greater than 0 !");

        } else if (!Util.isInteger(qty)) {
            responseObject.addProperty("message", "Invalid quantity");

        } else if (Integer.parseInt(qty) <= 0) {
            responseObject.addProperty("message", "Quantity must be greater than 0 !");

        } else if (!Util.isInteger(categoryId)) {
            responseObject.addProperty("message", "Invalid Category!");

        } else if (Integer.parseInt(categoryId) == 0) {
            responseObject.addProperty("message", "Please select a Category!");

        } else if (!Util.isInteger(materialId)) {
            responseObject.addProperty("message", "Invalid Material!");

        } else if (Integer.parseInt(materialId) == 0) {
            responseObject.addProperty("message", "Please select a Material!");

        } else if (!Util.isInteger(sizeId)) {
            responseObject.addProperty("message", "Invalid Size!");

        } else if (Integer.parseInt(sizeId) == 0) {
            responseObject.addProperty("message", "Please select a Size!");

        } else if (description.isEmpty()) {
            responseObject.addProperty("message", "Product Description can not be empty!");

        } else if (part1.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Product image one is required!");

        } else if (part2.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Product image two is required!");

        } else if (part3.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Product image three is required!");

        } else {

            Brand brand = (Brand) s.get(Brand.class, Integer.valueOf(brandId));
            if (brand == null) {
                responseObject.addProperty("message", "Please select a valid Brand Name!");
            } else {
                Category category = (Category) s.get(Category.class, Integer.valueOf(categoryId));
                if (category == null) {
                    responseObject.addProperty("message", "Please select a valid Category Name!");
                } else {
                    Material material = (Material) s.get(Material.class, Integer.valueOf(materialId));
                    if (material == null) {
                        responseObject.addProperty("message", "Please select a valid Material!");
                    } else {
                        Size size = (Size) s.get(Size.class, Integer.valueOf(sizeId));
                        if (size == null) {
                            responseObject.addProperty("message", "Please select a valid Color!");
                        } else {
                            Product p = new Product();
                            p.setBrand(brand);
                            p.setTitle(title);
                            p.setDescription(description);
                            p.setCategory(category);
                            p.setMaterial(material);
                            p.setSize(size);
                            p.setPrice(Double.parseDouble(price));
                            p.setQty(Integer.parseInt(qty));

                            Status status = (Status) s.get(Status.class, SaveProduct.PENDING_STAUTUS_ID);
                            p.setStatus(status);
                            User user = (User) request.getSession().getAttribute("user");

                            Criteria c1 = s.createCriteria(User.class);
                            c1.add(Restrictions.eq("email", user.getEmail()));
                            User u1 = (User) c1.uniqueResult();
                            p.setUser(u1);
//                                    p.setCreated_at(new Date());

                            int id = (int) s.save(p);
                            s.beginTransaction().commit();
                            s.close();

//                            String appPath = getServletContext().getRealPath("C:\\Users\\bhara\\Documents\\NetBeansProjects\\Threadpop\\web\\product-images"); // Full path of the Web Pages folder
                            String appPath = getServletContext().getRealPath(""); // Full path of the Web Pages folder

                            String newPath = appPath.replace("build" + File.separator + "web",
                                    "web" + File.separator + "product-images");

                            File productFolder = new File(newPath, String.valueOf(id));
                            productFolder.mkdir();

                            File file1 = new File(productFolder, "image1.jpeg");
                            Files.copy(part1.getInputStream(), file1.toPath(), StandardCopyOption.REPLACE_EXISTING);

                            File file2 = new File(productFolder, "image2.jpeg");
                            Files.copy(part2.getInputStream(), file2.toPath(), StandardCopyOption.REPLACE_EXISTING);

                            File file3 = new File(productFolder, "image3.jpeg");
                            Files.copy(part3.getInputStream(), file3.toPath(), StandardCopyOption.REPLACE_EXISTING);

                            responseObject.addProperty("status", true);
                        }
                    }
                }

            }
        }

        Gson gson = new Gson();
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));

    }

}
