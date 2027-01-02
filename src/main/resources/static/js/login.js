function togglePassword() {
  const input = document.getElementById('password');
  if (input) {
    input.type = input.type === 'password' ? 'text' : 'password';
  }
}

function fillDemo(username) {
  const userInput = document.getElementById('username');
  const passInput = document.getElementById('password');
  if (userInput && passInput) {
    userInput.value = username;
    passInput.value = '123456';
    userInput.focus();
  }
}
