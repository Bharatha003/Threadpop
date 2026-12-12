/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function  cartOnLoadFunctions() {

    const response = await fetch("CheckSessionCart");

    if (!response.ok) {
        notifyError("Something went wrong, Try again shortly!");
    }
    
    loadCartItems();

}

async function loadCartItems() {

    const cartContainer = document.getElementById("cart-container");
    cartContainer.innerHTML = "";

    const response = await fetch("LoadCartItems");

    if (response.ok) {

        const json = await response.json();

        if (json.status) {

            document.getElementById("cart-view").classList.remove("visually-hidden");
            document.getElementById("empty-cart-view").classList.add("visually-hidden");

            // Item Card
            let total = 0;
            let totalQty = 0;

            json.cartList.forEach(cart => {

                let productSubTotal = cart.product.price * cart.qty;
                total += productSubTotal;
                totalQty += cart.qty;

                let tableData = `<div id="cartItems">
                                    <div class="cart-item">
                                        <div class="cart-thumb">
                                            <a href="single-product.html?id=${cart.product.id}">
                                                <img src="product-images/${cart.product.id}/image1.png" alt="${cart.product.id}">
                                            </a>
                                        </div>
                                        <div class="cart-details">
                                            <div class="cart-name" title="${cart.product.title}">${cart.product.title}</div>
                                            <div class="cart-unit">LKR ${new Intl.NumberFormat("en-US",
                        {minimumFractionDigits: 2})
                        .format(cart.product.price)}
                                            </div>
                                        </div>
                                        <div class="qty-control">
                                            <button onclick="decreaseQty(${cart.product.id});" aria-label="Decrease">−</button>
                                            <input type="number" id="qty${cart.product.id}" value="${cart.qty}" min="1" readonly aria-label="Quantity"/>
                                            <button onclick="increaseQty(${cart.product.id});" aria-label="Increase">+</button>
                                        </div>
                                        <div class="cart-total">LKR ${new Intl.NumberFormat("en-US",
                        {minimumFractionDigits: 2})
                        .format(productSubTotal)}</div>
                                        <button class="remove-btn" onclick="removeFromCart(${cart.product.id})" title="Remove Item">
                                            <i class="fas fa-times"></i>
                                        </button>
                                    </div>
                                </div>`;

                cartContainer.innerHTML += tableData;

            });

            // Summary Card
            document.getElementById("total-qty").innerHTML = totalQty;
            document.getElementById("total-amount").innerHTML = "LKR " + new Intl.NumberFormat("en-US",
                    {minimumFractionDigits: 2})
                    .format(total);

        } else {
            if (json.message === "empty") {
                document.getElementById("cart-view").classList.add("visually-hidden");
                document.getElementById("empty-cart-view").classList.remove("visually-hidden");
            } else {
                notifyError(json.message);
            }
        }

    } else {
        notifyError("Something went wrong with Cart items loading!");
    }

}

async function decreaseQty(productId) {

    const qty = document.getElementById("qty" + productId);
    const newQty = parseInt(qty.value) - 1;

    if (newQty > 0) {

        const response = await fetch("UpdateCartQty?prId=" + productId + "&crtQty=" + newQty);

        if (response.ok) {

            const json = await response.json();

            if (json.status) {
                if (json.message === "success") {
//                    qty.value = newQty;
                    loadCartItems();
                } else {
                    notifyError(json.message);
                }
            } else {
                notifyError(json.message);
            }

        } else {
            notifyError("Something went wrong with Quantity decreasing!");
        }

    } else {
        notifyError("You have reached to the Minimum Quantity!");
    }

}

async function increaseQty(productId) {

    const qty = document.getElementById("qty" + productId);
    const newQty = parseInt(qty.value) + 1;

    const response = await fetch("UpdateCartQty?prId=" + productId + "&crtQty=" + newQty);

    if (response.ok) {

        const json = await response.json();

        if (json.status) {
            if (json.message === "success") {
//                qty.value = newQty;
                loadCartItems();
            } else {
                notifyError(json.message);
            }
        } else {
            notifyError(json.message);
        }

    } else {
        notifyError("Something went wrong with Quantity increasing!");
    }

}

async function removeFromCart(productId) {

    const response = await fetch("RemoveFromCart?prId=" + productId);

    if (response.ok) {

        const json = await response.json();

        if (json.status) {
            notifySuccess(json.message);
            loadCartItems();
        } else {
            notifyError(json.message);
        }

    } else {
        notifyError("Something went wrong with removing from Cart!");
    }

}

async function removeAllFromCart() {

    const response = await fetch("RemoveAllFromCart");

    if (response.ok) {

        const json = await response.json();

        if (json.status) {
            notifySuccess(json.message);
            loadCartItems();
        } else {
            notifyError(json.message);
        }

    } else {
        notifyError("Something went wrong with removing all from Cart!");
    }

}