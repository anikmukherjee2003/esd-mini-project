import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { Search, Plus, GraduationCap, BookOpen, Pencil, Trash2, X, ChevronRight, Layers3, Menu, AlertCircle, Check } from 'lucide-react';
import './styles.css';

const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';
async function request(path, options = {}) {
  const response = await fetch(`${API}${path}`, { ...options, credentials: 'include', headers: { 'Content-Type': 'application/json', ...options.headers } });
  if (!response.ok) { const err = await response.json().catch(() => ({})); throw new Error(err.message || `Request failed (${response.status})`); }
  return response.status === 204 ? null : response.json();
}

function App() {
  const [items, setItems] = useState([]), [courses, setCourses] = useState([]), [selected, setSelected] = useState(null);
  const [session, setSession] = useState(null);
  const [query, setQuery] = useState(''), [modal, setModal] = useState(null), [notice, setNotice] = useState(''), [error, setError] = useState(''), [loading, setLoading] = useState(true);
  const load = async () => { setLoading(true); try { const [s, c] = await Promise.all([request('/specialisations'), request('/courses')]); setItems(s); setCourses(c); setSelected(current => s.find(x => x.id === current?.id) || s[0] || null); setError(''); } catch (e) { setError(e.message); } finally { setLoading(false); } };
  useEffect(() => { request('/session').then(user => { setSession(user); if (user.authenticated) load(); }).catch(() => setSession({ authenticated: false })); }, []);
  useEffect(() => { if (!notice) return; const t = setTimeout(() => setNotice(''), 3000); return () => clearTimeout(t); }, [notice]);
  const visible = useMemo(() => items.filter(x => x.name.toLowerCase().includes(query.toLowerCase())), [items, query]);
  const selectedCourses = selected ? (selected.courses || courses.filter(c => c.specialisationId === selected.id)) : [];
  const openForm = item => { if (session.role !== 'ADMIN') return; setError(''); setModal({ type: 'form', item }); };
  const save = async data => { try { const editing = Boolean(modal.item); await request(editing ? `/specialisations/${modal.item.id}` : '/specialisations', { method: editing ? 'PUT' : 'POST', body: JSON.stringify(data) }); setModal(null); setNotice(editing ? 'Specialisation updated' : 'Specialisation created'); await load(); } catch (e) { setError(e.message); } };
  const remove = async () => { try { await request(`/specialisations/${modal.item.id}`, { method: 'DELETE' }); setModal(null); setNotice('Specialisation deleted'); await load(); } catch (e) { setError(e.message); } };

  if (!session) return <div className="auth-screen"><div className="auth-card"><div className="brand-mark"><GraduationCap size={22}/></div><h1>Academic ERP</h1><p>Checking your sign-in…</p></div></div>;
  if (!session.authenticated) return <div className="auth-screen"><div className="auth-card"><div className="brand-mark"><GraduationCap size={22}/></div><div className="eyebrow">ACADEMIC CATALOGUE</div><h1>Academic ERP</h1><p>Sign in with your university Google account to continue.</p><a className="primary-button" href="http://localhost:8080/oauth2/authorization/google">Continue with Google</a></div></div>;
  return <div className="app-shell">
    <aside className="sidebar"><div className="brand"><div className="brand-mark"><GraduationCap size={21}/></div><div><strong>Academic ERP</strong><span>ADMINISTRATION</span></div><button className="icon-button mobile-menu"><Menu size={19}/></button></div>
      <div className="nav-label">ACADEMIC</div><div className="nav-item active"><Layers3 size={17}/><span>Specialisations</span><ChevronRight className="nav-chevron" size={15}/></div><div className="nav-item muted"><BookOpen size={17}/><span>Courses</span></div>
      <div className="sidebar-bottom"><div className="avatar">AD</div><div className="user-meta"><strong>Admin Department</strong><span>Academic office</span></div><span className="online-dot"/></div>
    </aside>
    <main className="main"><header className="topbar"><div className="breadcrumb">Academic <ChevronRight size={14}/> <strong>Specialisations</strong></div><div className="top-user"><span>{session.name} · {session.role}</span><a className="logout-link" href="http://localhost:8080/logout">Sign out</a><div className="avatar small">{session.name?.slice(0,2).toUpperCase()}</div></div></header>
      <div className="content"><div className="page-intro"><div><div className="eyebrow">ACADEMIC CATALOGUE</div><h1>Course specialisations</h1><p>Organise areas of study and manage the courses assigned to each one.</p></div><button className="primary-button" onClick={() => openForm(null)}><Plus size={17}/> New specialisation</button></div>
        <section className="stat-row"><div className="stat-card"><div className="stat-icon violet"><Layers3 size={19}/></div><div><span>Total specialisations</span><strong>{items.length}</strong></div></div><div className="stat-card"><div className="stat-icon blue"><BookOpen size={19}/></div><div><span>Total courses</span><strong>{courses.length}</strong></div></div><div className="stat-card"><div className="stat-icon green"><GraduationCap size={19}/></div><div><span>With courses</span><strong>{items.filter(s => s.courses?.length > 0).length}</strong></div></div></section>
        <section className="workspace"><div className="list-panel"><div className="panel-heading"><div><h2>Specialisations</h2><span>{items.length} in catalogue</span></div>{session.role === 'ADMIN' && <button className="icon-button" aria-label="Add specialisation" onClick={() => openForm(null)}><Plus size={18}/></button>}</div><label className="search-box"><Search size={16}/><input placeholder="Search specialisations" value={query} onChange={e => setQuery(e.target.value)}/>{query && <button onClick={() => setQuery('')} aria-label="Clear search"><X size={14}/></button>}</label>
          <div className="specialisation-list">{loading ? <div className="empty">Loading catalogue…</div> : error && !items.length ? <div className="empty">{error}<button className="text-button" onClick={load}>Retry</button></div> : visible.length ? visible.map(s => { const count = s.courses?.length ?? courses.filter(c => c.specialisationId === s.id).length; return <button key={s.id} className={`specialisation-item ${selected?.id === s.id ? 'selected' : ''}`} onClick={() => setSelected(s)}><span className="item-icon"><GraduationCap size={18}/></span><span className="item-copy"><strong>{s.name}</strong><small>{count} {count === 1 ? 'course' : 'courses'}</small></span><ChevronRight size={16} className="item-arrow"/></button>; }) : <div className="empty">{items.length ? 'No matching specialisations' : 'No specialisations yet. Add one to begin.'}</div>}</div>
          {session.role === 'ADMIN' && <button className="add-row" onClick={() => openForm(null)}><Plus size={16}/> Add a specialisation</button>}
        </div>
        <div className="detail-panel">{selected ? <><div className="detail-top"><div className="detail-heading"><div className="detail-icon"><GraduationCap size={23}/></div><div><div className="eyebrow">SPECIALISATION DETAILS</div><h2>{selected.name}</h2></div></div>{session.role === 'ADMIN' && <div className="actions"><button className="secondary-button" onClick={() => openForm(selected)}><Pencil size={15}/> Edit</button><button className="icon-button danger-icon" onClick={() => { setError(''); setModal({ type: 'delete', item: selected }); }} aria-label="Delete specialisation"><Trash2 size={17}/></button></div>}</div>
            {selected.description && <p className="description">{selected.description}</p>}<div className="divider"/><div className="course-heading"><div><h3>Registered courses</h3><p>Courses linked to this specialisation</p></div><span className="count-pill">{selectedCourses.length}</span></div>
            {selectedCourses.length ? <div className="course-table"><div className="course-table-head"><span>COURSE</span><span>COURSE CODE</span></div>{selectedCourses.map(c => <div className="course-row" key={c.id}><div className="course-title"><span className="course-book"><BookOpen size={16}/></span><strong>{c.title}</strong></div><code>{c.code}</code></div>)}</div> : <div className="course-empty"><div className="empty-book"><BookOpen size={22}/></div><strong>No courses registered</strong><span>Courses assigned to this specialisation will appear here.</span></div>}
            </> : <div className="welcome-empty"><div className="empty-book"><Layers3 size={24}/></div><strong>Select a specialisation</strong><span>Choose one from the list to see its registered courses.</span></div>}</div></section>
        <footer>Academic ERP <span>·</span> Course catalogue management</footer>
      </div>
    </main>
    {notice && <div className="toast"><Check size={17}/>{notice}</div>}
    {modal && <div className="overlay" onMouseDown={e => e.target === e.currentTarget && setModal(null)}><div className="modal"><div className="modal-head"><div><div className="eyebrow">{modal.type === 'delete' ? 'CONFIRM ACTION' : 'ACADEMIC CATALOGUE'}</div><h2>{modal.type === 'delete' ? 'Delete specialisation?' : modal.item ? 'Edit specialisation' : 'New specialisation'}</h2></div><button className="icon-button" onClick={() => setModal(null)} aria-label="Close"><X size={19}/></button></div>
      {modal.type === 'delete' ? <><p className="modal-copy">Delete <strong>{modal.item.name}</strong>? This action cannot be undone. Specialisations with registered courses cannot be deleted.</p>{error && <div className="error-box"><AlertCircle size={16}/>{error}</div>}<div className="modal-actions"><button className="secondary-button" onClick={() => setModal(null)}>Cancel</button><button className="delete-button" onClick={remove}><Trash2 size={15}/> Delete</button></div></> : <SpecialisationForm initial={modal.item} error={error} onCancel={() => setModal(null)} onSave={save}/>}
    </div></div>}
  </div>;
}

function SpecialisationForm({ initial, error, onCancel, onSave }) {
  const [name, setName] = useState(initial?.name || ''), [description, setDescription] = useState(initial?.description || ''), [busy, setBusy] = useState(false);
  return <form onSubmit={async e => { e.preventDefault(); setBusy(true); await onSave({ name: name.trim(), description: description.trim() || null }); setBusy(false); }}><p className="modal-copy">Add an area of study to the academic catalogue. Students and employees can identify courses by their specialisation.</p><label className="form-label">Specialisation name <span>*</span><input autoFocus required maxLength="120" placeholder="e.g. Data Science" value={name} onChange={e => setName(e.target.value)}/></label><label className="form-label">Description <small>Optional</small><textarea maxLength="1000" rows="3" placeholder="Briefly describe this area of study" value={description} onChange={e => setDescription(e.target.value)}/></label>{error && <div className="error-box"><AlertCircle size={16}/>{error}</div>}<div className="modal-actions"><button type="button" className="secondary-button" onClick={onCancel}>Cancel</button><button className="primary-button" disabled={busy}>{busy ? 'Saving…' : initial ? 'Save changes' : 'Create specialisation'}</button></div></form>;
}

createRoot(document.getElementById('root')).render(<App/>);
