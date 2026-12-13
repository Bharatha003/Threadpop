/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

function adminOnLoadFunctions() {
    loadDashboardData();
}

// Dashboard---
async function loadDashboardData() {
    const response = await fetch("LoadDashboardData");

    if (response.ok) {
        const json = await response.json();

        if (json.status) {

            // Total Sales
            let total = 0;

            json.orderItemsList.forEach(item => {
                total += item.qty * item.product.price;
            });

            document.getElementById("dash-total").innerHTML = "";
            document.getElementById("dash-total").innerHTML = "LKR " + new Intl.NumberFormat("en-US",
                    {minimumFractionDigits: 2})
                    .format(total);

            // Order Count
            document.getElementById("dash-orders").innerHTML = "";
            document.getElementById("dash-orders").innerHTML = json.orderCount;

            // Product Count
            document.getElementById("dash-products").innerHTML = "";
            document.getElementById("dash-products").innerHTML = json.productCount;

            // User Count
            document.getElementById("dash-users").innerHTML = "";
            document.getElementById("dash-users").innerHTML = json.userCount;

            // Low Stock Table
            let lowStockContainer = document.getElementById("dash-low-stock-container");
            lowStockContainer.innerHTML = "";

            json.lowStockList.forEach(item => {
                let tableData = `<tr>
                                    <td>${item.id}</td>
                                    <td><div class="table-title" title="${item.title}">${item.title}</div></td>
                                    <td>${item.qty}</td>    
                                </tr>`;
                lowStockContainer.innerHTML += tableData;
            });

        } else {
            notifyError("Something went wrong!");
        }
    } else {
        notifyError("Something went wrong with dashboard data loading!");
    }
}



