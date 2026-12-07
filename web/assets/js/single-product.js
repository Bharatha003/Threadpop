/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function loadProductData() {

    const searchParams = new URLSearchParams(window.location.search);

    if (searchParams.has("id")) {

        const productId = searchParams.get("id");
        const response = await fetch("LoadSingleProduct?id=" + productId);

        if (response.ok) {

            const json = await response.json();

            if (json.status) {
                // Product Images
                document.getElementById("product-main-img").src = "product-images\\" + json.product.id + "\\image1.png";
                document.getElementById("product-main-img").alt = json.product.id;
                document.getElementById("product-img-one").src = "product-images\\" + json.product.id + "\\image1.png";
                document.getElementById("product-img-one").alt = json.product.id;
                document.getElementById("product-img-two").src = "product-images\\" + json.product.id + "\\image2.png";
                document.getElementById("product-img-two").alt = json.product.id;
                document.getElementById("product-img-three").src = "product-images\\" + json.product.id + "\\image3.png";
                document.getElementById("product-img-three").alt = json.product.id;

                // Product Details
                document.getElementById("product-title").innerHTML = json.product.title;
                document.getElementById("product-category").innerHTML = `<i class="fas fa-tag"></i> ` + json.product.category.name;
                document.getElementById("product-size").innerHTML = `<i class="fas fa-ruler-horizontal"></i> ` + json.product.size.value;
                document.getElementById("product-price").innerHTML = "LKR " + new Intl.NumberFormat(
                        "en-US",
                        {minimumFractionDigits: 2})
                        .format(json.product.price);
                ;
                document.getElementById("product-before-price").innerHTML = "LKR " + new Intl.NumberFormat(
                        "en-US",
                        {minimumFractionDigits: 2})
                        .format(json.product.price * 1.5);
                ;
                document.getElementById("product-brand").innerHTML = json.product.brand.name;
                document.getElementById("product-material").innerHTML = json.product.material.name;
                document.getElementById("product-qty").innerHTML = json.product.qty;
                document.getElementById("product-description").innerHTML = json.product.description;

                // Qty Decrease Button
                const decreaseBtn = document.getElementById("decrease-btn");
                decreaseBtn.addEventListener("click", (e) => {
                    decreaseQty(document.getElementById("add-to-cart-qty").value);
                    e.preventDefault();
                });

                // Check Qty Input
                const qtyInput = document.getElementById("add-to-cart-qty");
                qtyInput.addEventListener("change", (e) => {
                    checkQtyValue(document.getElementById("add-to-cart-qty").value, json.product.qty);
                    e.preventDefault();
                });

                // Qty Increase Button
                const increaseBtn = document.getElementById("increase-btn");
                increaseBtn.addEventListener("click", (e) => {
                    increaseQty(document.getElementById("add-to-cart-qty").value, json.product.qty);
                    e.preventDefault();
                });

                // Add to Cart Main Button
                const addToCartMainBtn = document.getElementById("add-to-cart-main-btn");
                addToCartMainBtn.addEventListener("click", (e) => {
                    addToCart(json.product.id, document.getElementById("add-to-cart-qty").value);
                    e.preventDefault();
                });

                // Similar Products
                let similarProductContainer = document.getElementById("similar-product-container");
                let similarProductCard = document.getElementById("similar-product-card");
                similarProductContainer.innerHTML = "";

                json.productList.forEach(item => {
                    let similarProductCardClone = similarProductCard.cloneNode(true);

                    similarProductCardClone.querySelector("#similar-product-img-a").href = "single-product.html?id=" + item.id;
                    similarProductCardClone.querySelector("#similar-product-img").src = "product-images\\" + item.id + "\\image1.png";
                    similarProductCardClone.querySelector("#similar-product-img").alt = item.id;
                    similarProductCardClone.querySelector("#similar-product-title").innerHTML = item.title;
                    similarProductCardClone.querySelector("#similar-product-title").title = item.title;
                    similarProductCardClone.querySelector("#similar-product-category").innerHTML = `<i class="fas fa-tag"></i> ` + item.category.name;
                    similarProductCardClone.querySelector("#similar-product-size").innerHTML = `<i class="fas fa-ruler-horizontal"></i> ` + item.size.value;
                    similarProductCardClone.querySelector("#similar-product-price").innerHTML = "LKR " + new Intl.NumberFormat(
                            "en-US",
                            {minimumFractionDigits: 2})
                            .format(item.price);
                    ;
                    similarProductCardClone.querySelector("#similar-product-add-to-cart-btn").addEventListener("click", (e) => {
                        addToCart(item.id, 1);
                        e.preventDefault();
                    });

                    similarProductContainer.appendChild(similarProductCardClone);
                });

            } else {
                window.location = "index.html";
            }

        } else {
            window.location = "index.html";
        }

    }

}

function decreaseQty(currentQtyValue) {

    let currentQty = parseInt(currentQtyValue);

    if (currentQty <= 1) {
        notifyError("You have reached to the Minimum Quantity!");
    } else {
        currentQty = currentQty - 1;
        document.getElementById("add-to-cart-qty").value = currentQty;
    }

}

function checkQtyValue(currentQtyValue, maxQtyValue) {

    let currentQty = parseInt(currentQtyValue);
    const maxQty = parseInt(maxQtyValue);

    if (currentQty <= 1) {
        document.getElementById("add-to-cart-qty").value = 1;
        notifyError("You have reached to the Minimum Quantity!");
    } else {

        if (currentQty <= maxQty) {
            document.getElementById("add-to-cart-qty").value = currentQty;
        } else {
            document.getElementById("add-to-cart-qty").value = 1;
            notifyError("You have reached to the Maximum Quantity!");
        }

    }

}

function increaseQty(currentQtyValue, maxQtyValue) {

    let currentQty = parseInt(currentQtyValue);
    const maxQty = parseInt(maxQtyValue);

    if (currentQty < maxQty) {
        currentQty = currentQty + 1;
        document.getElementById("add-to-cart-qty").value = currentQty;
    } else {
        notifyError("You have reached to the Maximum Quantity!");
    }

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