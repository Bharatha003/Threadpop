/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function loadOrdersCardsData(firstResult) {

    const response = await fetch("LoadOrdersCardsData?fr=" + firstResult);

    if (response.ok) {
        const json = await response.json();

        if (json.status) {
            updateOrderCardsView(json);
        } else {
            if (json.message === "empty") {
                document.getElementById("order-container").classList.add("visually-hidden");
                document.getElementById("ot-pagination-container").classList.add("visually-hidden");
                document.getElementById("empty-order-view").classList.remove("visually-hidden");
            } else {
                notifyError(json.message);
            }
        }
    } else {
        notifyError("something went wrong with My Orders!");
    }

}

const orderCard = document.getElementById("order-card");
let otPaginationBtn = document.getElementById("ot-pagination-btn");
let otCurrentPage = 0;

function updateOrderCardsView(json) {

    // Order Cards
    const orderContainer = document.getElementById("order-container");
    orderContainer.innerHTML = "";

    let otPaginationContainer = document.getElementById("ot-pagination-container");

    let ordersCount = json.orderCount;

    // Empty View
    if (ordersCount === 0) {
        orderContainer.classList.add("visually-hidden");
        otPaginationContainer.classList.add("visually-hidden");
        document.getElementById("empty-order-view").classList.remove("visually-hidden");
    }

    json.orderList.forEach(orders => {
        let orderCardClone = orderCard.cloneNode(true);

        let total = 0;

        orderCardClone.querySelector("#order-id").innerHTML = "#" + orders.id;
        orderCardClone.querySelector("#order-date").innerHTML = orders.created_at;

        const itemsBody = orderCardClone.querySelector("#order-item-container");
        itemsBody.innerHTML = "";

        // Order Items
        json.orderItemList.forEach(items => {
            console.log("compare:", items.order.id, orders.id, items.order.id === orders.id);
            if (items.order.id === orders.id) {
                let tableData = `<tr>
                                    <td><div class="table-otitle" title="${items.product.title}">${items.product.title}</div></td>
                                    <td class="text-center">${items.qty}</td>
                                    <td class="text-center">LKR ${new Intl.NumberFormat("en-US",
                        {minimumFractionDigits: 2})
                        .format(items.qty * items.product.price)}</td>
                                    <td class="text-center">${items.orderStatus.value}</td>
                                </tr>`;
                console.log("order", orders.id, "rows:", itemsBody.querySelectorAll("tr").length);
                orderCardClone.querySelector("#order-item-container").innerHTML += tableData;

                total += items.qty * items.product.price;
            }
        });

        orderCardClone.querySelector("#order-total").innerHTML = "LKR " + new Intl.NumberFormat("en-US",
                {minimumFractionDigits: 2})
                .format(total);

        orderContainer.appendChild(orderCardClone);
    });

    // Paginatipn
    otPaginationContainer.innerHTML = "";

    let ordersPerPage = 5;
    let pages = Math.ceil(ordersCount / ordersPerPage);

    //Previous Button
    if (otCurrentPage !== 0) {
        let paginationPrevBtnClone = otPaginationBtn.cloneNode(true);

        paginationPrevBtnClone.innerHTML = '<i class="fas fa-chevron-left"></i>';
        paginationPrevBtnClone.addEventListener(
                "click", (e) => {
            otCurrentPage--;
            loadOrdersCardsData(otCurrentPage * ordersPerPage);
            e.preventDefault();
        });
        otPaginationContainer.appendChild(paginationPrevBtnClone);
    }

    //Middle Buttons
    for (let i = 0; i < pages; i++) {
        let paginationMiddleBtnClone = otPaginationBtn.cloneNode(true);

        paginationMiddleBtnClone.innerHTML = i + 1;
        paginationMiddleBtnClone.addEventListener(
                "click", (e) => {
            otCurrentPage = i;
            loadOrdersCardsData(i * ordersPerPage);
            e.preventDefault();
        });

        if (i === Number(otCurrentPage)) {
            paginationMiddleBtnClone.className = "active";
        } else {
            paginationMiddleBtnClone.className = "";
        }
        otPaginationContainer.appendChild(paginationMiddleBtnClone);
    }

    //Next Button
    if (otCurrentPage !== (pages - 1)) {
        let paginationNextBtnClone = otPaginationBtn.cloneNode(true);

        paginationNextBtnClone.innerHTML = '<i class="fas fa-chevron-right"></i>';
        paginationNextBtnClone.addEventListener(
                "click", (e) => {
            otCurrentPage++;
            loadOrdersCardsData(otCurrentPage * ordersPerPage);
            e.preventDefault();
        });
        otPaginationContainer.appendChild(paginationNextBtnClone);
    }

}