/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Bharatha
 */
public class Util {

    public static String generateCode() {
        int random = (int) (Math.random() * 100000);
        return String.format("%06d", random);
    }

    public static boolean isEmailValid(String email) {
        return email != null && email.matches("^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$");
    }

    public static boolean isPasswordValid(String password) {
        return password != null && password.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$");
    }

    public static boolean isCodeValid(String code) {
        return code != null && code.matches("^\\d{4,5}$");
    }

    public static boolean isInteger(String value) {
        return value != null && value.matches("^\\d+$");
    }

    public static boolean isDouble(String text) {
        return text != null && text.matches("^\\d+(\\.\\d{2})?$");
    }

    public static boolean isMobileValid(String mobile) {
        return mobile != null && mobile.matches("^07[0145678][0-9]{7}$");
    }

}
