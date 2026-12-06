/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function loadData() {

    const response = await fetch("LoadData");

    if (response.ok) {
        const json = await response.json();

        if (json.status) {
            loadOptions("category", json.categoryList, "name");
            loadOptions("brand", json.brandList, "name");
            loadOptions("material", json.materialList, "name");
            loadOptions("size", json.sizeList, "value");

            searchProduct(0);
        } else {
            notifyError("Something went wrong!");
        }
    } else {
        notifyError("Something went wrong with product loading!")
    }

}

function loadOptions(prefix, dataList, property) {

    let options = document.querySelector("#" + prefix + "-options");
    let li = document.querySelector("#" + prefix + "-li");
    options.innerHTML = "";

    // All button
    let allBtn = li.cloneNode(true);
    allBtn.querySelector("a").classList.add("selected");
    options.appendChild(allBtn);

    dataList.forEach(item => {
        let li_clone = li.cloneNode(true);

        li_clone.querySelector("#" + prefix + "-a").innerHTML = item[property];
        options.appendChild(li_clone);
    });

    const all_li = document.querySelectorAll("#" + prefix + "-options li a");
    all_li.forEach(list => {
        list.addEventListener("click", function () {
            all_li.forEach(y => {
                y.classList.remove("selected");
            });
            this.classList.add("selected");
        });
    });

}

async function searchProduct(firstResult) {

    const searchText = document.getElementById("search-text").value.trim();
    // "All" -> Empty String, give "All"
    const categoryName = document.querySelector("#category-options a.selected")?.textContent.trim() || "All";
    const brandName = document.querySelector("#brand-options a.selected")?.textContent.trim() || "All";
    const materialName = document.querySelector("#material-options a.selected")?.textContent.trim() || "All";
    const sizeValue = document.querySelector("#size-options a.selected")?.textContent.trim() || "All";
    // "0" -> Empty String, give "0"
    const minPrice = document.getElementById("min-price").value.trim() || "0";
    const maxPrice = document.getElementById("max-price").value.trim() || "0";

    const sortValue = document.getElementById("st-sort").value;

    const data = {
        firstResult: firstResult,
        searchText: searchText,
        categoryName: categoryName,
        brandName: brandName,
        materialName: materialName,
        sizeValue: sizeValue,
        minPrice: minPrice,
        maxPrice: maxPrice,
        sortValue: sortValue
    };

    const dataJSON = JSON.stringify(data);

    const response = await fetch("SearchProduct",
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
            console.log(json);
            updateProductView(json);
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Somthing went wrong, Please try again later!");
    }

}

const productCard = document.getElementById("product-card");
let paginationButton = document.getElementById("pagination-btn");
let currentPage = 0;

function updateProductView(json) {

    const productContainer = document.getElementById("product-container");
    productContainer.innerHTML = "";

    let paginationContainer = document.getElementById("pagination-container");

    let allProductCount = json.allProductCount;

    // Empty View
    if (allProductCount === 0) {
        productContainer.classList.add("visually-hidden");
        paginationContainer.classList.add("visually-hidden");
        document.getElementById("empty-view").classList.remove("visually-hidden");
    }

    json.productList.forEach(product => {
        let productCardClone = productCard.cloneNode(true);

        productCardClone.querySelector("#product-card-img-a").href = "single-product.html?id=" + product.id;
        productCardClone.querySelector("#product-card-img").src = "product-images//" + product.id + "//image1.png";
        productCardClone.querySelector("#product-card-img").alt = product.id;
        productCardClone.querySelector("#product-card-title").innerHTML = product.title;
        productCardClone.querySelector("#product-card-title").title = product.title;
        productCardClone.querySelector("#product-card-category-badge").innerHTML = `<i class="fas fa-tag"></i> ` + product.category.name;
        productCardClone.querySelector("#product-card-size-badge").innerHTML = `<i class="fas fa-ruler-horizontal"></i> ` + product.size.value;
        productCardClone.querySelector("#product-card-price").innerHTML = "LKR " + new Intl.NumberFormat(
                "en-US",
                {minimumFractionDigits: 2})
                .format(product.price);
        ;
        productCardClone.querySelector("#product-card-add-to-cart").addEventListener(
                "click", (e) => {
            addToCart(product.id, 1);
            e.preventDefault();
        });

        productContainer.appendChild(productCardClone);
    });

    // Pagination
    paginationContainer.innerHTML = "";

    document.getElementById("all-product-count").innerHTML = "";
    document.getElementById("all-product-count").innerHTML = allProductCount;

    let productsPerPage = 6;
    let pages = Math.ceil(allProductCount / productsPerPage);

    // Previouse Button
    if (currentPage !== 0) {
        let paginationPrevBtnClone = paginationButton.cloneNode(true);

        paginationPrevBtnClone.innerHTML = '<i class="fas fa-chevron-left"></i>';
        paginationPrevBtnClone.addEventListener(
                "click", (e) => {
            currentPage--;
            searchProduct(currentPage * productsPerPage);
            e.preventDefault();
        });
        paginationContainer.appendChild(paginationPrevBtnClone);
    }

    // Middle Buttons
    for (let i = 0; i < pages; i++) {
        let paginationMiddleBtnClone = paginationButton.cloneNode(true);

        paginationMiddleBtnClone.innerHTML = i + 1;
        paginationMiddleBtnClone.addEventListener(
                "click", (e) => {
            currentPage = i;
            searchProduct(i * productsPerPage);
            e.preventDefault();
        });

        if (i === Number(currentPage)) {
            paginationMiddleBtnClone.className = "active";
        } else {
            paginationMiddleBtnClone.className = "";
        }

        paginationContainer.appendChild(paginationMiddleBtnClone);
    }

    // Next Buttons
    if (currentPage !== (pages - 1)) {
        let paginationNextBtnClone = paginationButton.cloneNode(true);

        paginationNextBtnClone.innerHTML = '<i class="fas fa-chevron-right"></i>';
        paginationNextBtnClone.addEventListener(
                "click", (e) => {
            currentPage++;
            searchProduct(currentPage * productsPerPage);
            e.preventDefault();
        });

        paginationContainer.appendChild(paginationNextBtnClone);
    }

}

function resetFilters() {
    window.location.reload();
}

async function addToCart(productId, qty) {

    const response = await fetch("AddToCart?prId=" + productId + "&qty=" + qty);

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            notifySuccess(json.message);
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Something went wrong with adding to Cart!");
    }

}