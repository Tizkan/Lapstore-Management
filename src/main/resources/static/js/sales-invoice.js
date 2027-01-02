const salesCart = new Map();

function formatVnd(n) {
  return Number(n).toLocaleString('vi-VN') + ' VNĐ';
}

function escapeHtml(str) {
  return String(str == null ? '' : str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function showStockWarn(msg) {
  const warn = document.getElementById('stockWarn');
  if (!warn) return;
  if (!msg) {
    warn.style.display = 'none';
    warn.textContent = '';
  } else {
    warn.textContent = msg;
    warn.style.display = 'flex';
  }
}

function updateStockBadge() {
  const sel = document.getElementById('productSelect');
  const badge = document.getElementById('liveStockBadge');
  if (!sel || !badge || sel.options.length === 0) return;
  const opt = sel.options[sel.selectedIndex];
  const stock = parseInt(opt.dataset.stock || '0', 10);
  const threshold = parseInt(opt.dataset.threshold || '5', 10);
  if (stock <= 0) {
    badge.textContent = 'Hết hàng (0)';
    badge.className = 'badge badge-red';
  } else {
    badge.textContent = 'Tồn kho còn: ' + stock;
    badge.className = 'badge ' + (stock < threshold ? 'badge-red' : 'badge-solid-green');
  }
}

function addLineItem() {
  showStockWarn('');
  const sel = document.getElementById('productSelect');
  const opt = sel.options[sel.selectedIndex];
  const id = opt.value;
  const code = opt.dataset.code;
  const name = opt.dataset.name;
  const price = parseFloat(opt.dataset.price);
  const stock = parseInt(opt.dataset.stock, 10);
  const warranty = parseInt(opt.dataset.warranty, 10);
  const rawQty = (document.getElementById('qtyInput').value || '').trim();
  if (!/^[1-9]\d*$/.test(rawQty)) {
    showStockWarn('Số lượng bán phải là số nguyên dương.');
    return;
  }
  const qty = Number(rawQty);
  if (!Number.isSafeInteger(qty) || qty <= 0) {
    showStockWarn('Số lượng bán phải là số nguyên dương.');
    return;
  }
  const existing = salesCart.get(id);
  const newQty = (existing ? existing.qty : 0) + qty;
  if (newQty > stock) {
    showStockWarn('Tồn kho không đủ. Số lượng còn lại của sản phẩm này: ' + stock + '.');
    return;
  }
  salesCart.set(id, { id, code, name, price, stock, warranty, qty: newQty });
  document.getElementById('qtyInput').value = 1;
  renderCart();
}

function stepQty(id, delta) {
  showStockWarn('');
  const item = salesCart.get(id);
  if (!item) return;
  const next = item.qty + delta;
  if (next <= 0) {
    salesCart.delete(id);
  } else if (next > item.stock) {
    showStockWarn('Tồn kho của ' + item.code + ' chỉ còn ' + item.stock + ' sản phẩm.');
    return;
  } else {
    item.qty = next;
  }
  renderCart();
}

function removeLineItem(id) {
  salesCart.delete(id);
  renderCart();
}

function validateBeforeSubmit() {
  if (salesCart.size === 0) {
    showStockWarn('Hóa đơn chưa có sản phẩm nào. Vui lòng thêm ít nhất một sản phẩm trước khi xác nhận.');
    return false;
  }
  return true;
}

function renderCart() {
  const tbody = document.getElementById('cartBody');
  tbody.innerHTML = '';
  let total = 0;
  let totalUnits = 0;
  if (salesCart.size === 0) {
    tbody.innerHTML = '<tr><td colspan="6"><div class="empty-state" style="padding:26px 16px;">Chưa có sản phẩm nào trong hóa đơn.</div></td></tr>';
  } else {
    salesCart.forEach(item => {
      const line = item.price * item.qty;
      total += line;
      totalUnits += item.qty;
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>
          <div style="font-weight:600;">${escapeHtml(item.name)}</div>
          <div class="mono" style="font-size:12px;">${escapeHtml(item.code)} (tồn: ${item.stock})</div>
          <input type="hidden" name="productIds" value="${escapeHtml(item.id)}">
          <input type="hidden" name="quantities" value="${item.qty}">
        </td>
        <td class="text-center">
          <div class="qty-stepper">
            <button type="button" onclick="stepQty('${item.id}', -1)">−</button>
            <span>${item.qty}</span>
            <button type="button" onclick="stepQty('${item.id}', 1)">+</button>
          </div>
        </td>
        <td class="num">${formatVnd(item.price)}</td>
        <td class="num" style="font-weight:700;">${formatVnd(line)}</td>
        <td class="text-center mono">${item.warranty} tháng</td>
        <td class="text-center">
          <button type="button" class="action-btn action-danger" onclick="removeLineItem('${item.id}')">Xóa</button>
        </td>
      `;
      tbody.appendChild(tr);
    });
  }
  document.getElementById('grandTotal').textContent = formatVnd(total);
  document.getElementById('itemCountBadge').textContent = totalUnits + ' sản phẩm';
}

document.addEventListener('DOMContentLoaded', updateStockBadge);
