/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function loadAddressData() {

    const response = await fetch("LoadAddressData");

    console.log(response);
    if (response.ok) {
        const json = await response.json();
        console.log(json);
        if (json.status) {
            renderAddressCard(json);
        } else {
            if (json.message === "empty") {
                document.getElementById("address-card").classList.add("visually-hidden");
                document.getElementById("empty-address-view").classList.remove("visually-hidden");
            } else {
                notifyError(json.message);
            }
        }
    } else {
        notifyError(json.message);
    }

}

function renderAddressCard(json) {

    const addressContainer = document.getElementById("address-container");
    addressContainer.innerHTML = "";

    console.log(json.addressList);
    json.addressList.forEach(address => {

        let addressCardData = `<div class="address-card">
                                    <p class="mb-1">${address.line1},</p>
                                    <p class="mb-1">${address.line2},</p>
                                    <p class="mb-1">${address.city.name}</p>
                                    <p class="mb-3">${address.postal_code}</p>
                                </div>`;
        addressContainer.innerHTML += addressCardData;

    });

}
