/**
 * FoodieHub Frontend Interactive Controller
 * Preserves existing Servlet AJAX integrations while enhancing UX feedback:
 *  - Sticky navbar elevation on scroll
 *  - AJAX Add-to-Cart with checkmark feedback & live badge sync
 *  - AJAX Wishlist toggle with heart pop animation
 *  - Password visibility toggle on auth & profile forms
 *  - Coupon quick-fill pills
 */
(function () {
    function showToast(message, type) {
        let container = document.getElementById('fh-toast-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'fh-toast-container';
            document.body.appendChild(container);
        }
        const toast = document.createElement('div');
        const kind = type === 'error' ? 'error' : 'success';
        toast.className = 'fh-toast ' + kind;

        const icon = document.createElement('i');
        icon.className = kind === 'error' ? 'bi bi-exclamation-circle-fill' : 'bi bi-check-circle-fill';
        const text = document.createElement('span');
        text.textContent = message;

        toast.appendChild(icon);
        toast.appendChild(text);
        container.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateY(8px)';
            toast.style.transition = 'opacity 0.25s ease, transform 0.25s ease';
            setTimeout(() => toast.remove(), 260);
        }, 3000);
    }

    window.fhShowToast = showToast;

    // Navbar scroll shadow
    const navbar = document.querySelector('.fh-navbar');
    if (navbar) {
        const onScroll = () => navbar.classList.toggle('scrolled', window.scrollY > 12);
        window.addEventListener('scroll', onScroll, { passive: true });
        onScroll();
    }

    // AJAX Add-to-Cart forms
    document.addEventListener('submit', function (e) {
        const form = e.target;
        if (!form.classList.contains('fh-ajax-cart-form')) return;

        e.preventDefault();
        const submitBtn = form.querySelector('button[type="submit"]');
        const originalHtml = submitBtn ? submitBtn.innerHTML : '';
        if (submitBtn) {
            submitBtn.disabled = true;
            submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Adding...';
        }

        const body = new URLSearchParams(new FormData(form));
        fetch(form.getAttribute('action'), {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
                'X-Requested-With': 'XMLHttpRequest'
            },
            body: body.toString()
        })
            .then(async (res) => {
                const data = await res.json().catch(() => ({}));
                if (res.status === 401 && data.redirect) {
                    window.location.href = data.redirect;
                    return;
                }
                if (!res.ok || !data.success) {
                    throw new Error(data.message || 'Unable to add item');
                }
                const badge = document.getElementById('fh-cart-badge');
                if (badge && typeof data.cartCount !== 'undefined') {
                    badge.textContent = data.cartCount;
                    badge.style.display = data.cartCount > 0 ? 'inline-flex' : 'none';
                }
                if (submitBtn) {
                    submitBtn.innerHTML = '<i class="bi bi-check2"></i> Added';
                }
                showToast('Added to cart!', 'success');
                setTimeout(() => {
                    if (submitBtn) {
                        submitBtn.disabled = false;
                        submitBtn.innerHTML = originalHtml;
                    }
                }, 900);
            })
            .catch((err) => {
                showToast(err.message || 'Error adding to cart', 'error');
                if (submitBtn) {
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = originalHtml;
                }
            });
    });

    // AJAX Wishlist Toggle
    document.addEventListener('click', function (e) {
        const btn = e.target.closest('.fh-fav-btn[data-food-id]');
        if (!btn) return;

        e.preventDefault();
        const foodId = btn.getAttribute('data-food-id');
        const url = btn.getAttribute('data-url');
        fetch(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
                'X-Requested-With': 'XMLHttpRequest'
            },
            body: 'foodId=' + encodeURIComponent(foodId)
        })
            .then(async (res) => {
                const data = await res.json().catch(() => ({}));
                if (res.status === 401 && data.redirect) {
                    window.location.href = data.redirect;
                    return;
                }
                if (!res.ok || !data.success) {
                    throw new Error(data.message || 'Wishlist error');
                }
                btn.classList.toggle('active', data.favorited);
                btn.classList.remove('pop');
                void btn.offsetWidth;
                btn.classList.add('pop');
                btn.innerHTML = data.favorited ? '&#10084;' : '&#9825;';
                showToast(data.message, 'success');
            })
            .catch((err) => showToast(err.message, 'error'));
    });

    // Password Visibility Toggle
    document.addEventListener('click', function (e) {
        const toggle = e.target.closest('.fh-pw-toggle');
        if (!toggle) return;
        const targetId = toggle.getAttribute('data-target');
        const input = targetId ? document.getElementById(targetId) : toggle.closest('.input-group')?.querySelector('input');
        if (!input) return;
        const showing = input.type === 'text';
        input.type = showing ? 'password' : 'text';
        const icon = toggle.querySelector('i');
        if (icon) {
            icon.className = showing ? 'bi bi-eye' : 'bi bi-eye-slash';
        }
    });

    // Coupon Quick-Fill buttons on Cart page
    document.addEventListener('click', function (e) {
        const pill = e.target.closest('[data-coupon-fill]');
        if (!pill) return;
        const input = document.getElementById('couponCodeInput');
        if (input) {
            input.value = pill.getAttribute('data-coupon-fill');
            input.focus();
            showToast('Coupon ' + input.value + ' ready — click Apply!', 'success');
        }
    });
})();
