(() => {
    'use strict';
    const form = document.querySelector('.agu-portal-search[data-search-url]');
    if (!form) return;
    const input = form.querySelector('input[type="search"]');
    const popup = form.querySelector('.agu-search-popup');
    const options = form.querySelector('.agu-search-options');
    const message = form.querySelector('.agu-search-message');
    let timer, pending, revision = 0, active = -1, hits = [];
    let composing = false;

    input.setAttribute('role', 'combobox');
    input.setAttribute('aria-autocomplete', 'list');
    input.setAttribute('aria-controls', options.id);
    input.setAttribute('aria-expanded', 'false');

    function clearResults() {
        active = -1;
        hits = [];
        options.replaceChildren();
        input.removeAttribute('aria-activedescendant');
    }

    function cancelPending() {
        clearTimeout(timer);
        pending?.abort();
        pending = undefined;
        return ++revision;
    }

    function open(text) {
        popup.hidden = false;
        input.setAttribute('aria-expanded', 'true');
        message.textContent = text;
    }

    function close() {
        cancelPending();
        clearResults();
        popup.hidden = true;
        input.setAttribute('aria-expanded', 'false');
        message.textContent = '';
    }

    function render(data) {
        clearResults();
        hits = (Array.isArray(data) ? data : []).filter(hit =>
            typeof hit?.title === 'string' &&
            typeof hit.href === 'string' && hit.href.startsWith('/') && !hit.href.startsWith('//') &&
            new URL(hit.href, location.origin).origin === location.origin
        );
        if (!hits.length) {
            open('No matches. Try another name, code or title.');
            return;
        }
        hits.forEach((hit, i) => {
            const option = document.createElement('div');
            option.id = 'aguPortalSearchOption' + i;
            option.className = 'agu-search-option';
            option.dataset.index = i;
            option.setAttribute('role', 'option');
            option.setAttribute('aria-selected', 'false');
            const title = document.createElement('strong');
            title.textContent = hit.title;
            const detail = document.createElement('small');
            detail.textContent = hit.detail || '';
            option.append(title, detail);
            options.append(option);
        });
        open(hits.length === 1 ? '1 suggestion' : hits.length + ' suggestions');
    }

    function load() {
        const token = cancelPending();
        clearResults();
        const q = input.value.trim();
        if (!q || composing) {
            close();
            return;
        }
        if (!popup.hidden) open('Searching…');
        timer = setTimeout(async () => {
            const own = new AbortController();
            pending = own;
            const url = new URL(form.dataset.searchUrl, location.origin);
            url.searchParams.set('q', q);
            open('Searching…');
            try {
                const res = await fetch(url, {
                    signal: own.signal, credentials: 'same-origin', cache: 'no-store',
                    headers: { Accept: 'application/json' }
                });
                if (!res.ok || res.redirected) throw new Error('Search unavailable');
                const data = await res.json();
                if (revision === token && input.value.trim() === q && document.activeElement === input) render(data);
            } catch (error) {
                if (revision === token && error.name !== 'AbortError' && document.activeElement === input) {
                    open('Suggestions unavailable. Try again or press Enter.');
                }
            } finally {
                if (pending === own) pending = undefined;
            }
        }, 115);
    }

    function select(i) {
        if (hits[i]) location.assign(hits[i].href);
    }

    input.addEventListener('input', load);
    input.addEventListener('focus', load);
    input.addEventListener('compositionstart', () => { composing = true; close(); });
    input.addEventListener('compositionend', () => { composing = false; load(); });
    input.addEventListener('keydown', e => {
        if (e.isComposing) return;
        if (e.key === 'Escape' && !popup.hidden) {
            e.preventDefault();
            e.stopPropagation();
            close();
            return;
        }
        if (!hits.length || (e.key !== 'ArrowDown' && e.key !== 'ArrowUp')) return;
        e.preventDefault();
        active = active < 0 ? (e.key === 'ArrowDown' ? 0 : hits.length - 1)
            : (active + (e.key === 'ArrowDown' ? 1 : -1) + hits.length) % hits.length;
        [...options.children].forEach((option, i) => option.setAttribute('aria-selected', String(i === active)));
        const selected = options.children[active];
        input.setAttribute('aria-activedescendant', selected.id);
        selected.scrollIntoView({ block: 'nearest' });
    });
    form.addEventListener('submit', e => {
        if (!input.value.trim()) { e.preventDefault(); input.focus(); return; }
        if (active >= 0 || (form.dataset.studentSearch === 'true' && hits.length)) {
            e.preventDefault();
            select(active < 0 ? 0 : active);
        }
    });
    options.addEventListener('pointerdown', e => { if (e.target.closest('.agu-search-option')) e.preventDefault(); });
    options.addEventListener('click', e => {
        const option = e.target.closest('.agu-search-option');
        if (option) select(Number(option.dataset.index));
    });
    form.addEventListener('focusout', e => { if (!form.contains(e.relatedTarget)) close(); });
    document.addEventListener('pointerdown', e => { if (!form.contains(e.target)) close(); });
})();
