/* ==========================================================================
   INSKAWE - Vanilla JavaScript (Tanpa jQuery / Library Eksternal)
   Menggunakan let/const, ===, querySelector, addEventListener, classList, dataset
   sesuai dengan materi PPT JavaScript 1, 2, dan 3.
   ========================================================================== */

// ==========================================================================
// 1. SLIDESHOW HOMEPAGE GUEST
// ==========================================================================
const slides = document.querySelectorAll('.slide-item');
const dots = document.querySelectorAll('.dot-btn');
const prevSlideBtn = document.getElementById('prevSlideBtn');
const nextSlideBtn = document.getElementById('nextSlideBtn');
let currentSlideIndex = 0;

function showSlide(index) {
    if (slides.length === 0) {
        return;
    }

    // Pastikan index berputar dari awal atau akhir
    if (index >= slides.length) {
        currentSlideIndex = 0;
    } else if (index < 0) {
        currentSlideIndex = slides.length - 1;
    } else {
        currentSlideIndex = index;
    }

    // Sembunyikan semua slide terlebih dahulu, lalu tampilkan yang aktif
    slides.forEach((slide, idx) => {
        if (idx === currentSlideIndex) {
            slide.classList.remove('hidden');
        } else {
            slide.classList.add('hidden');
        }
    });

    // Perbarui indikator titik di bawah slideshow
    dots.forEach((dot, idx) => {
        if (idx === currentSlideIndex) {
            dot.classList.add('active-dot');
        } else {
            dot.classList.remove('active-dot');
        }
    });
}

if (prevSlideBtn !== null && nextSlideBtn !== null) {
    prevSlideBtn.addEventListener('click', () => {
        showSlide(currentSlideIndex - 1);
    });

    nextSlideBtn.addEventListener('click', () => {
        showSlide(currentSlideIndex + 1);
    });

    dots.forEach((dot) => {
        dot.addEventListener('click', (event) => {
            const targetIndex = Number(event.currentTarget.dataset.index);
            showSlide(targetIndex);
        });
    });
}

// ==========================================================================
// 2. HITUNG KARAKTER DESKRIPSI GAMBAR (Maksimal 120 Karakter)
// ==========================================================================
const descriptionInput = document.getElementById('descriptionInput');
const charCountLabel = document.getElementById('charCountLabel');

function updateCharacterCount() {
    if (descriptionInput === null || charCountLabel === null) {
        return;
    }
    const currentLength = descriptionInput.value.length;
    charCountLabel.textContent = `${currentLength} / 120 karakter`;
}

if (descriptionInput !== null) {
    updateCharacterCount();
    descriptionInput.addEventListener('input', updateCharacterCount);
}

// ==========================================================================
// 3. PREVIEW FILE GAMBAR SEBELUM UNGGAH
// ==========================================================================
const imageFileInput = document.getElementById('imageFileInput');
const previewContainer = document.getElementById('previewContainer');
const previewImage = document.getElementById('previewImage');

if (imageFileInput !== null && previewImage !== null) {
    imageFileInput.addEventListener('change', (event) => {
        const files = event.currentTarget.files;
        if (files.length > 0) {
            const localImageUrl = URL.createObjectURL(files[0]);
            previewImage.src = localImageUrl;
            previewContainer.classList.remove('hidden');
        }
    });
}

// ==========================================================================
// 4. MODAL DETAIL GAMBAR PADA HALAMAN GALLERY
// ==========================================================================
const detailModal = document.getElementById('pictureDetailModal');
const closeModalBtn = document.getElementById('closeModalBtn');
const detailButtons = document.querySelectorAll('.open-detail-btn');

detailButtons.forEach((button) => {
    button.addEventListener('click', (event) => {
        const btn = event.currentTarget;
        document.getElementById('modalImg').src = btn.dataset.img;
        document.getElementById('modalUser').textContent = '@' + btn.dataset.user;
        document.getElementById('modalDate').textContent = btn.dataset.date;
        document.getElementById('modalDesc').textContent = btn.dataset.desc;
        document.getElementById('modalTags').textContent = btn.dataset.tags;

        detailModal.classList.remove('hidden');
    });
});

if (closeModalBtn !== null && detailModal !== null) {
    closeModalBtn.addEventListener('click', () => {
        detailModal.classList.add('hidden');
    });
}

