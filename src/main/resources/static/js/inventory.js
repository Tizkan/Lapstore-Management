function filterStockTable() {
  const input = document.getElementById('stockFilter');
  if (!input) return;
  const kw = input.value.trim().toLowerCase();
  document.querySelectorAll('#stockTable tbody tr').forEach(tr => {
    tr.style.display = tr.textContent.toLowerCase().includes(kw) ? '' : 'none';
  });
}

function selectImportProduct(pid) {
  const sel = document.getElementById('importProductSelect');
  if (sel && pid) {
    sel.value = pid;
    sel.focus();
  }
}
