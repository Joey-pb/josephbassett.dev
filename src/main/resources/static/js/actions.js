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