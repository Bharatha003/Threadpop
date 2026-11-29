/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


async function signOut() {

    const response = await fetch("SignOut");

    if (response.ok) {
        
        const json = await response.json();
        
        if (json.status) {
            notifyInfo("Logout Successful");
            window.location = "sign-in.html";
        } else {
            notifyError(json.message);
        }
        
    } else {
        notifyError("Something went wrong with Sign Out!");
    }

}