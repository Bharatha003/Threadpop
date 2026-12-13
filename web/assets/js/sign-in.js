/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


async function signIn() {

    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    const signInObject = {
        email: email,
        password: password
    };

    const signInJSON = JSON.stringify(signInObject);

    const response = await fetch("SignIn", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: signInJSON
    });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            if (json.message === "1") {
                notifyInfo("Check your Email and enter your Veification Code again");
                window.location = "verify-account.html";
            } else if (json.message === "3") {
                window.location = "admin.html";
            } else {
                window.location = "index.html";
            }
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Sign In Failed. Please try again!");
    }

}