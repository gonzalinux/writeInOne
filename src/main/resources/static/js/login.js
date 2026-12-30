const loginForm = document.getElementById('loginForm');
const forgotForm = document.getElementById('forgotForm');
const resetForm = document.getElementById('resetForm');
const pageTitle = document.getElementById('pageTitle');
const err = document.getElementById('error');
const forgotErr = document.getElementById('forgotError');
const resetErr = document.getElementById('resetError');
const resetEmailDisplay = document.getElementById('resetEmailDisplay');

let resetEmail = '';

// Only ever a same-origin relative path — an open '//host/path' would hand control to
// whatever query string produced the redirect.
function redirectTarget() {
  const r = new URLSearchParams(location.search).get('redirect');
  return (r && r.startsWith('/') && !r.startsWith('//')) ? r : '/admin';
}

const registerLink = document.querySelector('.footer-link a[href="/admin/register"]');
if (registerLink && location.search) registerLink.href = '/admin/register' + location.search;

function show(form, title) {
  loginForm.style.display = 'none';
  forgotForm.style.display = 'none';
  resetForm.style.display = 'none';
  form.style.display = '';
  pageTitle.textContent = title;
}

loginForm.addEventListener('submit', async e => {
  e.preventDefault();
  err.style.display = 'none';

  const res = await fetch('/auth/login', {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    credentials: 'include',
    body: JSON.stringify({
      email: document.getElementById('email').value,
      password: document.getElementById('password').value,
    }),
  });

  if (res.ok) {
    setTimeout(() => {
      location.href = redirectTarget();
    }, 0);
  } else {
    const data = await res.json().catch(() => ({}));
    err.textContent = res.status === 401 ? ADMIN_T['auth.invalidCredentials'] : data.details || ADMIN_T['somethingWrong'];
    err.style.display = 'block';
  }
});

document.getElementById('forgotLink').addEventListener('click', e => {
  e.preventDefault();
  show(forgotForm, ADMIN_T['auth.resetPassword']);
  document.getElementById('forgotEmail').focus();
});

forgotForm.addEventListener('submit', async e => {
  e.preventDefault();
  forgotErr.style.display = 'none';

  resetEmail = document.getElementById('forgotEmail').value;

  const res = await fetch('/auth/forgot-password', {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify({email: resetEmail}),
  });

  if (res.ok) {
    resetEmailDisplay.textContent = resetEmail;
    show(resetForm, ADMIN_T['auth.resetPassword']);
    document.getElementById('resetCode').focus();
  } else {
    const data = await res.json().catch(() => ({}));
    forgotErr.textContent = data.details || ADMIN_T['auth.sendCodeFailed'];
    forgotErr.style.display = 'block';
  }
});

resetForm.addEventListener('submit', async e => {
  e.preventDefault();
  resetErr.style.display = 'none';

  const res = await fetch('/auth/reset-password', {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify({
      email: resetEmail,
      code: document.getElementById('resetCode').value,
      password: document.getElementById('newPassword').value,
    }),
  });

  if (res.ok) {
    resetErr.textContent = ADMIN_T['auth.passwordReset'];
    resetErr.style.color = '#2a7d2a';
    resetErr.style.display = 'block';
    // Keep the redirect param alive across the bounce back to the plain login form, so a
    // password reset started from an invite link still lands back on the invite after login.
    setTimeout(() => {
      location.href = '/admin/login' + location.search;
    }, 1500);
  } else {
    const data = await res.json().catch(() => ({}));
    resetErr.textContent = res.status === 400 ? ADMIN_T['auth.invalidCode'] : data.details || ADMIN_T['somethingWrong'];
    resetErr.style.color = '#c00';
    resetErr.style.display = 'block';
  }
});

document.getElementById('resendResetBtn').addEventListener('click', async () => {
  resetErr.style.display = 'none';

  const res = await fetch('/auth/forgot-password', {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify({email: resetEmail}),
  });

  if (res.ok) {
    resetErr.textContent = ADMIN_T['auth.codeSent'];
    resetErr.style.color = '#2a7d2a';
    resetErr.style.display = 'block';
  } else {
    resetErr.textContent = ADMIN_T['auth.resendFailed'];
    resetErr.style.color = '#c00';
    resetErr.style.display = 'block';
  }
});

document.getElementById('backToLoginBtn').addEventListener('click', () => {
  forgotErr.style.display = 'none';
  show(loginForm, ADMIN_T['auth.logIn']);
});

document.getElementById('backToForgotBtn').addEventListener('click', () => {
  resetErr.style.display = 'none';
  show(forgotForm, ADMIN_T['auth.resetPassword']);
  document.getElementById('forgotEmail').focus();
});
