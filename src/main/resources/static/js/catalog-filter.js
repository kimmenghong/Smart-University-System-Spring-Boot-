document.querySelectorAll('[data-catalog-list]').forEach((list) => {
  const input = list.querySelector('[data-catalog-filter]');
  if (!input) return;
  const rows = Array.from(list.querySelectorAll('[data-catalog-row]'));
  const empty = list.querySelector('[data-catalog-no-results]');
  const count = list.querySelector('.catalog-count strong');
  const normalize = value => value.toLocaleLowerCase().replace(/\s+/g, ' ').trim();
  const records = rows.map(row => [row, normalize(row.textContent)]);
  input.addEventListener('input', () => {
    const query = normalize(input.value);
    let visible = 0;
    records.forEach(([row, content]) => {
      row.hidden = !content.includes(query);
      if (!row.hidden) visible++;
    });
    if (empty) empty.hidden = records.length === 0 || visible !== 0;
    if (count) count.textContent = visible;
  });
});
