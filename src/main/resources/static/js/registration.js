/**
 * SUMS Phase 5 Step 3 — Student Registration Interactive Validation
 * Live password policy checklist, confirmation matching, and accessible controls.
 */
document.addEventListener('DOMContentLoaded', function () {
    var passInput = document.getElementById('password');
    var confirmInput = document.getElementById('confirmPassword');

    var ruleLength = document.getElementById('ruleLength');
    var ruleMatch = document.getElementById('ruleMatch');

    function updateChecklist() {
        var pass = passInput ? passInput.value : '';
        var confirm = confirmInput ? confirmInput.value : '';

        // 1. Length check: min 12 characters
        if (ruleLength) {
            var iconLen = ruleLength.querySelector('i');
            if (pass.length >= 12) {
                ruleLength.className = 'valid';
                if (iconLen) iconLen.className = 'bi bi-check-circle-fill text-success';
            } else {
                ruleLength.className = pass.length > 0 ? 'invalid' : '';
                if (iconLen) iconLen.className = 'bi bi-circle text-muted';
            }
        }

        // 2. Matching check
        if (ruleMatch) {
            var iconMatch = ruleMatch.querySelector('i');
            if (confirm.length > 0 && pass === confirm) {
                ruleMatch.className = 'valid';
                if (iconMatch) iconMatch.className = 'bi bi-check-circle-fill text-success';
            } else if (confirm.length > 0 && pass !== confirm) {
                ruleMatch.className = 'invalid';
                if (iconMatch) iconMatch.className = 'bi bi-x-circle-fill text-danger';
            } else {
                ruleMatch.className = '';
                if (iconMatch) iconMatch.className = 'bi bi-circle text-muted';
            }
        }
    }

    if (passInput) {
        passInput.addEventListener('input', updateChecklist);
    }
    if (confirmInput) {
        confirmInput.addEventListener('input', updateChecklist);
    }

    // Password visibility toggle buttons
    document.querySelectorAll('.btn-toggle-password').forEach(function (btn) {
        btn.setAttribute('type', 'button');

        function toggleVisibility() {
            var targetId = btn.getAttribute('data-target');
            var input = document.getElementById(targetId);
            if (!input) return;

            var icon = btn.querySelector('i');
            var isPassword = input.type === 'password';

            if (isPassword) {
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
        btn.addEventListener('keydown', function (e) {
            if (e.key === ' ' || e.key === 'Enter') {
                e.preventDefault();
                toggleVisibility();
            }
        });
    });

    // Prevent duplicate registration submissions
    var form = document.getElementById('registrationForm');
    if (form) {
        form.addEventListener('submit', function () {
            if (!form.checkValidity()) return;

            var btn = document.getElementById('btnSubmitRegister');
            if (btn) {
                setTimeout(function () {
                    btn.disabled = true;
                }, 10);
                var spinner = document.createElement('span');
                spinner.className = 'spinner-border spinner-border-sm me-2';
                spinner.setAttribute('role', 'status');
                spinner.setAttribute('aria-hidden', 'true');
                btn.textContent = ' Creating Account...';
                btn.prepend(spinner);
            }
        });
    }
});
