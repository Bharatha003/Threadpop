/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

function indexOnloadFunctions() {
    checkSessionCart();
    loadHomeData();
}

async function checkSessionCart() {

    const response = await fetch("CheckSessionCart");

    if (!response.ok) {
        notifyError("Something went wrong, Try again shortly!");
    }

}

async function loadHomeData() {

    const response = await fetch("LoadHomeData");

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            loadFeatureProducts(json.featureList);
            loadTrendingProducts(json.trendingList);
        } else {
            notifyError("Something went wrong!");
        }
    } else {
        notifyError("Something went wrong with Products loading!")
    }

}

function loadFeatureProducts(featureList) {

    const featureContainer = document.getElementById("feature-container");
    featureContainer.innerHTML = "";

    featureList.forEach(item => {
        let productCard = `<div class="col-lg-3 col-md-6 mb-4">
                                <div class="product-card">
                                    <div class="product-image">
                                        <a href="single-product.html?id=${item.id}">
                                            <img src="product-images/${item.id}/image1.png" alt="${item.id}">
                                        </a>
                                    </div>
                                    <div class="product-info">
                                        <div class="product-name" title="${item.title}">${item.title}</div>
                                        <div class="product-badges">
                                            <span class="product-badge-item badge-category"><i class="fas fa-tag"></i>
                                                ${item.category.name}
                                            </span>
                                            <span class="product-badge-item badge-size"><i class="fas fa-ruler-horizontal"></i>
                                                ${item.size.value}
                                            </span>
                                        </div>
                                        <div class="product-price">
                                            <span class="current-price">LKR ${new Intl.NumberFormat(
                "en-US",
                {minimumFractionDigits: 2})
                .format(item.price)}
                                            </span>
                                        </div>
                                        <div class="product-actions">
                                            <button class="btn-add-cart" onclick="addToCart(${item.id},1)"><i class="fas fa-cart-plus"></i> Add to Cart</button>
                                        </div>
                                    </div>
                                </div>
                            </div>`;
        featureContainer.innerHTML += productCard;
    });

}

function loadTrendingProducts(trendingList) {

    const trendingContainer = document.getElementById("trending-container");
    trendingContainer.innerHTML = "";

    trendingList.forEach(item => {
        let productCard = `<div class="col-lg-3 col-md-6 mb-4">
                                <div class="product-card">
                                    <div class="product-image">
                                        <a href="single-product.html?id=${item.id}">
                                            <img src="product-images/${item.id}/image1.png" alt="${item.id}">
                                        </a>
                                    </div>
                                    <div class="product-info">
                                        <div class="product-name" title="${item.title}">${item.title}</div>
                                        <div class="product-badges">
                                            <span class="product-badge-item badge-category"><i class="fas fa-tag"></i>
                                                ${item.category.name}
                                            </span>
                                            <span class="product-badge-item badge-size"><i class="fas fa-ruler-horizontal"></i>
                                                ${item.size.value}
                                            </span>
                                        </div>
                                        <div class="product-price">
                                            <span class="current-price">LKR ${new Intl.NumberFormat(
                "en-US",
                {minimumFractionDigits: 2})
                .format(item.price)}
                                            </span>
                                        </div>
                                        <div class="product-actions">
                                            <button class="btn-add-cart" onclick="addToCart(${item.id},1)"><i class="fas fa-cart-plus"></i> Add to Cart</button>
                                        </div>
                                    </div>
                                </div>
                            </div>`;
        trendingContainer.innerHTML += productCard;
    });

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
