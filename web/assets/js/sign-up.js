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
            showNotification(response.json);
            window.location = "verify-account.html";
        } else {
            showNotification(json.message,"error");
//            document.getElementById("msgbox").classList.remove("visually-hidden");
//            document.getElementById("message").innerHTML = json.message;
//            console.log(json.message);
        }
    } else {
        showNotification("Registration failed. Please try again...", "error");
//        document.getElementById("msgbox").classList.remove("visually-hidden");
//        document.getElementById("message").innerHTML = "Registration failed. Please try again...";
//            console.log("Registration failed. Please try again");
    }

}