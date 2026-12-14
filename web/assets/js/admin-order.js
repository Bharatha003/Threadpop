/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function loadAdminOrderTableData(firstResult) {

    const searchText = document.getElementById("admin-order-text").value.trim();
    const sortValue = document.getElementById("admin-order-sort").value;

    const data = {
        firstResult: firstResult,
        searchText: searchText,
        sortValue: sortValue
    };

    const dataJSON = JSON.stringify(data);

    const response = await fetch("LoadAdminOrderTableData",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: dataJSON
            });

    if (response.ok) {
        const json = await response.json();

        if (json.status) {
            updateAdminOrderTableView(json);
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Something went wrong with order management loading!");
    }

}

let orderPaginationBtn = document.getElementById("admin-order-pagination-btn");
let orderCurrentPage = 0;

function updateAdminOrderTableView(json) {

    const orderContainer = document.getElementById("admin-order-container");
    orderContainer.innerHTML = "";

    let orderPaginationContainer = document.getElementById("admin-order-pagination");

    let orderItemCount = json.allOrderCount;

    // Empty View
    if (orderItemCount === 0) {
        document.getElementById("admin-order-table").classList.add("visually-hidden");
        orderPaginationContainer.classList.add("visually-hidden");
        document.getElementById("admin-order-empty-view").classList.remove("visually-hidden");
    } else {
        document.getElementById("admin-order-table").classList.remove("visually-hidden");
        orderPaginationContainer.classList.remove("visually-hidden");
        document.getElementById("admin-order-empty-view").classList.add("visually-hidden");
    }

    //Table Rows
    json.allOrderItemList.forEach(item => {
        let total = item.qty * item.product.price;

        let tableData = `<tr>
                            <td>${item.order.id}</td>
                            <td>${item.id}</td>
                            <td>${item.order.created_at}</td>
                            <td><div class="table-title" title="${item.product.title}">${item.product.title}</div></td>
                            <td>${item.qty}</td>
                            <td>LKR ${new Intl.NumberFormat("en-US",
                {minimumFractionDigits: 2})
                .format(total)}</td>
                            <td>${item.order.user.id}</td>
                            <td>${item.orderStatus.value}</td>
                            <td>
                                <button type="button" class="icon-btn" id="admin-order-modal-btn" onclick="showOrderStatusModal(${item.orderStatus.id},${item.id});" title="Edit Status">
                                    <i class="fas fa-pen"></i>
                                </button>
                            </td>
                        </tr>`;

        orderContainer.innerHTML += tableData;
    });

    //Pagination
    orderPaginationContainer.innerHTML = "";

    let orderPerPage = 10;
    let orderPages = Math.ceil(orderItemCount / orderPerPage);

    //Previous Button
    if (orderCurrentPage !== 0) {
        let paginationPrevBtnClone = orderPaginationBtn.cloneNode(true);

        paginationPrevBtnClone.innerHTML = '<i class="fas fa-chevron-left"></i>';
        paginationPrevBtnClone.addEventListener(
                "click", (e) => {
            orderCurrentPage--;
            loadAdminOrderTableData(orderCurrentPage * orderPerPage);
            e.preventDefault();
        });
        orderPaginationContainer.appendChild(paginationPrevBtnClone);
    }

    //Middle Buttons
    for (let i = 0; i < orderPages; i++) {
        let paginationMiddleBtnClone = orderPaginationBtn.cloneNode(true);

        paginationMiddleBtnClone.innerHTML = i + 1;
        paginationMiddleBtnClone.addEventListener(
                "click", (e) => {
            orderCurrentPage = i;
            loadAdminOrderTableData(i * orderPerPage);
            e.preventDefault();
        });

        if (i === Number(orderCurrentPage)) {
            paginationMiddleBtnClone.className = "active";
        } else {
            paginationMiddleBtnClone.className = "";
        }
        orderPaginationContainer.appendChild(paginationMiddleBtnClone);
    }

    //Next Button
    if (orderCurrentPage !== (orderPages - 1)) {
        let paginationNextBtnClone = orderPaginationBtn.cloneNode(true);

        paginationNextBtnClone.innerHTML = '<i class="fas fa-chevron-right"></i>';
        paginationNextBtnClone.addEventListener(
                "click", (e) => {
            orderCurrentPage++;
            loadAdminOrderTableData(orderCurrentPage * orderPerPage);
            e.preventDefault();
        });
        orderPaginationContainer.appendChild(paginationNextBtnClone);
    }

}

let om;

async function showOrderStatusModal(orderStatusId, orderItemId) {

    const orderModal = document.getElementById("admin-order-modal");
    const orderId = document.getElementById("admin-order-modal-id");
    const select = document.getElementById("admin-order-modal-status");
    select.innerHTML = "";

    const response = await fetch("LoadAdminOrderTableData?osid=" + orderStatusId + "&oiid=" + orderItemId);

    if (response.ok) {
        const json = await response.json();

        if (json.status) {

            // Show Modal
            om = new bootstrap.Modal(orderModal);
            om.show();

            // Set Order Item Id
            orderId.innerHTML = json.orderItemId;

            //Display Dropdown Lists
            json.statusList.forEach(item => {
                const option = document.createElement("option");
                option.value = item.id;
                option.innerHTML = item.value;
                select.appendChild(option);
            });

            // Set Product Order Status 
            select.value = json.orderStatusId;

        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Something went wrong with order modal showing!")
    }

}

async function changeOrderStatus() {

    const orderItemId = document.getElementById("admin-order-modal-id").innerHTML;
    const orderStatusId = document.getElementById("admin-order-modal-status").value;

    const data = {
        orderItemId: orderItemId,
        orderStatusId: orderStatusId
    };

    const dataJSON = JSON.stringify(data);

    const response = await fetch("LoadAdminOrderTableData",
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: dataJSON
            });

    if (response.ok) {
        const json = await response.json();

        if (json.status) {
            // Close Modal
            om.hide();
            
            notifySuccess(json.message);
            loadAdminOrderTableData(0);
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Something went wrong with order status changing!");
    }

}