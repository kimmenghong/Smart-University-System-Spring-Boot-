/**
 * Aurelia Global University (AGU) — Assignments Management JavaScript
 */
document.addEventListener('DOMContentLoaded', function () {
    initAssignmentDateValidation();
    initFileUploadValidation();
});

function initAssignmentDateValidation() {
    const openingInput = document.getElementById('openingAt');
    const dueInput = document.getElementById('dueAt');
    const closingInput = document.getElementById('closingAt');

    if (!dueInput) return;

    function validateDates() {
        if (!dueInput.value) return;

        const dueVal = new Date(dueInput.value);

        if (openingInput && openingInput.value) {
            const openVal = new Date(openingInput.value);
            if (openVal > dueVal) {
                openingInput.setCustomValidity('Opening date cannot exceed the submission deadline.');
            } else {
                openingInput.setCustomValidity('');
            }
        }

        if (closingInput && closingInput.value) {
            const closeVal = new Date(closingInput.value);
            if (closeVal < dueVal) {
                closingInput.setCustomValidity('Closing date cannot be earlier than the submission deadline.');
            } else {
                closingInput.setCustomValidity('');
            }
        }
    }

    if (openingInput) openingInput.addEventListener('change', validateDates);
    dueInput.addEventListener('change', validateDates);
    if (closingInput) closingInput.addEventListener('change', validateDates);
}

function initFileUploadValidation() {
    const fileInputs = document.querySelectorAll('input[type="file"][data-max-size]');
    fileInputs.forEach(input => {
        input.addEventListener('change', function () {
            const maxBytes = parseInt(this.getAttribute('data-max-size') || (15 * 1024 * 1024), 10);
            if (this.files && this.files.length > 0) {
                for (let i = 0; i < this.files.length; i++) {
                    const f = this.files[i];
                    if (f.size > maxBytes) {
                        alert(`File "${f.name}" exceeds the maximum limit of 15MB.`);
                        this.value = '';
                        return;
                    }
                }
            }
        });
    });
}

