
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
    const formBtn = document.getElementById("sendMailBtn");
    const overlay = document.getElementById("sendMailOverlay");
    const messageEl = document.getElementById("sendMailOverlayMessage");
    const closeBtn = document.getElementById("sendMailOverlayClose");

    if (!form || !overlay || !messageEl || !closeBtn) return;

    closeBtn.addEventListener("click", () => {
        overlay.hidden = true;
        formBtn.disabled = false;
        if (window.grecaptcha) {
            grecaptcha.reset();
        }
    });

    form.addEventListener("submit", async (e) => {
        e.preventDefault();

        overlay.hidden = false;
        formBtn.disabled = true;

        const recaptchaToken = grecaptcha?.getResponse();

        if (!recaptchaToken) {
            messageEl.textContent = "Please complete the reCAPTCHA.";
            overlay.hidden = true;
            formBtn.disabled = false;
            return;
        }

        const formData = new FormData(form);

        const csrfToken = document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1];

        const res = await fetch(form.action, {
            method: "POST",
            body: formData,
            headers: {
                Accept: "application/json",
                ...(csrfToken && { "X-XSRF-TOKEN": decodeURIComponent(csrfToken) }),
            },
        });

        const data = await res.json();

        if (data.ok === true) {
            messageEl.textContent = "Your bits have been sent!";
            form.reset();
            grecaptcha.reset();
        } else {
            messageEl.textContent = "There was a problem sending your bits.";
            grecaptcha.reset();
            formBtn.disabled = false;
        }
    });
});