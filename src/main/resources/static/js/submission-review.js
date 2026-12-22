// AGU SUMS - Phase 6 Step 8: Submission Review Script

document.addEventListener('DOMContentLoaded', function () {
    const scoreInput = document.getElementById('gradeScoreInput');
    const maxScoreEl = document.getElementById('maxScoreValue');

    if (scoreInput && maxScoreEl) {
        const maxScore = parseFloat(maxScoreEl.textContent || '100');
        scoreInput.addEventListener('input', function () {
            const val = parseFloat(scoreInput.value);
            if (val < 0) {
                scoreInput.setCustomValidity('Score cannot be negative');
            } else if (val > maxScore) {
                scoreInput.setCustomValidity('Score cannot exceed maximum score of ' + maxScore);
            } else {
                scoreInput.setCustomValidity('');
            }
        });
    }
});

