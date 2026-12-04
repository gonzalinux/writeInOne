// ── Read data ──────────────────────────────────────────────
const data = document.getElementById('preview-data').dataset;
const postId = data.postId;
const siteId = data.siteId;
const lang = data.lang;
let status = data.status; // mutable: updated after publish/unpublish/schedule

// ── Elements ──────────────────────────────────────────────
const btnEditMode = document.getElementById('btn-edit-mode');
const btnSplitMode = document.getElementById('btn-split-mode');
const btnPreviewMode = document.getElementById('btn-preview-mode');
const btnSave = document.getElementById('btn-save');
const btnPublish = document.getElementById('btn-publish');
const btnSchedule = document.getElementById('btn-schedule');
const schedulePanel = document.getElementById('schedule-panel');
const scheduleInput = document.getElementById('schedule-input');
const btnScheduleConfirm = document.getElementById('btn-schedule-confirm');
const btnScheduleCancel = document.getElementById('btn-schedule-cancel');
const editSection = document.getElementById('edit-section');
const previewSection = document.getElementById('preview-section');
const errorStrip = document.getElementById('preview-error');
const unsavedBadge = document.getElementById('unsaved-badge');
const versionDropdownBtn = document.getElementById('version-dropdown-btn');
const versionDropdownMenu = document.getElementById('version-dropdown-menu');
const btnPublishVersion = document.getElementById('btn-publish-version');

// ── Version + status dropdown ──────────────────────────────
function reloadWithVersion(versionId) {
  const url = new URL(location.href);
  url.searchParams.set('versionId', versionId);
  location.href = url.toString();
}

function closeVersionDropdown() {
  versionDropdownMenu.hidden = true;
  versionDropdownBtn.setAttribute('aria-expanded', 'false');
}

versionDropdownBtn.addEventListener('click', e => {
  e.stopPropagation();
  const willOpen = versionDropdownMenu.hidden;
  versionDropdownMenu.hidden = !willOpen;
  versionDropdownBtn.setAttribute('aria-expanded', String(willOpen));
});

versionDropdownMenu.querySelectorAll('.version-dropdown__item').forEach(item => {
  const select = () => reloadWithVersion(item.dataset.versionId);
  item.addEventListener('click', select);
  item.addEventListener('keydown', e => {
    if (e.key === 'Enter' || e.key === ' ') {
      e.preventDefault();
      select();
    }
  });
});

document.addEventListener('click', e => {
  if (!versionDropdownMenu.hidden && !e.target.closest('.version-dropdown')) closeVersionDropdown();
});
document.addEventListener('keydown', e => {
  if (e.key === 'Escape') closeVersionDropdown();
});

if (btnPublishVersion) {
  btnPublishVersion.addEventListener('click', async () => {
    clearError();
    const versionId = versionDropdownMenu.querySelector('.version-dropdown__item--active')?.dataset.versionId;
    const res = await api(`/sites/${siteId}/posts/${postId}/translations/${lang}/versions/${versionId}/publish`, {
      method: 'POST'
    });
    if (!res) return;
    if (res.ok) {
      location.reload();
    } else {
      const text = await res.text().catch(() => res.statusText);
      showError('Publish version failed: ' + text);
    }
  });
}

// ── Post-level publish/unpublish button label ──────────────
function applyStatus(s) {
  status = s;
  btnPublish.textContent = s === 'published' ? 'Unpublish' : 'Publish';
}

applyStatus(status);

// ── Error helpers ─────────────────────────────────────────
function showError(msg) {
  errorStrip.textContent = msg;
  errorStrip.hidden = false;
}

function clearError() {
  errorStrip.hidden = true;
  errorStrip.textContent = '';
}

// ── Sync preview DOM from edit inputs ─────────────────────
function syncPreview() {
  const title = document.getElementById('edit-title').value;
  const excerpt = document.getElementById('edit-excerpt').value;
  const body = document.getElementById('edit-body').value;
  const cover = document.getElementById('edit-cover').value.trim();

  const previewTitle = previewSection.querySelector('.post-header__title');
  if (previewTitle) previewTitle.textContent = title;

  const previewExcerpt = previewSection.querySelector('.post-header__excerpt');
  if (previewExcerpt) previewExcerpt.textContent = excerpt;

  const previewCover = previewSection.querySelector('.post-header__cover');
  if (previewCover) {
    previewCover.src = cover;
    previewCover.hidden = !cover;
  }

  const previewBody = previewSection.querySelector('.post-body');
  if (previewBody) previewBody.innerHTML = marked.parse(body);
}

