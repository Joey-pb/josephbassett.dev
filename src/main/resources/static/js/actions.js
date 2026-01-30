
// Fade Sections
document.addEventListener("DOMContentLoaded", () => {
    const fadeSections = document.querySelectorAll(".fade-section");

    const observerOptions = {
        root: null,
        rootMargin: "0px",
        threshold: 0.5
    };

    function observerCallback(entries, observer) {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add("is-visible");
                observer.unobserve(entry.target);
            }
        })
    }

    const observer = new IntersectionObserver(observerCallback, observerOptions);

    fadeSections.forEach(section => observer.observe(section));
})

//  Form Status Message
document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector('form[action$="/sendMail"]');
    const overlay = document.getElementById("sendMailOverlay");
    const messageEl = document.getElementById("sendMailOverlayMessage");
    const closeBtn = document.getElementById("sendMailOverlayClose");

    if (!form || !overlay || !messageEl || !closeBtn) return;

    closeBtn.addEventListener("click", () => {
        overlay.hidden = true;
    });

    form.addEventListener("submit", async (e) => {
        e.preventDefault();

        const res = await fetch(form.action, {
            method: "POST",
            body: new FormData(form),
            headers: { Accept: "application/json" },
        });

        const data = await res.json(); // expects { statusMessage: "..." }

        messageEl.textContent = data.statusMessage;
        overlay.hidden = false;
    });
});