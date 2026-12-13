/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function loadAdminProductTableData(firstResult) {

    const searchText = document.getElementById("admin-product-text").value.trim();
    const sortValue = document.getElementById("admin-product-sort").value;

    const data = {
        firstResult: firstResult,
        searchText: searchText,
        sortValue: sortValue
    };

    const dataJSON = JSON.stringify(data);

    const response = await fetch("LoadAdminProductTableData",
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
            updateAdminProductTableView(json);
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Something went wrong with product management loading!");
    }

}

let productPaginationBtn = document.getElementById("admin-product-pagination-btn");
let productsCurrentPage = 0;

function updateAdminProductTableView(json) {

    //Table Rows
    const productContainer = document.getElementById("admin-product-container");
    productContainer.innerHTML = "";

    let productPaginationContainer = document.getElementById("admin-product-pagination");

    let productsCount = json.allProductsCount;

    // Empty View
    if (productsCount === 0) {
        document.getElementById("admin-product-table").classList.add("visually-hidden");
        productPaginationContainer.classList.add("visually-hidden");
        document.getElementById("admin-product-empty-view").classList.remove("visually-hidden");
    } else {
        document.getElementById("admin-product-table").classList.remove("visually-hidden");
        productPaginationContainer.classList.remove("visually-hidden");
        document.getElementById("admin-product-empty-view").classList.add("visually-hidden");
    }

    json.allProductsList.forEach(product => {
        let tableData = `<tr>
                            <td>${product.id}</td>
                            <td><div class="table-title" title="${product.title}">${product.title}</div></td>
                            <td>${product.category.name}</td>
                            <td>${product.brand.name}</td>
                            <td>LKR ${new Intl.NumberFormat("en-US",
                {minimumFractionDigits: 2})
                .format(product.price)}</td>
                            <td>${product.qty}</td>
                            <td>
                                <button type="button" class="status-badge ${product.status.name === "Active" ? `status-active` : `status-inactive`}" onclick="changeProductStatus(${product.id});" title="Change Status">
                                    ${product.status.name}
                                </button>
                            </td>
                            <td><span class="thumb"><img src="product-images/${product.id}/image1.png" style="height: 50px" alt="${product.id}"/></span></td>
                        </tr>`;

        productContainer.innerHTML += tableData;
    });

    //Pagination
    productPaginationContainer.innerHTML = "";

    let productsPerPage = 5;
    let productsPages = Math.ceil(productsCount / productsPerPage);

    //Previous Button
    if (productsCurrentPage !== 0) {
        let paginationPrevBtnClone = productPaginationBtn.cloneNode(true);

        paginationPrevBtnClone.innerHTML = '<i class="fas fa-chevron-left"></i>';
        paginationPrevBtnClone.addEventListener(
                "click", (e) => {
            productsCurrentPage--;
            loadAdminProductTableData(productsCurrentPage * productsPerPage);
            e.preventDefault();
        });
        productPaginationContainer.appendChild(paginationPrevBtnClone);
    }

    //Middle Buttons
    for (let i = 0; i < productsPages; i++) {
        let paginationMiddleBtnClone = productPaginationBtn.cloneNode(true);

        paginationMiddleBtnClone.innerHTML = i + 1;
        paginationMiddleBtnClone.addEventListener(
                "click", (e) => {
            productsCurrentPage = i;
            loadAdminProductTableData(i * productsPerPage);
            e.preventDefault();
        });

        if (i === Number(productsCurrentPage)) {
            paginationMiddleBtnClone.className = "active";
        } else {
            paginationMiddleBtnClone.className = "";
        }
        productPaginationContainer.appendChild(paginationMiddleBtnClone);
    }

    //Next Button
    if (productsCurrentPage !== (productsPages - 1)) {
        let paginationNextBtnClone = productPaginationBtn.cloneNode(true);

        paginationNextBtnClone.innerHTML = '<i class="fas fa-chevron-right"></i>';
        paginationNextBtnClone.addEventListener(
                "click", (e) => {
            productsCurrentPage++;
            loadAdminProductTableData(productsCurrentPage * productsPerPage);
            e.preventDefault();
        });
        productPaginationContainer.appendChild(paginationNextBtnClone);
    }

}

async function changeProductStatus(productId) {

    const data = {
        productId: productId
    };

    const dataJSON = JSON.stringify(data);

    const response = await fetch("LoadAdminProductTableData",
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
            notifySuccess(json.message);
            loadAdminProductTableData(0);
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Something went wrong with product status changing!");
    }

}