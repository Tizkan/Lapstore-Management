const categorySpecTemplates = {
  RAM: ['Chuẩn DDR', 'Dung lượng', 'Bus', 'Độ trễ'],
  STORAGE: ['Dung lượng', 'Chuẩn kết nối', 'Loại ổ'],
  MOUSE: ['DPI', 'Kết nối', 'Trọng lượng'],
  KEYBOARD: ['Layout', 'Switch', 'Kết nối']
};

function isProductEditMode() {
  const modal = document.getElementById('productModal');
  return modal && modal.dataset.editMode === 'true';
}

function openProductModal() {
  const modal = document.getElementById('productModal');
  if (modal) modal.classList.add('open');
}

function closeProductModal() {
  if (isProductEditMode()) {
    window.location.href = '/admin/products';
  } else {
    const modal = document.getElementById('productModal');
    if (modal) modal.classList.remove('open');
  }
}

function filterProductTable() {
  const input = document.getElementById('prodFilter');
  if (!input) return;
  const kw = input.value.trim().toLowerCase();
  document.querySelectorAll('#productTable tbody tr').forEach(tr => {
    tr.style.display = tr.textContent.toLowerCase().includes(kw) ? '' : 'none';
  });
}

function addSpecRow(key, value) {
  const wrap = document.getElementById('specContainer');
  if (!wrap) return;
  const div = document.createElement('div');
  div.style.display = 'flex';
  div.style.gap = '8px';
  div.style.alignItems = 'center';
  div.innerHTML = `
    <input type="text" name="specKeys" class="form-control" maxlength="50" value="${key}" placeholder="Tên thông số">
    <input type="text" name="specValues" class="form-control" maxlength="100" value="${value}" placeholder="Giá trị">
    <button type="button" class="action-btn action-danger" onclick="this.parentElement.remove()">Xóa</button>
  `;
  wrap.appendChild(div);
}

function loadCategorySpecTemplate() {
  if (isProductEditMode()) return;
  const sel = document.getElementById('catSelect');
  const wrap = document.getElementById('specContainer');
  if (!sel || !wrap) return;
  wrap.innerHTML = '';
  (categorySpecTemplates[sel.value] || []).forEach(k => addSpecRow(k, ''));
}

document.addEventListener('DOMContentLoaded', () => {
  if (!isProductEditMode()) {
    loadCategorySpecTemplate();
  }
});

document.addEventListener('keydown', e => {
  if (e.key === 'Escape') closeProductModal();
});
