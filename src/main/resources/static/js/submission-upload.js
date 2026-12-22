// AGU SUMS - Phase 6 Step 8: Submission Upload & File Validation

document.addEventListener('DOMContentLoaded', function () {
    const dropzone = document.getElementById('submissionDropzone');
    const fileInput = document.getElementById('submissionFiles');
    const fileListDisplay = document.getElementById('selectedFileList');

    if (dropzone && fileInput) {
        dropzone.addEventListener('click', () => fileInput.click());

        dropzone.addEventListener('dragover', (e) => {
            e.preventDefault();
            dropzone.classList.add('dragover');
        });

        dropzone.addEventListener('dragleave', () => {
            dropzone.classList.remove('dragover');
        });

        dropzone.addEventListener('drop', (e) => {
            e.preventDefault();
            dropzone.classList.remove('dragover');
            if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
                fileInput.files = e.dataTransfer.files;
                renderFileList(fileInput.files);
            }
        });

        fileInput.addEventListener('change', () => {
            renderFileList(fileInput.files);
        });
    }

    function renderFileList(files) {
        if (!fileListDisplay) return;
        fileListDisplay.innerHTML = '';
        if (!files || files.length === 0) return;

        const maxBytes = 20 * 1024 * 1024; // 20 MB

        Array.from(files).forEach((file, index) => {
            const sizeMb = (file.size / (1024 * 1024)).toFixed(2);
            const isOversized = file.size > maxBytes;

            const div = document.createElement('div');
            div.className = 'd-flex align-items-center justify-content-between p-2 mb-2 bg-white rounded border';
            div.innerHTML = `
                <div class="d-flex align-items-center gap-2 text-truncate">
                    <i class="bi bi-file-earmark-arrow-up text-primary fs-5"></i>
                    <div class="text-truncate">
                        <div class="fw-semibold small text-truncate ${isOversized ? 'text-danger' : 'text-dark'}">${escapeHtml(file.name)}</div>
                        <div class="text-muted" style="font-size: 0.75rem;">${sizeMb} MB ${isOversized ? '• <strong class="text-danger">Exceeds 20MB limit</strong>' : ''}</div>
                    </div>
                </div>
                <span class="badge ${isOversized ? 'bg-danger' : 'bg-light text-muted'}">${isOversized ? 'Too Large' : 'Ready'}</span>
            `;
            fileListDisplay.appendChild(div);
        });
    }

    function escapeHtml(str) {
        return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    }
});

