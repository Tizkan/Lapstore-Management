function isAccountEditMode() {
  const modal = document.getElementById('accountModal');
  return modal && modal.dataset.editMode === 'true';
}

function openAccountModal() {
  const modal = document.getElementById('accountModal');
  if (modal) modal.classList.add('open');
}

function closeAccountModal() {
  if (isAccountEditMode()) {
    window.location.href = '/admin/accounts';
  } else {
    const modal = document.getElementById('accountModal');
    if (modal) modal.classList.remove('open');
  }
}

document.addEventListener('keydown', e => {
  if (e.key === 'Escape') closeAccountModal();
});
