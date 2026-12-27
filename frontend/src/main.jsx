import { useEffect, useRef, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { listContacts, saveContact, deleteContact } from './api.js';
import './styles.css';

const fields = [
  ['lastName', 'Фамилия'], ['firstName', 'Имя'], ['phone1', 'Номер 1'],
  ['phone2', 'Номер 2'], ['phone3', 'Номер 3'],
];

const popupFiles = import.meta.glob('./popups/*.{jpg,jpeg,png,webp}', {
  eager: true,
  import: 'default',
});
const popups = ['left', 'right'].map(side => ({
  side,
  src: Object.entries(popupFiles).find(([path]) => path.startsWith('./popups/' + side + '.'))?.[1],
}));

function SidePopups() {
  const [active, setActive] = useState(null);

  useEffect(() => {
    if (!popups.every(popup => popup.src)) return;

    let timer;
    let cancelled = false;
    function show(index) {
      if (cancelled) return;
      setActive(popups[index]);
      timer = setTimeout(() => {
        setActive(null);
        timer = setTimeout(() => show(1 - index), 2000);
      }, 5000);
    }

    Promise.all(popups.map(({ src }) => {
      const image = new Image();
      image.src = src;
      return image.decode();
    })).then(() => show(0)).catch(() => console.warn('Не удалось загрузить боковые картинки.'));

    return () => {
      cancelled = true;
      clearTimeout(timer);
    };
  }, []);

  if (!active) return null;
  return <img src={active.src} alt="" style={{
    position: 'fixed', [active.side]: '12px', bottom: '16px', zIndex: 2,
    width: 'clamp(96px, 17vw, 260px)', maxHeight: '30vh', objectFit: 'contain',
    borderRadius: '14px', boxShadow: '0 6px 24px #172f3933', pointerEvents: 'none',
  }} />;
}

function App() {
  const [contacts, setContacts] = useState([]);
  const [query, setQuery] = useState('');
  const [revision, setRevision] = useState(0);
  const [loading, setLoading] = useState(true);
  const [failed, setFailed] = useState(false);
  const [editing, setEditing] = useState(undefined);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const dialog = useRef(null);

  useEffect(() => {
    const controller = new AbortController();
    setLoading(true);
    setFailed(false);
    const timer = setTimeout(async () => {
      try {
        const data = await listContacts(query, controller.signal);
        if (!controller.signal.aborted) setContacts(data);
      } catch {
        if (!controller.signal.aborted) setFailed(true);
      } finally {
        if (!controller.signal.aborted) setLoading(false);
      }
    }, 180);
    return () => {
      clearTimeout(timer);
      controller.abort();
    };
  }, [query, revision]);

  useEffect(() => {
    if (editing !== undefined) dialog.current.showModal();
  }, [editing]);

  function openForm(contact) {
    setEditing(contact);
    setError('');
  }

  async function change(action) {
    setSaving(true);
    setError('');
    try {
      await action();
      if (dialog.current.open) {
        dialog.current.close();
        setQuery('');
      }
      setRevision(value => value + 1);
    } catch (e) {
      setError(e.message);
    } finally {
      setSaving(false);
    }
  }

  function submit(event) {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(event.currentTarget));
    change(() => saveContact(editing?.id, data));
  }

  function remove(contact) {
    if (window.confirm('Удалить контакт «' + contact.lastName + ' ' + contact.firstName + '»?')) {
      change(() => deleteContact(contact.id));
    }
  }

  return <main>
    <SidePopups />
    <header>
      <div className="brand" aria-hidden="true">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
          <rect x="5" y="3" width="16" height="18" rx="3"/>
          <path d="M2 8h6M2 16h6M10 17a4 4 0 0 1 8 0"/>
          <circle cx="14" cy="9" r="2.2"/>
        </svg>
      </div>
      <h1>Телефонный справочник</h1>
      <button className="primary" disabled={saving} onClick={() => openForm(null)}>＋ Добавить контакт</button>
    </header>
    <section>
      <div className="toolbar">
        <h2>Контакты <span>{!loading && !failed && contacts.length}</span></h2>
        <input type="search" aria-label="Поиск" placeholder="Фамилия, имя или номер"
          value={query} onChange={event => setQuery(event.target.value)} />
      </div>
      {error && editing === undefined && <p role="alert">{error}</p>}
      {loading ? <p role="status">Загрузка…</p> : failed ?
        <p role="alert">Справочник недоступен. <button onClick={() => setRevision(v => v + 1)}>Повторить</button></p>
        : contacts.length === 0 ?
          <div className="empty">
            <h2>{query ? 'Ничего не найдено' : 'Пока нет контактов'}</h2>
            {query ? <button onClick={() => setQuery('')}>Сбросить поиск</button>
              : <button onClick={() => openForm(null)}>Добавить первый контакт</button>}
          </div>
        : contacts.map(c => <article key={c.id}>
          <b className="avatar" aria-hidden="true">{c.lastName[0]}{c.firstName[0]}</b>
          <dl>
            {fields.map(([name, label]) => <div key={name}>
              <dt>{label}</dt>
              <dd>{name.startsWith('phone')
                ? c[name] ? <a href={'tel:' + c[name]}>{c[name]}</a> : '—'
                : <strong>{c[name]}</strong>}
              </dd>
            </div>)}
          </dl>
          <div className="actions">
            <button disabled={saving} onClick={() => openForm(c)}>Изменить</button>
            <button disabled={saving} className="danger" onClick={() => remove(c)}>Удалить</button>
          </div>
        </article>)}
    </section>
    <dialog ref={dialog} onClose={() => { setEditing(undefined); setError(''); }} aria-labelledby="title" onCancel={event => saving && event.preventDefault()}>
       {editing !== undefined && <form onSubmit={submit}>
        <h2 id="title">{editing ? 'Изменить контакт' : 'Новый контакт'}</h2>
        {fields.map(([name, label], index) => <label key={name}>
          {label}{index < 3 && ' *'}
          <input name={name} defaultValue={editing?.[name] ?? ''} required={index < 3}
            maxLength={index < 2 ? 100 : 30} type={index < 2 ? 'text' : 'tel'} />
        </label>)}
        {error && <div role="alert">{error}</div>}
        <div className="actions">
          <button type="button" disabled={saving} onClick={() => dialog.current.close()}>Отмена</button>
          <button className="primary" disabled={saving}>Сохранить</button>
        </div>
      </form>}
    </dialog>
  </main>;
}

createRoot(document.getElementById('root')).render(<App />);
