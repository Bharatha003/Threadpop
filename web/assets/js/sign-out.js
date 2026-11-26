/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


async function signOut(){
    
        const response = await fetch("SignOut");
        
        const popup=new Notification();
        if (response.ok) {
            const json = await response.json();
            if (json.status) {
                popup.success({
                    message:"Logout Successful..."
                });
                window.location = "sign-in.html";
            } else {
                window.location.reload();
            }
        } else {
            popup.error({
                message:"Logout Failed!"
            });
//            console.log("Logout Failed!");
        }
    
}