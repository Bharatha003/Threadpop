/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


async function verifyAccount() {

    const verificationCode = document.getElementById("verificationCode").value;

    const verifyCode = {
        verificationCode: verificationCode
    };

    const verifyCodeJSON = JSON.stringify(verifyCode);

    const response = await fetch("VerifyAccount",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: verifyCodeJSON
            });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            window.location = "index.html";
        } else {
            if (json.message === "1") {
                window.location = "sign-in.html";
            } else {
                showNotification(json.message, "error");
//                document.getElementById("msgbox").classList.remove("visually-hidden");
//                document.getElementById("message").innerHTML = json.message;
            }
        }
    } else {
        showNotification("Verification failed! Please try again...", "error");
//        document.getElementById("msgbox").classList.remove("visually-hidden");
//        document.getElementById("message").innerHTML = "Verification failed! Please try again...";
    }

}