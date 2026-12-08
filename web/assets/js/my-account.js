/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function getUserAndAddressData() {

    const response = await fetch("MyAccount");

    if (response.ok) {

        const json = await response.json();

        document.getElementById("firstName").value = json.firstName;
        document.getElementById("lastName").value = json.lastName;
        document.getElementById("joinedDate").value = json.since;
        document.getElementById("mobile").value = json.mobile;
        document.getElementById("email").value = json.email;
        document.getElementById("currentPassword").value = json.password;

        if (json.message !== "empty") {

            //Profile Tab (Last updated User Address)
            const firstAddress = json.addressList[0];
            document.getElementById("lineOne").value = firstAddress.line1;
            document.getElementById("lineTwo").value = firstAddress.line2;
            document.getElementById("postalCode").value = firstAddress.postal_code;
            document.getElementById("citySelect").value = parseInt(firstAddress.city.id);

            //Address Tab
            const addressContainer = document.getElementById("address-container");
            addressContainer.innerHTML = "";

            json.addressList.forEach(address => {

                let addressCardData = `<div class="address-card">
                                            <p class="mb-1">${address.line1},</p>
                                            <p class="mb-1">${address.line2},</p>
                                            <p class="mb-1">${address.city.name}</p>
                                            <p class="mb-3">${address.postal_code}</p>
                                        </div>`;
                addressContainer.innerHTML += addressCardData;

            });

        } else {
            //Profile Tab
            document.getElementById("lineOne").value = "";
            document.getElementById("lineTwo").value = "";
            document.getElementById("postalCode").value = "";
            document.getElementById("citySelect").value = "";

            //Address Tab
            document.getElementById("address-card").classList.add("visually-hidden");
            document.getElementById("empty-address-view").classList.remove("visually-hidden");
        }



    }

}


async function getCityData() {

    const response = await fetch("CityData");

    if (response.ok) {
        const json = await response.json();
        const citySelect = document.getElementById("citySelect");

        json.forEach(city => {
            let option = document.createElement("option");
            option.innerHTML = city.name;
            option.value = city.id;
            citySelect.appendChild(option);
        });

    }

}

async function saveUserChanges() {

    const firstName = document.getElementById("firstName").value;
    const lastName = document.getElementById("lastName").value;
    const mobile = document.getElementById("mobile").value;
    const email = document.getElementById("email").value;
    const lineOne = document.getElementById("lineOne").value;
    const lineTwo = document.getElementById("lineTwo").value;
    const postalCode = document.getElementById("postalCode").value;
    const cityId = document.getElementById("citySelect").value;
    const currentPassword = document.getElementById("currentPassword").value;
    const newPassword = document.getElementById("newPassword").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    const userDataObject = {
        firstName: firstName,
        lastName: lastName,
        mobile: mobile,
        email: email,
        lineOne: lineOne,
        lineTwo: lineTwo,
        postalCode: postalCode,
        cityId: cityId,
        currentPassword: currentPassword,
        newPassword: newPassword,
        confirmPassword: confirmPassword
    };

    const userDataJSON = JSON.stringify(userDataObject);

    const response = await fetch("MyAccount", {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: userDataJSON
    });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            if (json.message === "success") {
                notifySuccess("Your Account successfully Updated")
                getUserAndAddressData();
            } else {
                notifyError(json.message);
            }
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Something went wrong");
    }

}