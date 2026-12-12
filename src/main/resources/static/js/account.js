const deleteButton = document.getElementById('delete-btn');
const accountIdInput = document.getElementById('delete-account');
const deleteForm = deleteButton.closest('form');

function updateDeleteButton() {
    deleteButton.disabled = accountIdInput.value.trim() === '';
}

accountIdInput.addEventListener('input', updateDeleteButton);
updateDeleteButton();

deleteForm.addEventListener('submit', (event) => {
    if (!confirm('Are you sure you want to delete this account?')) {
        event.preventDefault();
    }
});