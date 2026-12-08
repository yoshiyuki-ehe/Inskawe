// Search Listener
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
// modal variabel
const modal = document.querySelector(".modal");
const closeModal = document.getElementById("modal-close");
const modalTitle = document.getElementById("modal-title");
const modalButton = document.getElementById("modal-button");

// modal form attribute vairabel
const modalForm = document.getElementById("tag-form");
const idTag = document.getElementById("id-tag");
const nameTag = document.getElementById("name");

// open modal listener
const openModalBtns = document.querySelectorAll(".open-modal");
for(const openModal of openModalBtns){
    openModal.addEventListener("click", () => {
        modal.classList.remove("hidden");
    });
}

// close modal listener
closeModal.addEventListener("click", () => {
    modal.classList.add("hidden");
});

// create tag listener
const createBtn = document.querySelector(".create-button");
createBtn.addEventListener("click", create);

// update dan delete tag listener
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
        
        update(id, name);
            
        modal.classList.remove("hidden");
    } else if(button.matches(".delete-button")){
        remove(id);
    }
});

/**
 * create method
 */
function create(){
    setupModal("Create Tag", "Create", "/admin/tag/save", "", "");
}

/**
 * update method untuk tag 
 */
function update(id, name){
    setupModal("Edit Tag", "Edit", "/admin/tag/edit", id, name);
}

/**
 * Setup modal
 */
function setupModal(title, buttonText, action, id, name){
    modalTitle.textContent = title;
    modalButton.value = buttonText;

    idTag.value = id;
    nameTag.value = name;

    modalForm.action = action;
}

/**
 * 
 * Method for createing delete form and sbumit it as get parameter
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

// Filter feature 
const filterBtns = document.querySelectorAll(".asc-desc-filter button");

// filter listener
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
 */
function addHiddenInput(form, name, value){
    const input = document.createElement("input");
    input.type = "hidden";

    input.name = name;
    input.value = value;

    form.appendChild(input);
}