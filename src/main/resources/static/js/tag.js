// ==================== SEARCH TAG =====================
const searchForm = document.getElementById("search-form");
const searchBar = document.getElementById("search-bar");

if(searchBar){
    searchBar.focus();
    let timeoutId;
    searchBar.addEventListener("input", () => {
        clearTimeout(timeoutId); 
        
        timeoutId = setTimeout(() => {
            searchForm.submit();
        }, 1000);
    });

    searchBar.setSelectionRange(searchBar.value.length, searchBar.value.length);
}
// ================ MODAL TAG =================
const modal = document.querySelector(".modal");
const closeModal = document.getElementById("modal-close");
const modalTitle = document.getElementById("modal-title");
const modalButton = document.getElementById("modal-button");

// ================ FORM ATT =================
const form = document.getElementById("tag-form");
const idTag = document.getElementById("id-tag");
const nameTag = document.getElementById("name-tag");

// =============== OPEN MODAL =================
const openModalBtns = document.querySelectorAll(".open-modal");
for(const openModal of openModalBtns){
    openModal.addEventListener("click", () => {
        modal.classList.remove("hidden");
    });
}

// =============== CLOSE MODAL ================
closeModal.addEventListener("click", () => {
    modal.classList.add("hidden");
});

// =============== CREATE METHOD =============
const createBtn = document.querySelector(".create-button");
createBtn.addEventListener("click", create);
function create(){
    modalTitle.textContent = "Create Tag";
    modalButton.value = "Create";

    form.action = "/admin/tag/save";
    form.reset();
}

// ============= UPDATE METHOD ===============
function update(id, name){
    modalTitle.textContent = "Edit Tag";
    modalButton.value = "Edit";

    idTag.value = id;
    nameTag.value = name;

    form.action = "/admin/tag/edit";
}

// ============ DELETE METHOD ================
function remove(e, id){
    e.preventDefault();

    const deleteForm = document.createElement("form");
    deleteForm.action = "/admin/tag/delete";
    deleteForm.method = "post";

    const hiddenInput = document.createElement("input");
    hiddenInput.type = "hidden";
    hiddenInput.name = "id";
    hiddenInput.value = id;

    deleteForm.appendChild(hiddenInput);
    document.body.appendChild(deleteForm);
    deleteForm.submit();
}

// =============== UPDATE dan DELETE ==========
const tableBody = document.querySelector("body tbody");
tableBody.addEventListener("click", (e) => {
    const target = e.target;
    if(target.tagName === "BUTTON"){
        const form = document.querySelector("#tag-form");

        const row = target.closest("tr");
        const id = row.dataset.tagId;

        if(target.matches(".update-button")){
            // assign the name first
            const name = row.children[1].textContent;
            
            update(id, name);
            
            modal.classList.remove("hidden");
        } else if(target.matches(".delete-button")){
            remove(e, id);
        }
    }
});

// =============== FILTER =================