// ── Mode toggle ───────────────────────────────────────────
function setMode(mode) {
  const allBtns = [btnEditMode, btnSplitMode, btnPreviewMode];
  allBtns.forEach(b => b.classList.remove('preview-bar__btn--active'));

  const main = editSection.closest('main') || editSection.parentElement;
  main.classList.remove('split-pane');

  if (mode === 'edit') {
    editSection.hidden = false;
    previewSection.hidden = true;
    btnEditMode.classList.add('preview-bar__btn--active');
  } else if (mode === 'split') {
    syncPreview();
    editSection.hidden = false;
    previewSection.hidden = false;
    main.classList.add('split-pane');
    btnSplitMode.classList.add('preview-bar__btn--active');
    autoGrow();
  } else {
    syncPreview();
    editSection.hidden = true;
    previewSection.hidden = false;
    btnPreviewMode.classList.add('preview-bar__btn--active');
  }
}

btnEditMode.addEventListener('click', () => setMode('edit'));
btnSplitMode.addEventListener('click', () => setMode('split'));
btnPreviewMode.addEventListener('click', () => setMode('preview'));

// ── Auto-grow textarea ────────────────────────────────────
const bodyEditor = document.getElementById('edit-body');

function autoGrow() {
  const scrollY = window.scrollY;
  bodyEditor.style.height = 'auto';
  bodyEditor.style.height = bodyEditor.scrollHeight + 'px';
  window.scrollTo(0, scrollY);
}

bodyEditor.addEventListener('input', () => {
  autoGrow();
  if (!previewSection.hidden) syncPreview();
});
btnEditMode.addEventListener('click', autoGrow);

// ── Unsaved indicator ─────────────────────────────────────
function markUnsaved() {
  unsavedBadge.hidden = false;
  window.onbeforeunload = () => true;
  if (!previewSection.hidden) syncPreview();
}

const editInputs = document.querySelectorAll('#edit-section .edit-input');
editInputs.forEach(el => el.addEventListener('input', markUnsaved));

const tagPicker = createTagPicker(document.getElementById('edit-tags'), {
  siteId,
  initial: window.PREVIEW_TAGS || [],
  onChange: markUnsaved,
});

// ── Save ──────────────────────────────────────────────────
btnSave.addEventListener('click', async () => {
  clearError();
  const title = document.getElementById('edit-title').value;
  const body = document.getElementById('edit-body').value;
  const excerpt = document.getElementById('edit-excerpt').value;
  const slug = document.getElementById('edit-slug').value;
  const coverUrl = document.getElementById('edit-cover').value.trim() || null;
  const tags = tagPicker.getTags();

  const payload = {
    coverUrl,
    translations: {
      [lang]: {title, body, slug, excerpt}
    },
    tags
  };

  const res = await api(`/sites/${siteId}/posts/${postId}`, {
    method: 'PUT',
    body: JSON.stringify(payload)
  });

  if (!res) return; // 401 → redirected
  if (res.ok) {
    unsavedBadge.hidden = true;
    window.onbeforeunload = null;
    const result = await res.json();
    const newVersionId = result.latestVersions?.[lang]?.id;
    if (newVersionId) reloadWithVersion(newVersionId);
    else location.reload();
  } else {
    const data = await res.json().catch(() => ({}));
    showError('Save failed: ' + (data.details || data.error || res.statusText));
  }
});

// ── Publish / Unpublish ───────────────────────────────────
btnPublish.addEventListener('click', async () => {
  clearError();
  const action = status === 'published' ? 'unpublish' : 'publish';

  const res = await api(`/sites/${siteId}/posts/${postId}/${action}`, {
    method: 'POST'
  });

  if (!res) return;
  if (res.ok) {
    applyStatus(action === 'publish' ? 'published' : 'draft');
  } else {
    const text = await res.text().catch(() => res.statusText);
    showError(action.charAt(0).toUpperCase() + action.slice(1) + ' failed: ' + text);
  }
});

// ── Schedule toggle ───────────────────────────────────────
btnSchedule.addEventListener('click', () => {
  schedulePanel.hidden = !schedulePanel.hidden;
});

btnScheduleCancel.addEventListener('click', () => {
  schedulePanel.hidden = true;
});

// ── Schedule confirm ──────────────────────────────────────
btnScheduleConfirm.addEventListener('click', async () => {
  clearError();
  const value = scheduleInput.value;
  if (!value) {
    showError('Please select a date and time.');
    return;
  }
  const scheduledAt = new Date(value).toISOString();

  const res = await api(`/sites/${siteId}/posts/${postId}/schedule`, {
    method: 'POST',
    body: JSON.stringify({scheduledAt})
  });

  if (!res) return;
  if (res.ok) {
    applyStatus('scheduled');
    schedulePanel.hidden = true;
  } else {
    const text = await res.text().catch(() => res.statusText);
    showError('Schedule failed: ' + text);
  }
});
