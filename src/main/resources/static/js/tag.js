/**
 * @author @esevel18
 */

initSearchBar();
initModal();
initCreateListener();
initUpdateDeleteListener();
initFilters();

/**
 * Append listener into search bar
 */
function initSearchBar(){
    const searchBar = document.getElementById("search-bar");
    if(searchBar){
        searchBar.focus();
        let timeoutId;
        searchBar.addEventListener("input", () => {
            clearTimeout(timeoutId); 
            
            timeoutId = setTimeout(() => {
                submitFilter();
            }, 1000);
        });
    
        searchBar.setSelectionRange(searchBar.value.length, searchBar.value.length);
    }
}

// Modal, Note: Lihat tag-modal.html
const modal = document.querySelector(".modal");
/**
 * Append listener into modal btns (open and close)
 */
function initModal(){
    // open modal listener
    const openModalBtns = document.querySelectorAll(".open-modal");
    for(const openModal of openModalBtns){
        openModal.addEventListener("click", () => {
            modal.classList.remove("hidden");
        });
    }
    
    // close modal listener
    const closeModal = document.getElementById("modal-close");
    closeModal.addEventListener("click", () => {
        modal.classList.add("hidden");
    });
}

/**
 * Append listener submit into creational form
 */
function initCreateListener(){
    const createBtn = document.querySelector(".create-button");
    createBtn.addEventListener("click", setupModal("Create Tag", "Create", "/admin/tag/save", "", ""));
}

/**
 * Listener Update dan Delete button, dilakukan secara delegatoin
 */
function initUpdateDeleteListener(){
    const tableBody = document.querySelector("body tbody");
    tableBody.addEventListener("click", (e) => {
        const target = e.target;
    
        const button = target.closest("button");
    
        if(!button) return;
    
        const row = button.closest("tr");
        const id = row.dataset.tagId;
    
        if(button.matches(".update-button")){
            // assign the name first
            const name = row.children[0].textContent;
            
            setupModal("Edit Tag", "Edit", "/admin/tag/edit", id, name);
                
            modal.classList.remove("hidden");
        } else if(button.matches(".delete-button")){
            remove(id);
        }
    });
}

/**
 * Setup modal
 * @param {String} title
 * @param {String} buttonText
 * @param {String} action
 * @param {String} id
 * @param {String} name
 */
function setupModal(title, buttonText, action, id, name){
    // Note: Lihat tag-modal.html, method ini untuk itu
    // Modal attribute 
    const modalForm = document.getElementById("tag-form");
    const modalTitle = document.getElementById("modal-title");

    // Input name in modal
    const modalIdTag = document.getElementById("modal-id-tag");
    const modalNameTagInput = document.getElementById("modal-name-tag-input");

    const modalButton = document.getElementById("modal-button");

    modalTitle.textContent = title;
    modalButton.value = buttonText;

    modalIdTag.value = id;
    modalNameTagInput.value = name;

    modalForm.action = action;
}

/**
 * 
 * Method for creating delete form and submit it as Request Parameter in the URL
 * @param {String} id
 */
function remove(id){
    const form = document.createElement("form");
    form.action = "/admin/tag/delete";
    form.method = "post";

    const hiddenInput = document.createElement("input");
    hiddenInput.type = "hidden";
    hiddenInput.name = "id";
    hiddenInput.value = id;

    form.appendChild(hiddenInput);
    document.body.appendChild(form);
    form.submit();
}

// Note: variable filters asalnya dari thymeleaf inline javascript
function initFilters(){
    // Filter feature 
    const filterBtns = document.querySelectorAll(".asc-desc-filter button");
    // Filter listener
    filterBtns.forEach(button => {
        button.addEventListener("click", () => {
            const category = button.dataset.category;
            const direction = button.dataset.direction;
            
            const isActive = filters[category] === direction;
    
            // Reset semua kategori
            for(const key of Object.keys(filters)){
                filters[key] = null;
            }
    
            if(!isActive){
                filters[category] = direction;
            }
    
            submitFilter();
        });
    });
}

/**
 * Create a filter form and submit id (this is including, keyword, and sorting category name, total likes, total used)
 */
function submitFilter() {
    const form = document.createElement("form");
    form.method = "get";
    form.action = "/admin/tag";

    // Search keyword, kalo kita filter masih di mode search
    const keyword = document.getElementById("search-bar");

    if(keyword && keyword.value){
        addHiddenInput(form, "keyword", keyword.value);
    }

    // Untuk sorting
    for(const [category, direction] of Object.entries(filters)){
        if(direction !== null){
            addHiddenInput(form, category, direction);
        }
    }

    // connect form ke body agar tidak jadi homeless form
    document.body.appendChild(form);
    form.submit();
}

/**
 * 
 * Helper method for adding hidden input into form
 * @param {FormData} form
 * @param {String} name
 * @param {String} value
 */
function addHiddenInput(form, name, value){
    const input = document.createElement("input");
    input.type = "hidden";

    input.name = name;
    input.value = value;

    form.appendChild(input);
}