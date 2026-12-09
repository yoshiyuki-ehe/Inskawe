document.addEventListener("DOMContentLoaded", () => {
  const commentForms = document.querySelectorAll(".formulir-komentar");

  commentForms.forEach((form) => {
    form.addEventListener("submit", async (event) => {
      event.preventDefault();

      const input = form.querySelector(".input-komentar");
      const submitBtn = form.querySelector(".tombol-kirim-komentar");
      const apiUrl = form.dataset.apiUrl;
      if (!input || !apiUrl) {
        return;
      }

      const isiComment = input.value.trim();
      if (isiComment.length === 0) {
        input.focus();
        return;
      }

      if (submitBtn) {
        submitBtn.disabled = true;
      }

      try {
        const body = new URLSearchParams();
        body.append("isiComment", isiComment);

        const response = await fetch(apiUrl, {
          method: "POST",
          headers: {
            "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
          },
          body: body.toString(),
        });

        if (response.status === 401) {
          window.location.href = "/login?needLogin=true";
          return;
        }

        if (!response.ok) {
          return;
        }

        const data = await response.json();

        const card = form.closest(".kartu-galeri");
        const commentSection = form.closest(".bagian-komentar");
        if (commentSection) {
          let commentList = commentSection.querySelector(".daftar-komentar");
          if (!commentList) {
            commentList = document.createElement("div");
            commentList.className = "daftar-komentar";
            commentSection.insertBefore(commentList, form);
          }

          const item = document.createElement("div");
          item.className = "item-komentar";

          const author = document.createElement("strong");
          author.className = "penulis-komentar";
          author.textContent = "@" + data.username;

          const space = document.createTextNode(" ");

          const text = document.createElement("span");
          text.className = "teks-komentar";
          text.textContent = data.isiComment;

          item.appendChild(author);
          item.appendChild(space);
          item.appendChild(text);
          commentList.appendChild(item);
          commentList.scrollTop = commentList.scrollHeight;
        }

        if (card) {
          const counter = card.querySelector(".penghitung-komentar");
          if (counter) {
            const currentCount = parseInt(counter.textContent, 10) || 0;
            counter.textContent = (currentCount + 1) + " Komentar";
          }
        }

        input.value = "";
      } catch (err) {
        console.error("Gagal mengirim komentar:", err);
      } finally {
        if (submitBtn) {
          submitBtn.disabled = false;
        }
      }
    });
  });
});
