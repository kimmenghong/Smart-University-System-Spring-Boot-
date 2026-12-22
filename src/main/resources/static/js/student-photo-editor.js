document.querySelectorAll('[data-student-photo-editor]').forEach(editor => {
    const field = editor.querySelector('input[type="file"]');
    const remove = editor.querySelector('input[name="removePhoto"]');
    const preview = editor.querySelector('[data-photo-preview]');
    const initial = editor.querySelector('[data-photo-initial]');
    const status = editor.querySelector('[role="status"]');
    const original = preview.getAttribute('src') || '';
    let temporary;
    function show(url) {
        preview.hidden = !url;
        initial.hidden = !!url;
        if (url) preview.src = url;
        else preview.removeAttribute('src');
    }
    function discard() {
        if (temporary) URL.revokeObjectURL(temporary);
        temporary = undefined;
    }
    field.addEventListener('change', () => {
        discard();
        const f = field.files[0];
        if (!f) {
            show(remove?.checked ? '' : original);
            status.textContent = '';
            return;
        }
        if (f.size > 3 * 1024 * 1024 || !/^image\/(jpeg|png)$/.test(f.type)) {
            field.value = '';
            show(remove?.checked ? '' : original);
            status.textContent = 'Choose a JPEG or PNG image no larger than 3 MB.';
            return;
        }
        if (remove) remove.checked = false;
        temporary = URL.createObjectURL(f);
        show(temporary);
        status.textContent = 'New photo selected. Save Student to apply the change.';
    });
    remove?.addEventListener('change', () => {
        if (remove.checked) {
            field.value = '';
            discard();
        }
        show(remove.checked ? '' : original);
        status.textContent = remove.checked ? 'The uploaded photo will be removed when you save.' : '';
    });
    window.addEventListener('pagehide', discard, {once: true});
});
