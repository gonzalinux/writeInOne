// Tag picker for the post editors: type to search the site's tags, pick one or press Enter / comma to add
// what was typed (a new tag is created on save). Selected tags render as removable badges.
//
//   const picker = createTagPicker(document.getElementById('tagPicker'), {siteId, initial: ['kotlin']});
//   picker.getTags();         // selected names, plus anything still typed in the input
//   picker.setTags([...]);
//
// Expects api() from /js/api.js. The root element gets the .tag-select markup used elsewhere in the admin.
function createTagPicker(root, {siteId, initial = [], onChange = () => {}, placeholder = 'Add tag…'}) {
  root.classList.add('tag-select');
  root.innerHTML = `
    <div class="tag-select__control">
      <input type="text" autocomplete="off" role="combobox" aria-autocomplete="list" aria-expanded="false"/>
    </div>
    <div class="tag-select__menu" role="listbox" hidden></div>`;
  const control = root.querySelector('.tag-select__control');
  const input = root.querySelector('input');
  const menu = root.querySelector('.tag-select__menu');
  input.placeholder = placeholder;

  let selected = [];
  let options = [];   // [{name, isNew}] currently shown in the menu
  let active = -1;    // keyboard-highlighted option index
  let debounce = null;
  let requestSeq = 0;

  const same = (a, b) => a.toLowerCase() === b.toLowerCase();
  const isSelected = name => selected.some(s => same(s, name));

  function esc(str) {
    return String(str).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
  }

  function renderBadges() {
    control.querySelectorAll('.tag-badge').forEach(el => el.remove());
    selected.forEach(name => {
      const badge = document.createElement('span');
      badge.className = 'tag-badge tag-badge--removable';
      badge.innerHTML = `${esc(name)} <button type="button" class="tag-badge__remove" aria-label="Remove ${esc(name)}">&times;</button>`;
      badge.querySelector('button').addEventListener('click', e => {
        e.stopPropagation();
        remove(name);
      });
      control.insertBefore(badge, input);
    });
  }

  function add(name) {
    name = name.trim();
    if (!name || isSelected(name)) return;
    selected.push(name);
    renderBadges();
    onChange(getTags());
  }

  function remove(name) {
    selected = selected.filter(s => s !== name);
    renderBadges();
    onChange(getTags());
  }

  function closeMenu() {
    menu.hidden = true;
    active = -1;
    input.setAttribute('aria-expanded', 'false');
  }

  function renderMenu() {
    menu.innerHTML = options.length
      ? options.map((o, i) => `<div class="tag-select__item${i === active ? ' tag-select__item--active' : ''}"
          role="option" data-index="${i}">${o.isNew ? `Create “${esc(o.name)}”` : esc(o.name)}</div>`).join('')
      : '<div class="tag-select__empty">No more tags</div>';
    menu.querySelectorAll('[data-index]').forEach(item => {
      // mousedown so the pick happens before the input loses focus
      item.addEventListener('mousedown', e => {
        e.preventDefault();
        choose(Number(item.dataset.index));
      });
    });
    menu.hidden = false;
    input.setAttribute('aria-expanded', 'true');
  }

  async function refresh() {
    const query = input.value.replace(/,/g, '').trim();
    const seq = ++requestSeq;
    const params = new URLSearchParams();
    if (query) params.set('search', query);
    const res = await api(`/sites/${siteId}/tags?${params}`);
    const tags = res?.ok ? await res.json() : [];
    if (seq !== requestSeq) return; // a newer keystroke already answered

    options = tags.map(t => ({name: t.name, isNew: false})).filter(o => !isSelected(o.name));
    if (query && !tags.some(t => same(t.name, query)) && !isSelected(query)) {
      options.push({name: query, isNew: true});
    }
    active = query && options.length ? 0 : -1;
    renderMenu();
  }

  function choose(index) {
    const option = options[index];
    if (!option) return;
    add(option.name);
    input.value = '';
    refresh();
  }

  // Adds what is typed, reusing an existing tag's spelling when it matches case-insensitively.
  function commitTyped() {
    const typed = input.value.replace(/,/g, '').trim();
    if (!typed) return;
    const existing = options.find(o => !o.isNew && same(o.name, typed));
    add(existing ? existing.name : typed);
    input.value = '';
    refresh();
  }

  input.addEventListener('input', () => {
    if (input.value.includes(',')) {
      commitTyped();
      return;
    }
    clearTimeout(debounce);
    debounce = setTimeout(refresh, 200);
  });

  input.addEventListener('focus', refresh);
  input.addEventListener('blur', () => setTimeout(closeMenu, 0));

  input.addEventListener('keydown', e => {
    if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
      if (!options.length) return;
      e.preventDefault();
      const step = e.key === 'ArrowDown' ? 1 : -1;
      active = (active + step + options.length) % options.length;
      renderMenu();
    } else if (e.key === 'Enter') {
      e.preventDefault(); // never submit the surrounding form from here
      if (active >= 0 && !menu.hidden) choose(active);
      else commitTyped();
    } else if (e.key === 'Escape') {
      closeMenu();
    } else if (e.key === 'Backspace' && input.value === '' && selected.length) {
      remove(selected[selected.length - 1]);
    }
  });

  control.addEventListener('click', () => input.focus());

  function getTags() {
    const pending = input.value.replace(/,/g, '').trim();
    return pending && !isSelected(pending) ? [...selected, pending] : [...selected];
  }

  function setTags(names) {
    selected = [];
    names.forEach(n => {
      if (n.trim() && !isSelected(n)) selected.push(n.trim());
    });
    renderBadges();
  }

  setTags(initial);
  return {getTags, setTags};
}
