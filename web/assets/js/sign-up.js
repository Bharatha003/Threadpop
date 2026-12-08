/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function signUp() {

    const firstName = document.getElementById("firstName").value;
    const lastName = document.getElementById("lastName").value;
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    const user = {
        firstName: firstName,
        lastName: lastName,
        email: email,
        password: password
    };

    const userJSON = JSON.stringify(user);

    const response = await fetch("SignUp", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: userJSON
    });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            if (json.message === "success") {
                notifySuccess("Successfully Registered. Please check your Email for Verification Code");
                window.location = "verify-account.html";
            } else {
                notifyError(json.message);
            }
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Registration failed. Please try again");
    }

}