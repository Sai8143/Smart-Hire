/* ============================================================================
 * Smart Recruitment Platform - Shared Motion Effects & Micro-Interactions JS
 * ============================================================================ */
document.addEventListener("DOMContentLoaded", function () {
    const prefersReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    // 1. IntersectionObserver for Staggered Card Entrances
    const revealCards = document.querySelectorAll(".reveal-card");
    if (revealCards.length > 0) {
        if (prefersReducedMotion || !("IntersectionObserver" in window)) {
            revealCards.forEach(card => card.classList.add("is-visible"));
        } else {
            const cardObserver = new IntersectionObserver((entries, observer) => {
                entries.forEach((entry, idx) => {
                    if (entry.isIntersecting) {
                        const delay = (idx % 6) * 70;
                        setTimeout(() => entry.target.classList.add("is-visible"), delay);
                        observer.unobserve(entry.target);
                    }
                });
            }, { threshold: 0.1 });

            revealCards.forEach(card => cardObserver.observe(card));
        }
    }

    // 2. Animated Match Score Progress Bars + Count-Up Number Animation
    const matchBars = document.querySelectorAll(".match-progress-bar[data-target-score]");
    const animateMatchBar = (bar) => {
        const target = parseInt(bar.getAttribute("data-target-score"), 10) || 0;
        const counterId = bar.getAttribute("data-counter-target");
        const counterEl = counterId ? document.getElementById(counterId) : null;

        bar.style.width = target + "%";

        if (counterEl) {
            if (prefersReducedMotion) {
                counterEl.textContent = target + "%";
                return;
            }
            const duration = 850;
            const startTime = performance.now();
            const step = (now) => {
                const progress = Math.min((now - startTime) / duration, 1);
                const current = Math.round(progress * target);
                counterEl.textContent = current + "%";
                if (progress < 1) {
                    requestAnimationFrame(step);
                }
            };
            requestAnimationFrame(step);
        }
    };

    if (matchBars.length > 0) {
        if (prefersReducedMotion || !("IntersectionObserver" in window)) {
            matchBars.forEach(animateMatchBar);
        } else {
            const barObserver = new IntersectionObserver((entries, observer) => {
                entries.forEach(entry => {
                    if (entry.isIntersecting) {
                        animateMatchBar(entry.target);
                        observer.unobserve(entry.target);
                    }
                });
            }, { threshold: 0.2 });

            matchBars.forEach(bar => barObserver.observe(bar));
        }
    }

    // 3. Application Pipeline Tracker Fill Animation
    document.querySelectorAll(".pipeline-track-fill[data-progress]").forEach(track => {
        const pct = track.getAttribute("data-progress") || "0";
        requestAnimationFrame(() => {
            track.style.width = pct + "%";
        });
    });

    // 4. Staggered Skill Badge Pop-in Delays
    document.querySelectorAll(".skill-badge-list").forEach(list => {
        list.querySelectorAll(".skill-badge-pop").forEach((badge, idx) => {
            badge.style.animationDelay = (idx * 55) + "ms";
        });
    });
});

// Helper: Trigger horizontal shake on invalid form inputs
function triggerInputShake(inputEl) {
    if (!inputEl) return;
    inputEl.classList.remove("input-shake");
    void inputEl.offsetWidth; // Force reflow
    inputEl.classList.add("input-shake");
}
