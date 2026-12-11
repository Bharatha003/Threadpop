/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

// Payment complete
payhere.onCompleted = function onCompleted(orderId) {
    notifySuccess("Payment completed. OrderID:" + orderId);
    //Redirect to home page
    window.location.href = "index.html";
};

// Payment window closed
payhere.onDismissed = function onDismissed() {
    // Note: Prompt user to pay again or show an error page
    console.log("Payment dismissed");
};

// Error occurred
payhere.onError = function onError(error) {
    // Note: show an error page
    console.log("Error:" + error);
};

async function loadCheckoutData() {

    const response = await fetch("LoadCheckoutData");

    if (response.ok) {
        const json = await response.json();

        if (json.status) {

            const userAddress = json.userAddress;
            const cityList = json.cityList;
            const cartItems = json.cartList;
            const deliveryTypes = json.deliveryTypes;

            // Load Cities
            let citySelect = document.getElementById("city-select");

            cityList.forEach(city => {
                let option = document.createElement("option");
                option.value = city.id;
                option.innerHTML = city.name;
                citySelect.appendChild(option);
            });

            // Load Current Address
            const currentAddressCheckbox = document.getElementById("current-address");
            currentAddressCheckbox.addEventListener("change", function () {

                let lineOne = document.getElementById("line-one");
                let lineTwo = document.getElementById("line-two");
                let postalCode = document.getElementById("postal-code");

                if (currentAddressCheckbox.checked) {
                    citySelect.value = userAddress.city.id;
                    citySelect.disabled = true;
                    citySelect.dispatchEvent(new Event("change"));
                    lineOne.value = userAddress.line1;
                    lineTwo.value = userAddress.line2;
                    postalCode.value = userAddress.postal_code;
                } else {
                    citySelect.value = 0;
                    citySelect.disabled = false;
                    citySelect.dispatchEvent(new Event("change"));
                    lineOne.value = "";
                    lineTwo.value = "";
                    postalCode.value = "";
                }

            });

            // Summary Items Loading
            let siContainer = document.getElementById("summary-items-container");
            let siCard = document.getElementById("summary-items-card");

            siContainer.innerHTML = "";

            let total = 0;
            let subTotal = 0;
            let itemCount = 0;
            cartItems.forEach(cart => {
                let siCardClone = siCard.cloneNode(true);
                siCardClone.querySelector("#summary-items-img").src = "product-images//" + cart.product.id + "//image1.png";
                siCardClone.querySelector("#summary-items-img").alt = cart.product.id;
                siCardClone.querySelector("#summary-items-title").innerHTML = cart.product.title;
                siCardClone.querySelector("#summary-items-title").title = cart.product.title;
                siCardClone.querySelector("#summary-items-qty").innerHTML = cart.qty;

                itemCount += cart.qty;
                let itemSubTotal = Number(cart.qty) * Number(cart.product.price);
                siCardClone.querySelector("#summary-items-price").innerHTML = "LKR " + new Intl.NumberFormat(
                        "en-US",
                        {minimumFractionDigits: 2})
                        .format(itemSubTotal);

                siContainer.appendChild(siCardClone);
                subTotal += itemSubTotal;
            });

            // Total Item Count
            document.getElementById("total-qty").innerHTML = itemCount;

            // Total Subtotal
            document.getElementById("subtotal").innerHTML = "LKR " + new Intl.NumberFormat(
                    "en-US",
                    {minimumFractionDigits: 2})
                    .format(subTotal);
            ;

            // Shipping Charges
            let shippingCharges = 0;
            citySelect.addEventListener("change", (e) => {
                let cityName = citySelect.options[citySelect.selectedIndex].innerHTML;

                if (citySelect.value === "0") {
                    // Current Address Unchecked
                    shippingCharges = 0;
                } else if (cityName === "Kandy") {
                    // Within Kandy
                    shippingCharges = itemCount * deliveryTypes[0].price;
                } else {
                    // Out of Kandy
                    shippingCharges = itemCount * deliveryTypes[1].price;
                }

                document.getElementById("shipping").innerHTML = "LKR " + new Intl.NumberFormat(
                        "en-US",
                        {minimumFractionDigits: 2})
                        .format(shippingCharges);

                // Total
                document.getElementById("total").innerHTML = "LKR " + new Intl.NumberFormat(
                        "en-US",
                        {minimumFractionDigits: 2})
                        .format(shippingCharges + subTotal);
            });

        } else {
            // Empty Cart
            if (json.message === "empty-cart") {
                notifyError("Empty cart. Please add some products!");
                window.location = "index.html";
            } else {
                notifyError(json.message);
            }
        }
    } else {
        // Not a Valid User
        if (response.status === 401) {
            notifyError("You are not a Valid user");
            window.location = "sign-in.html";
        }
    }

}

async function checkout() {

    let currentAddressCheckbox = document.getElementById("current-address").checked;
    let lineOne = document.getElementById("line-one");
    let lineTwo = document.getElementById("line-two");
    let citySelect = document.getElementById("city-select");
    let postalCode = document.getElementById("postal-code");

    let data = {
        isCurrentAddress: currentAddressCheckbox,
        lineOne: lineOne.value,
        lineTwo: lineTwo.value,
        citySelect: citySelect.value,
        postalCode: postalCode.value
    };

    let dataJSON = JSON.stringify(data);

    const response = await fetch("Checkout", {
        method: "POST",
        header: {
            "Content-Type": "application/json"
        },
        body: dataJSON
    });

    if (response.ok) {
        const json = await response.json();

        if (json.status) {
            // Payment Start
            payhere.startPayment(json.payHereJson);
            notifySuccess(json.message);
        } else {
            if (json.message === "expire") {
                notifyInfo("Session expired. Please log in again");
                window.location = "sign-in.html";
            } else {
                notifyError(json.message);
            }
        }
    } else {
        notifyError("Somthing went wrong with checkout processing. Please try again!");
    }

}