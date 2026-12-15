/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

async function loadAdminUserTableData(firstResult) {

    const searchText = document.getElementById("admin-user-text").value.trim();
    const sortValue = document.getElementById("admin-user-sort").value;

    const data = {
        firstResult: firstResult,
        searchText: searchText,
        sortValue: sortValue
    };

    const dataJSON = JSON.stringify(data);

    const response = await fetch("LoadAdminUserTableData",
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
            updateAdminUserTableView(json);
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Something went wrong with user management loading!");
    }

}

let userPaginationBtn = document.getElementById("admin-user-pagination-btn");
let userCurrentPage = 0;

function updateAdminUserTableView(json) {

    const userContainer = document.getElementById("admin-user-container");
    userContainer.innerHTML = "";

    let userPaginationContainer = document.getElementById("admin-user-pagination");

    let userCount = json.allUserCount;

    // Empty View
    if (userCount === 0) {
        document.getElementById("admin-user-table").classList.add("visually-hidden");
        userPaginationContainer.classList.add("visually-hidden");
        document.getElementById("admin-user-empty-view").classList.remove("visually-hidden");
    } else {
        document.getElementById("admin-user-table").classList.remove("visually-hidden");
        userPaginationContainer.classList.remove("visually-hidden");
        document.getElementById("admin-user-empty-view").classList.add("visually-hidden");
    }

    //Table Rows
    json.allUserList.forEach(user => {
        let tableData = `<tr>
                            <td>${user.id}</td>
                            <td>${user.first_name}</td>
                            <td>${user.last_name}</td>
                            <td>${user.email}</td>
                            <td>${user.mobile}</td>
                            <td>${user.created_at}</td>
                            <td>${user.user_type.name}</td>
                            <td>
                                <button type="button" class="status-badge ${user.status.name === "Active" ? `status-active` : `status-inactive`}" onclick="changeUserStatus(${user.id});" title="Change Status">
                                    ${user.status.name}
                                </button>
                            </td>
                        </tr>`;

        userContainer.innerHTML += tableData;
    });

    //Pagination
    userPaginationContainer.innerHTML = "";

    let userPerPage = 5;
    let userPages = Math.ceil(userCount / userPerPage);

    //Previous Button
    if (userCurrentPage !== 0) {
        let paginationPrevBtnClone = userPaginationBtn.cloneNode(true);

        paginationPrevBtnClone.innerHTML = '<i class="fas fa-chevron-left"></i>';
        paginationPrevBtnClone.addEventListener(
                "click", (e) => {
            userCurrentPage--;
            loadAdminUserTableData(userCurrentPage * userPerPage);
            e.preventDefault();
        });
        userPaginationContainer.appendChild(paginationPrevBtnClone);
    }

    //Middle Buttons
    for (let i = 0; i < userPages; i++) {
        let paginationMiddleBtnClone = userPaginationBtn.cloneNode(true);

        paginationMiddleBtnClone.innerHTML = i + 1;
        paginationMiddleBtnClone.addEventListener(
                "click", (e) => {
            userCurrentPage = i;
            loadAdminUserTableData(i * userPerPage);
            e.preventDefault();
        });

        if (i === Number(userCurrentPage)) {
            paginationMiddleBtnClone.className = "active";
        } else {
            paginationMiddleBtnClone.className = "";
        }
        userPaginationContainer.appendChild(paginationMiddleBtnClone);
    }

    //Next Button
    if (userCurrentPage !== (userPages - 1)) {
        let paginationNextBtnClone = userPaginationBtn.cloneNode(true);

        paginationNextBtnClone.innerHTML = '<i class="fas fa-chevron-right"></i>';
        paginationNextBtnClone.addEventListener(
                "click", (e) => {
            userCurrentPage++;
            loadAdminUserTableData(userCurrentPage * userPerPage);
            e.preventDefault();
        });
        userPaginationContainer.appendChild(paginationNextBtnClone);
    }

}

async function changeUserStatus(userId) {

    const data = {
        userId: userId
    };

    const dataJSON = JSON.stringify(data);

    const response = await fetch("LoadAdminUserTableData",
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: dataJSON
            });

    if (response.ok) {
        const json = await response.json();

        if (json.status) {
            notifySuccess(json.message);
            loadAdminUserTableData(0);
        } else {
            notifyError(json.message);
        }
    } else {
        notifyError("Something went wrong with user status changing!");
    }

}