// ==========================================================================
// 5. VALIDASI CLIENT-SIDE SEDERHANA & SIMULASI TOMBOL BELUM AKTIF
// ==========================================================================
function showFormError(boxId, message) {
    const errorBox = document.getElementById(boxId);
    if (errorBox !== null) {
        errorBox.textContent = message;
        errorBox.classList.remove('hidden');
    }
}

// Validasi Form Login
const loginForm = document.getElementById('loginForm');
if (loginForm !== null) {
    loginForm.addEventListener('submit', (event) => {
        const username = document.getElementById('loginUsername').value.trim();
        const password = document.getElementById('loginPassword').value.trim();

        if (username === '' || password === '') {
            event.preventDefault();
            showFormError('loginErrorBox', 'Username dan password wajib diisi!');
        }
    });
}

// Validasi Form Register
const registerForm = document.getElementById('registerForm');
if (registerForm !== null) {
    registerForm.addEventListener('submit', (event) => {
        event.preventDefault();
        const fullName = document.getElementById('regFullName').value.trim();
        const username = document.getElementById('regUsername').value.trim();
        const password = document.getElementById('regPassword').value;
        const confirmPassword = document.getElementById('regConfirmPassword').value;

        if (fullName === '' || username === '' || password === '') {
            showFormError('registerErrorBox', 'Semua kolom pendaftaran wajib diisi!');
            return;
        }
        if (password.length < 6) {
            showFormError('registerErrorBox', 'Password minimal harus terdiri dari 6 karakter.');
            return;
        }
        if (password !== confirmPassword) {
            showFormError('registerErrorBox', 'Konfirmasi password tidak sama dengan password.');
            return;
        }

        alert('Validasi berhasil! Pendaftaran akun akan tersimpan setelah database dihubungkan. Mengarahkan ke halaman Login...');
        window.location.href = '/login';
    });
}

// Validasi Form Upload / Edit Gambar
const pictureForm = document.getElementById('pictureForm');
if (pictureForm !== null) {
    pictureForm.addEventListener('submit', (event) => {
        event.preventDefault();
        const desc = descriptionInput.value.trim();
        const checkedTags = document.querySelectorAll('input[name="tags"]:checked');

        if (desc === '') {
            showFormError('pictureErrorBox', 'Deskripsi gambar wajib diisi!');
            return;
        }
        if (desc.length > 120) {
            showFormError('pictureErrorBox', 'Deskripsi gambar maksimal 120 karakter!');
            return;
        }
        if (checkedTags.length === 0) {
            showFormError('pictureErrorBox', 'Pilih minimal satu tag untuk gambar ini!');
            return;
        }

        alert('Validasi input berhasil! Fungsi simpan gambar ke server akan diaktifkan saat tahap backend.');
        window.location.href = '/gallery';
    });
}

// Validasi Tambah Tag Unik (Admin)
const addTagForm = document.getElementById('addTagForm');
if (addTagForm !== null) {
    addTagForm.addEventListener('submit', (event) => {
        event.preventDefault();
        const newTagInput = document.getElementById('newTagName');
        const newTagValue = newTagInput.value.trim().toLowerCase();
        const existingTagElements = document.querySelectorAll('.existing-tag-item');

        if (newTagValue === '') {
            showFormError('tagErrorBox', 'Nama tag tidak boleh kosong!');
            return;
        }

        let isDuplicate = false;
        existingTagElements.forEach((item) => {
            if (item.dataset.tagName.toLowerCase() === newTagValue) {
                isDuplicate = true;
            }
        });

        if (isDuplicate === true) {
            showFormError('tagErrorBox', `Tag "#${newTagValue}" sudah terdaftar! Tag harus unik.`);
            return;
        }

        alert(`Tag "#${newTagValue}" valid dan unik! Penyimpanan ke database akan aktif pada tahap backend.`);
        newTagInput.value = '';
    });
}

// Tombol-tombol aksi dummy (Filter, Sort, Hapus, Like, Paginasi)
const dummyActionButtons = document.querySelectorAll('.dummy-action-btn');
dummyActionButtons.forEach((btn) => {
    btn.addEventListener('click', (event) => {
        const actionInfo = event.currentTarget.dataset.info;
        alert(actionInfo);
    });
});

// ==========================================================================
// 6. RENDER LEBAR GRAFIK STATISTIK TAG (Admin Stats)
// ==========================================================================
const chartBars = document.querySelectorAll('.chart-bar-fill');
chartBars.forEach((bar) => {
    const percentage = bar.dataset.percent;
    bar.style.width = `${percentage}%`;
});
