/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function loadAddressData() {

    const response = await fetch("LoadAddressData");

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            renderAddressCard(json);
        } else if (json.message === "empty") {
            document.getElementById("empty_address_view").classList.remove("visually-hidden");
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Something went wrong")
    }

}

const address_card = document.getElementById("address_card");

function renderAddressCard(json) {
    
    const addressListingBox = document.getElementById("addressList");
    addressListingBox.innerHTML = "";
    
    json.addressList.forEach(address => {
        let address_card_clone = address_card.cloneNode(true);
        address_card_clone.querySelector("#address_card_name").innerHTML = address.user_id.name;
        address_card_clone.querySelector("#address_card_line1").innerHTML = address.line1;
        address_card_clone.querySelector("#address_card_line2").innerHTML = address.line2;
        address_card_clone.querySelector("#address_card_pcode").innerHTML = address.postal_code;
        address_card_clone.querySelector("#address_card_city").innerHTML = address.city_id.name;
        addressListingBox.appendChild(address_card_clone);
    });
    
}
