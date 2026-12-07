/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

// My Products---
async function loadProductTableData(firstResult) {

    const response = await fetch("LoadProductTableData?fr=" + firstResult);

    if (response.ok) {
        const json = await response.json();

        if (json.status) {
            updateProductTableView(json);
        } else {
            if (json.message === "empty") {
                document.getElementById("product-table").classList.add("visually-hidden");
                document.getElementById("empty-product-view").classList.remove("visually-hidden");
            } else {
                notifyError(json.message);
            }
        }
    } else {
        notifyError("Something went wrong with loading My Products!");
    }

}

let paginationBtn = document.getElementById("pt-pagination-btn");
let currentPage = 0;

function updateProductTableView(json) {

    //Table Rows
    const productContainer = document.getElementById("product-container");
    productContainer.innerHTML = "";

    json.productList.forEach(product => {
        let tableData = `<tr>
                            <td class="fw-bold">${product.id}</td>
                            <td><div class="table-title" title="${product.title}">${product.title}</div></td>
                            <td>LKR ${new Intl.NumberFormat("en-US",
                {minimumFractionDigits: 2})
                .format(product.price)}</td>
                            <td>${product.qty}</td>
                            <td>${product.category.name}</td>
                            <td>${product.brand.name}</td>
                            <td>${product.size.value}</td>
                            <td>${product.material.name}</td>
                            <td>${product.status.id === 1 ? "Active" : "Inactive"}</td>
                            <td class="text-center"><a href="single-product.html?id=${product.id}" title="View Product"><img src="product-images/${product.id}/image1.png" style="height: 50px;" alt="${product.title}"/></a></td>
                        </tr>`;
        productContainer.innerHTML += tableData;
    });

    //Pagination
    let paginationContainer = document.getElementById("pt-pagination-container");
    paginationContainer.innerHTML = "";

    let productCount = json.productCount;

    let productsPerPage = 5;
    let pages = Math.ceil(productCount / productsPerPage);

    //Previous Button
    if (currentPage !== 0) {
        let paginationPrevBtnClone = paginationBtn.cloneNode(true);

        paginationPrevBtnClone.innerHTML = '<i class="fas fa-chevron-left"></i>';
        paginationPrevBtnClone.addEventListener(
                "click", (e) => {
            currentPage--;
            loadProductTableData(currentPage * productsPerPage);
            e.preventDefault();
        });
        paginationContainer.appendChild(paginationPrevBtnClone);
    }

    //Middle Buttons
    for (let i = 0; i < pages; i++) {
        let paginationMiddleBtnClone = paginationBtn.cloneNode(true);

        paginationMiddleBtnClone.innerHTML = i + 1;
        paginationMiddleBtnClone.addEventListener(
                "click", (e) => {
            currentPage = i;
            loadProductTableData(i * productsPerPage);
            e.preventDefault();
        });

        if (i === Number(currentPage)) {
            paginationMiddleBtnClone.className = "active";
        } else {
            paginationMiddleBtnClone.className = "";
        }
        paginationContainer.appendChild(paginationMiddleBtnClone);
    }

    //Next Button
    if (currentPage !== (pages - 1)) {
        let paginationNextBtnClone = paginationBtn.cloneNode(true);

        paginationNextBtnClone.innerHTML = '<i class="fas fa-chevron-right"></i>';
        paginationNextBtnClone.addEventListener(
                "click", (e) => {
            currentPage++;
            loadProductTableData(currentPage * productsPerPage);
            e.preventDefault();
        });
        paginationContainer.appendChild(paginationNextBtnClone);
    }

}


// Add Product---
async function loadProductData() {

    const response = await fetch("LoadProductData");

    //Load Dropdown Lists
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            loadSelect("brand", json.brandList, "name");
            loadSelect("category", json.categoryList, "name");
            loadSelect("material", json.materialList, "name");
            loadSelect("size", json.sizeList, "value");
        } else {
            notifyError("Something went wrong!");
        }
    } else {
        notifyError("Something went wrong with loading Product Data!");
    }

}

function loadSelect(selectId, items, property) {
    //Display Dropdown Lists
    const select = document.getElementById(selectId);
    items.forEach(item => {
        const option = document.createElement("option");
        option.value = item.id;
        option.innerHTML = item[property];
        select.appendChild(option);
    });

}

async function saveProduct() {

    const title = document.getElementById("title").value;
    const brandId = document.getElementById("brand").value;
    const price = document.getElementById("price").value;
    const qty = document.getElementById("qty").value;
    const categoryId = document.getElementById("category").value;
    const materialId = document.getElementById("material").value;
    const sizeId = document.getElementById("size").value;
    const description = document.getElementById("description").value;

    const image1 = document.getElementById("img1").files[0];
    const image2 = document.getElementById("img2").files[0];
    const image3 = document.getElementById("img3").files[0];

    const form = new FormData();
    form.append("title", title);
    form.append("brandId", brandId);
    form.append("price", price);
    form.append("qty", qty);
    form.append("categoryId", categoryId);
    form.append("materialId", materialId);
    form.append("sizeId", sizeId);
    form.append("description", description);
    form.append("image1", image1);
    form.append("image2", image2);
    form.append("image3", image3);

    const response = await fetch("SaveProduct", {
        method: "POST",
        body: form
    });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            document.getElementById("title").value = "";
            document.getElementById("brand").value = 0;
            document.getElementById("price").value = "0.00";
            document.getElementById("qty").value = 1;
            document.getElementById("category").value = 0;
            document.getElementById("material").value = 0;
            document.getElementById("size").value = 0;
            document.getElementById("description").value = "";
            document.getElementById("img1").value = "";
            document.getElementById("img2").value = "";
            document.getElementById("img3").value = "";

            notifySuccess("New Product Added Successfully");
            loadProductTableData();
        } else {
            if (json.message === "login") {
                window.location = "sign-in.html";
            } else {
                notifyError(json.message);
            }
        }
    } else {
        notifyError("Something went wrong with Product Registration!");
    }

}