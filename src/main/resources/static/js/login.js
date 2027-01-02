function togglePassword() {
  const input = document.getElementById('password');
  if (input) {
    input.type = input.type === 'password' ? 'text' : 'password';
  }
}

function fillDemo(username) {
  const userInput = document.getElementById('username');
  const passInput = document.getElementById('password');
  const errBox = document.getElementById('loginClientError');
  if (errBox) {
    errBox.style.display = 'none';
    errBox.textContent = '';
  }
  if (userInput && passInput) {
    userInput.value = username;
    passInput.value = '123456';
    userInput.focus();
  }
}

function validateLoginForm() {
  const userInput = document.getElementById('username');
  const passInput = document.getElementById('password');
  const errBox = document.getElementById('loginClientError');
  const username = userInput ? userInput.value.trim() : '';
  const password = passInput ? passInput.value.trim() : '';
  if (!username || !password) {
    if (errBox) {
      errBox.textContent = 'Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.';
      errBox.style.display = 'flex';
    }
    if (!username && userInput) {
      userInput.focus();
    } else if (passInput) {
      passInput.focus();
    }
    return false;
  }
  if (errBox) {
    errBox.style.display = 'none';
    errBox.textContent = '';
  }
  return true;
}
