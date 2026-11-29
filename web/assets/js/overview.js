/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function loadOverviewData() {

    const response = await fetch("LoadOverviewData");

    if (response.ok) {

        const json = await response.json();

        if (json.status) {
            document.getElementById("overviewProduct").innerHTML = "";
            document.getElementById("overviewProduct").innerHTML = json.productCount;

            document.getElementById("overviewOrder").innerHTML = "";
            document.getElementById("overviewOrder").innerHTML = json.orderCount;

            document.getElementById("overviewAddress").innerHTML = "";
            document.getElementById("overviewAddress").innerHTML = json.addressCount;
            console.log(json.productCount + " pc");
            console.log(json.orderCount + " oc");
            console.log(json.addressCount + " ac");
        } else {
            notifyError("Something went wrong!")
        }

    } else {
        notifyError("Something went wrong with Overview!");
    }

}
