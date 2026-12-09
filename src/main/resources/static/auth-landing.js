/* ==========================================================================
   Vanilla JavaScript untuk Slideshow Landing Page & Validasi Login/Register
   Sesuai materi PPT: const/let, ===, querySelector, addEventListener, classList
   ========================================================================== */

// 1. SLIDESHOW LANDING PAGE GUEST
const slides = document.querySelectorAll('.slide-item');
const dots = document.querySelectorAll('.dot-btn');
const prevSlideBtn = document.getElementById('prevSlideBtn');
const nextSlideBtn = document.getElementById('nextSlideBtn');
let currentSlideIndex = 0;

function showSlide(index) {
    if (slides.length === 0) {
        return;
    }

    if (index >= slides.length) {
        currentSlideIndex = 0;
    } else if (index < 0) {
        currentSlideIndex = slides.length - 1;
    } else {
        currentSlideIndex = index;
    }

    slides.forEach((slide, idx) => {
        if (idx === currentSlideIndex) {
            slide.classList.remove('hidden');
        } else {
            slide.classList.add('hidden');
        }
    });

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

// 2. VALIDASI CLIENT-SIDE LOGIN & REGISTER
function showError(boxId, message) {
    const box = document.getElementById(boxId);
    if (box !== null) {
        box.textContent = message;
        box.classList.remove('hidden');
    }
}

const loginForm = document.getElementById('loginForm');
if (loginForm !== null) {
    loginForm.addEventListener('submit', (event) => {
        const username = document.getElementById('loginUsername').value.trim();
        const password = document.getElementById('loginPassword').value;

        if (username === '' || password === '') {
            event.preventDefault();
            showError('loginClientError', 'Username dan password wajib diisi!');
        }
    });
}

const registerForm = document.getElementById('registerForm');
if (registerForm !== null) {
    registerForm.addEventListener('submit', (event) => {
        const fullName = document.getElementById('regFullName').value.trim();
        const username = document.getElementById('regUsername').value.trim();
        const email = document.getElementById('regEmail').value.trim();
        const password = document.getElementById('regPassword').value;
        const confirmPassword = document.getElementById('regConfirmPassword').value;

        if (fullName === '' || username === '' || email === '' || password === '') {
            event.preventDefault();
            showError('registerClientError', 'Semua kolom pendaftaran wajib diisi!');
            return;
        }

        if (username.includes(' ') || username.length < 3) {
            event.preventDefault();
            showError('registerClientError', 'Username minimal 3 karakter dan tidak boleh memakai spasi!');
            return;
        }

        if (!email.includes('@') || !email.includes('.')) {
            event.preventDefault();
            showError('registerClientError', 'Masukkan alamat email yang valid!');
            return;
        }

        if (password.length < 6) {
            event.preventDefault();
            showError('registerClientError', 'Password minimal harus terdiri dari 6 karakter!');
            return;
        }

        if (password !== confirmPassword) {
            event.preventDefault();
            showError('registerClientError', 'Konfirmasi password tidak cocok dengan password!');
        }
    });
}
