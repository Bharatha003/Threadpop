/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.Cart;
import hibernate.City;
import hibernate.DeliveryType;
import hibernate.HibernateUtil;
import hibernate.OrderItem;
import hibernate.OrderStatus;
import hibernate.Orders;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.PayHere;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Bharatha
 */
@WebServlet(name = "Checkout", urlPatterns = {"/Checkout"})
public class Checkout extends HttpServlet {

    private static final int SELECTOR_DEFAULT_VALUE = 0;
    private static final int ORDER_PENDING = 5;
    private static final int WITHIN_KANDY = 1;
    private static final int OUT_OF_KANDY = 2;
    private static final int RATING_DEFAULT_VALUE = 0;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject requestObject = gson.fromJson(request.getReader(), JsonObject.class);

        boolean isCurrentAddress = requestObject.get("isCurrentAddress").getAsBoolean();
        String lineOne = requestObject.get("lineOne").getAsString();
        String lineTwo = requestObject.get("lineTwo").getAsString();
        String citySelect = requestObject.get("citySelect").getAsString();
        String postalCode = requestObject.get("postalCode").getAsString();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        Transaction tr = s.beginTransaction();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        User user = (User) request.getSession().getAttribute("user");

        // Check User Session
        if (user == null) {
            responseObject.addProperty("message", "expire");
        } else {
            // Check User Address
            if (isCurrentAddress) {
                // Current Address
                Criteria c1 = s.createCriteria(Address.class);
                c1.add(Restrictions.eq("user", user));
                c1.addOrder(Order.desc("id"));

                if (c1.list().isEmpty()) {
                    responseObject.addProperty("message", "Your current address is not found. Please add a new address!");
                } else {
                    Address address = (Address) c1.list().get(0);
                    processCheckout(s, tr, user, address, responseObject);
                }
            } else {
                // New Address
                if (!Util.isInteger(citySelect)) {
                    responseObject.addProperty("message", "Invalid city!");
                } else if (Integer.parseInt(citySelect) == Checkout.SELECTOR_DEFAULT_VALUE) {
                    responseObject.addProperty("message", "Please select your city!");
                } else {
                    City city = (City) s.get(City.class, Integer.valueOf(citySelect));

                    if (lineOne.isEmpty()) {
                        responseObject.addProperty("message", "Please enter your address line 1!");
                    } else if (lineTwo.isEmpty()) {
                        responseObject.addProperty("message", "Please enter your address line 2!");
                    } else if (postalCode.isEmpty()) {
                        responseObject.addProperty("message", "Please enter your postal code!");
                    } else if (!Util.isCodeValid(postalCode)) {
                        responseObject.addProperty("message", "Invalid postal code!");
                    } else {
                        Address address = new Address();
                        address.setLine1(lineOne);
                        address.setLine2(lineTwo);
                        address.setCity(city);
                        address.setPostal_code(postalCode);
                        address.setUser(user);
                        s.save(address);
                        
                        processCheckout(s, tr, user, address, responseObject);
                    }
                }

            }

        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);

    }

    private void processCheckout(Session s, Transaction tr, User user, Address address, JsonObject responseObject) {

        try {
            // Make Order
            Orders orders = new Orders();
            orders.setAddress(address);
            orders.setCreated_at(new Date());
            orders.setUser(user);

            int orderId = (int) s.save(orders);

            // Get Cart Items
            Criteria c1 = s.createCriteria(Cart.class);
            c1.add(Restrictions.eq("user", user));
            List<Cart> cartList = c1.list();

            OrderStatus orderStatus = (OrderStatus) s.get(OrderStatus.class, Checkout.ORDER_PENDING);
            DeliveryType withInKandy = (DeliveryType) s.get(DeliveryType.class, Checkout.WITHIN_KANDY);
            DeliveryType outOfKandy = (DeliveryType) s.get(DeliveryType.class, Checkout.OUT_OF_KANDY);

            double amount = 0;
            String items = "";

            for (Cart cart : cartList) {
                amount += cart.getQty() * cart.getProduct().getPrice();

                OrderItem orderItem = new OrderItem();

                if (address.getCity().getName().equalsIgnoreCase("Kandy")) {
                    // Within Kandy
                    amount += cart.getQty() * withInKandy.getPrice();
                    orderItem.setDeliveryType(withInKandy);
                } else {
                    // Out of Kandy
                    amount += cart.getQty() * outOfKandy.getPrice();
                    orderItem.setDeliveryType(outOfKandy);
                }
                items += cart.getProduct().getTitle() + " x " + cart.getQty() + ", ";

                Product product = cart.getProduct();

                // Order Items
                orderItem.setOrderStatus(orderStatus);
                orderItem.setOrder(orders);
                orderItem.setProduct(product);
                orderItem.setQty(cart.getQty());
                orderItem.setRating(Checkout.RATING_DEFAULT_VALUE);

                s.save(orderItem);

                // Update Product Qty in DB
                product.setQty(product.getQty() - cart.getQty());
                s.update(product);

                // Delete Cart Item from DB
                s.delete(cart);
            }
            tr.commit();

            //PayHere Process
            String merahantID = "";
            String merchantSecret = "";
            String orderID = "#000" + orderId;
            String currency = "LKR";
            String formattedAmount = new DecimalFormat("0.00").format(amount);
            String merchantSecretMD5 = PayHere.generateMD5(merchantSecret).toUpperCase();

            String hash = PayHere.generateMD5(merahantID + orderID + formattedAmount + currency + merchantSecretMD5).toUpperCase();

            JsonObject payHereJson = new JsonObject();
            payHereJson.addProperty("sandbox", true);
            payHereJson.addProperty("merchant_id", merahantID);

            payHereJson.addProperty("return_url", "");
            payHereJson.addProperty("cancel_url", "");
            payHereJson.addProperty("notify_url", "https://c6f2-2407-c00-3002-840c-f170-3af3-a057-6586.ngrok-free.app/Threadpop/VerifyPayments");

            payHereJson.addProperty("order_id", orderID);
            payHereJson.addProperty("items", items);
            payHereJson.addProperty("amount", formattedAmount);
            payHereJson.addProperty("currency", currency);
            payHereJson.addProperty("hash", hash);

            payHereJson.addProperty("first_name", user.getFirst_name());
            payHereJson.addProperty("last_name", user.getLast_name());
            payHereJson.addProperty("email", user.getEmail());

//            payHereJson.addProperty("phone", user.getMobile());
            payHereJson.addProperty("address", address.getLine1() + ", " + address.getLine2());
            payHereJson.addProperty("city", address.getCity().getName());
            payHereJson.addProperty("country", "Sri Lanka");

            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "Checkout completed");
            responseObject.add("payHereJson", new Gson().toJsonTree(payHereJson));

        } catch (Exception e) {
            tr.rollback();
            responseObject.addProperty("message", "Payment Canceled!");
        }

    }

}
