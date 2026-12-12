/**
 * @author @esevel18
 */

initSearchBar();
initModal();
initSubmitModalListener();
initCreateListener();
initUpdateDeleteListener();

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
                submitKeyword();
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
        const form = document.querySelector("#tag-form");
        form.reset();
        const errorMsg = document.querySelector(".error-msg");
        errorMsg.textContent = "";
    });
}

/**
 * Append listener submit into creational form
 */
function initCreateListener(){
    const createBtn = document.querySelector(".create-button");
    createBtn.addEventListener("click", () => setupModal("Create Tag", "Create", "/admin/tag/save", "", ""));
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

        } else if(button.matches(".delete-button")){
            if(confirm("Are you sure ?")) remove(id);
        }
    });
}

/**
 * Init listener submit to form
 */
function initSubmitModalListener(){
    const modal = document.querySelector("#tag-form");
    modal.addEventListener("submit", (e) => {
        e.preventDefault();
        const input = document.getElementById("modal-name-tag-input");

        const row = document.querySelector("#tag-form .row");

        if(!isEmptyFiled(input, "Name cant be empty", row)){
            modal.submit();
        }
    });
}

/**
 * Check if input field empty ?
 * @param {HTMLInputElement} input 
 * @param {String} msg 
 * @param {HTMLElement} parent 
 * @returns Boolean
 */
function isEmptyFiled(input, msg, parent){
    if(!input.value.trim()) {
        const span = document.createElement("span");
        span.textContent = msg;
        span.style.color = "#8B1A10";
        span.classList.add("error-msg");

        parent.after(span);
        return true;
    }

    return false;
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

    addHiddenInput(form, "id", id);

    document.body.appendChild(form);
    form.submit();
}

/**
 * Create a keyword form and submit id
 */
function submitKeyword() {
    const form = document.createElement("form");
    form.method = "get";
    form.action = "/admin/tag";

    // Search keyword, kalo kita filter masih di mode search
    const keyword = document.getElementById("search-bar");

    if(keyword && keyword.value){
        addHiddenInput(form, "keyword", keyword.value);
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