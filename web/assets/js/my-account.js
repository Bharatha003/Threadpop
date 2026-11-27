/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function getUserData() {

    const response = await fetch("MyAccount");

    if (response.ok) {

        const json = await response.json();

        document.getElementById("firstName").value = json.firstName;
        document.getElementById("lastName").value = json.lastName;
        document.getElementById("joinedDate").value = json.since;
        document.getElementById("currentPassword").value = json.password;

        //Last updated User Address
        if (json.message !== "empty") {
            const address = json.addressList[0];
            document.getElementById("lineOne").value = address.line1;
            document.getElementById("lineTwo").value = address.line2;
            document.getElementById("postalCode").value = address.postal_code;
            document.getElementById("citySelect").value = parseInt(address.city.id);
        } else {
            document.getElementById("lineOne").value = "";
            document.getElementById("lineTwo").value = "";
            document.getElementById("postalCode").value = "";
            document.getElementById("citySelect").value = "";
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
                getUserData();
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