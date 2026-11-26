/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


async function loadData(){
    
    const response = await fetch("LoadData");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            loadOptions("brand", json.brandList, "name");
            loadOptions("category", json.categoryList, "name");
            loadOptions("material", json.materialList, "name");
            loadOptions("size", json.sizeList, "value");

            updateProductView(json);
        } else {
            document.getElementById("msgbox").classList.remove("visually-hidden");
            document.getElementById("message").innerHTML = "Something went wrong!";
//            console.log("Something went wrong!");
        }
    } else {
        document.getElementById("msgbox").classList.remove("visually-hidden");
        document.getElementById("message").innerHTML = "Something went wrong!!";
//        console.log("Something went wrong 1!");
    }
    
}

function loadOptions(prefix, dataList, property){
    
    let options = document.getElementById("#" +prefix + "-options");
    let li = document.getElementById("#" +prefix + "-li");
    options.innerHTML = "";

    dataList.forEach(item => {
        let li_clone = li.cloneNode(true);
        if (prefix == "color") {
            li_clone.style.borderColor = "black";
            li_clone.querySelector("#" +prefix + "-a").style.backgroundColor = item[property];
        } else {
            li_clone.querySelector("#" +prefix + "-a").innerHTML = item[property];
        }
//        li_clone.querySelector("#" +prefix + "-a").innerHTML = item[property];
        options.appendChild(li_clone);
    });

    const all_li = document.querySelectorAll("#" +prefix + "-options li");
    all_li.forEach(list => {
        list.addEventListener("click", function () {
            all_li.forEach(y => {
                y.classList.remove("chosen"); 
            });
            this.classList.add("chosen");
        });
    });
    
}

async function searchProduct(firstResult){
    
    const brand_name = document.getElementById("brand-options")
            .querySelector(".chosen")?.querySelector("a").innerHTML;

    const category_name = document.getElementById("category-options")
            .querySelector(".chosen")?.querySelector("a").innerHTML;

    const material_name = document.getElementById("material-options")
            .querySelector(".chosen")?.querySelector("a").innerHTML;

    const size_value = document.getElementById("size-options")
            .querySelector(".chosen")?.querySelector("a").innerHTML;

    const price_range_start = $("minPrice").slider("values", 0); 
    const price_range_end = $("maxPrice").slider("values", 0);

    const sort_value = document.getElementById("st-sort").value;

    const data = {
        firstResult: firstResult,
        brandName: brand_name,
        categoryName: category_name,
        materialName: material_name,
        sizeValue: size_value,
        priceStart: price_range_start,
        priceEnd: price_range_end,
        sortValue: sort_value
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
            
            document.getElementById("msgbox").classList.remove("visually-hidden");
            document.getElementById("message").innerHTML = "Product Loading Completed Successfully...";
        } else {
            document.getElementById("msgbox").classList.remove("visually-hidden");
            document.getElementById("message").innerHTML = "Somthing went wrong, Please try again later!";
        }
    } else {
        document.getElementById("msgbox").classList.remove("visually-hidden");
        document.getElementById("message").innerHTML = "Somthing went wrong, Please try again later!";
    }
    
}

const st_product = document.getElementById("st-product"); 
let st_pagination_button = document.getElementById("st-pagination-button");
let current_page = 0;

function updateProductView(json){
    
    const product_container = document.getElementById("productGrid");
    product_container.innerHTML = "";
    json.productList.forEach(product => {
        let st_product_clone = st_product.cloneNode(true);
        st_product_clone.querySelector("#st-product-a-1").href = "single-product.html?id=" + product.id;
        st_product_clone.querySelector("#st-product-img-1").src = "product-images//" + product.id + "//image1.png";
        st_product_clone.querySelector("#st-product-add-to-cart").addEventListener(
                "click", (e) => {
            addToCart(product.id, 1);
            e.preventDefault();
        });
        st_product_clone.querySelector("#st-product-a-2").href = "single-product.html?id=" + product.id;
        st_product_clone.querySelector("#st-product-title-1").innerHTML = product.title;
        st_product_clone.querySelector("#st-product-price-1").innerHTML = new Intl.NumberFormat(
                "en-US",
                {minimumFractionDigits: 2})
                .format(product.price);
        ;
        
        product_container.appendChild(st_product_clone);
    });

    let st_pagination_container = document.getElementById("st-pagination-container");
    st_pagination_container.innerHTML = "";
    let all_product_count = json.allProductCount;
    document.getElementById("all-item-count").innerHTML = all_product_count;
    let product_per_page = 6;
    let pages = Math.ceil(all_product_count / product_per_page); 

    
    if (current_page !== 0) {
        let st_pagination_button_prev_clone = st_pagination_button.cloneNode(true);
        st_pagination_button_prev_clone.innerHTML = "Prev";
        st_pagination_button_prev_clone.addEventListener(
                "click", (e) => {
            current_page--;
            searchProduct(current_page * product_per_page);
            e.preventDefault();
        });
        st_pagination_container.appendChild(st_pagination_button_prev_clone);
    }


    for (let i = 0; i < pages; i++) {
        let st_pagination_button_clone = st_pagination_button.cloneNode(true);
        st_pagination_button_clone.innerHTML = i + 1;
        st_pagination_button_clone.addEventListener(
                "click", (e) => {
            current_page = i;
            searchProduct(i * product_per_page);
            e.preventDefault();
        });

        if (i === Number(current_page)) {
            st_pagination_button_clone.className = "pagination-btn";
        } else {
            st_pagination_button_clone.className = "pagination-btn";
        }
        st_pagination_container.appendChild(st_pagination_button_clone);
    }

    if (current_page !== (pages - 1)) {
        let st_pagination_button_next_clone = st_pagination_button.cloneNode(true);
        st_pagination_button_next_clone.innerHTML = "Next";
        st_pagination_button_next_clone.addEventListener(
                "click", (e) => {
            current_page++;
            searchProduct(current_page * product_per_page);
            e.preventDefault();
        });
        st_pagination_container.appendChild(st_pagination_button_next_clone);
    }
    
}

async function addToCart(productId, qty){
    
    const response = await fetch("AddToCart?prId=" + productId + "&qty=" + qty);
    if (response.ok) {
        const json = await response.json(); 
        if (json.status) {
            document.getElementById("msgbox").classList.remove("visually-hidden");
            document.getElementById("message").innerHTML = json.message;
        } else {
            document.getElementById("msgbox").classList.remove("visually-hidden");
            document.getElementById("message").innerHTML = "Something went wrong, Please try again!";
        }
    } else {
        document.getElementById("msgbox").classList.remove("visually-hidden");
        document.getElementById("message").innerHTML = "Something went wrong, Please try again!!";
    }
    
}