document.querySelectorAll('[data-account-events]').forEach(panel => {
  const query = panel.querySelector('[data-account-filter]');
  const rows = [...panel.querySelectorAll('[data-account-event]')];
  const empty = panel.querySelector('[data-account-no-results]');
  const count = panel.querySelector('[data-account-count]');
  query.addEventListener('input', () => {
    const value = query.value.trim().toLocaleLowerCase();
    let visible = 0;
    rows.forEach(row => {
      row.hidden = !row.textContent.toLocaleLowerCase().includes(value);
      if (!row.hidden) visible++;
    });
    count.textContent = visible;
    empty.hidden = !rows.length || visible > 0;
  });
});
