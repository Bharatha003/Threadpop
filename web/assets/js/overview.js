/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function loadOverview() {

    const response = await fetch("LoadOverviewData");

    if (response.ok) {
        const json = await response.json();
        document.getElementById("overviewOrder").innerHTML = "";
        document.getElementById("overviewOrder").innerHTML = json.order;

        document.getElementById("overviewProduct").innerHTML = "";
        document.getElementById("overviewProduct").innerHTML = json.product;

        document.getElementById("overviewAddress").innerHTML = "";
        document.getElementById("overviewAddress").innerHTML = json.address;

        document.getElementById("overviewIncome").innerHTML = "";
        document.getElementById("overviewIncome").innerHTML = "Rs." + json.income + ".00";
    }

}
