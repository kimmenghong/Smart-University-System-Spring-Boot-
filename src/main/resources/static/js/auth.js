/**
 * Aurelia Global University (AGU) — Authentication UI Helper
 * Handles accessible password visibility toggle, double-submission safeguards, and keyboard interactions.
 * Security notice: Passwords are NEVER hardcoded or managed in client-side scripts.
 */
document.addEventListener('DOMContentLoaded', function () {
    // 1. Password Visibility Toggle
    document.querySelectorAll('.btn-toggle-password').forEach(function (btn) {
        btn.setAttribute('type', 'button');

        function toggleVisibility() {
            var targetId = btn.getAttribute('data-target');
            var input = document.getElementById(targetId);
            if (!input) return;

            var icon = btn.querySelector('i');
            var isCurrentlyPassword = input.type === 'password';

            if (isCurrentlyPassword) {
                input.type = 'text';
                btn.setAttribute('aria-pressed', 'true');
                btn.setAttribute('aria-label', 'Hide password');
                if (icon) {
                    icon.classList.remove('bi-eye');
                    icon.classList.add('bi-eye-slash');
                }
            } else {
                input.type = 'password';
                btn.setAttribute('aria-pressed', 'false');
                btn.setAttribute('aria-label', 'Show password');
                if (icon) {
                    icon.classList.remove('bi-eye-slash');
                    icon.classList.add('bi-eye');
                }
            }
        }

        btn.addEventListener('click', toggleVisibility);

        // Keyboard interaction: Space or Enter
        btn.addEventListener('keydown', function (e) {
            if (e.key === ' ' || e.key === 'Enter') {
                e.preventDefault();
                toggleVisibility();
            }
        });
    });

    // 2. Prevent accidental double submissions with a safe loading state
    document.querySelectorAll('form.auth-form').forEach(function (form) {
        form.addEventListener('submit', function (e) {
            if (!form.checkValidity()) {
                return;
            }

            var submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn) {
                setTimeout(function () {
                    submitBtn.disabled = true;
                }, 10);

                var spinner = document.createElement('span');
                spinner.className = 'spinner-border spinner-border-sm me-2';
                spinner.setAttribute('role', 'status');
                spinner.setAttribute('aria-hidden', 'true');

                submitBtn.textContent = ' Signing In...';
                submitBtn.prepend(spinner);
            }
        });
    });

    // 3. Demo username autofill (Available only when demo profile badges exist)
    // NOTE: Only fills username; passwords must always be securely entered by the user
    document.querySelectorAll('.demo-pill').forEach(function (pill) {
        pill.addEventListener('click', function () {
            var user = this.getAttribute('data-username');
            var userInput = document.getElementById('username');
            var passInput = document.getElementById('password');
            if (userInput && user) {
                userInput.value = user;
                if (passInput) {
                    passInput.focus();
                } else {
                    userInput.focus();
                }
            }
        });
    });
});
