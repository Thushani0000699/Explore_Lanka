import { useEffect, useState, useRef } from 'react';
import { useParams, Navigate } from 'react-router-dom';
import { Plus, Pencil, Trash2, X, Upload, Search } from 'lucide-react';
import { resources } from '../lib/resources';
import { useAuth } from '../context/AuthContext';
import { useData, ErrorBox, Empty, Loading } from '../components/UI';
import { api, errorMessage } from '../lib/api';
import { recordId } from '../lib/travel';
export default function Manage() {
    const { resource } = useParams();
    const config = resources[resource];
    const { role } = useAuth();
    if (!config || config.role !== role)
        return <Navigate to="/dashboard" replace/>;
    return <ResourceManager key={resource} resource={resource} config={config}/>;
}
function ResourceManager({ resource, config }) {
    const { data, error, loading, reload } = useData('/' + resource);
    const [edit, setEdit] = useState(null), [remove, setRemove] = useState(null), [query, setQuery] = useState(''), [actionError, setActionError] = useState(''), [busy, setBusy] = useState(false);
    async function destroy() {
        setBusy(true);
        try {
            await api.delete(`/${resource}/${recordId(remove)}`);
            setRemove(null);
            reload();
        }
        catch (e) {
            setActionError(errorMessage(e));
        }
        finally {
            setBusy(false);
        }
    }
    const fields = config.fields.filter(f => !['description', 'imageUrl'].includes(f.name)).slice(0, 5);
    return <><div className="management-heading"><div><p className="eyebrow">MANAGE YOUR ISLAND</p><h1>{config.title}</h1><p className="muted">Keep your travel experiences up to date.</p></div><button className="btn" onClick={() => setEdit({})}><Plus size={18}/> Add {config.singular}</button></div><div className="filter-bar"><label><Search size={17}/><input placeholder={`Search ${config.title.toLowerCase()}…`} aria-label="Search records" value={query} onChange={e => setQuery(e.target.value)}/></label></div><ErrorBox message={error || actionError}/>{loading ? <Loading /> : data?.length ? <div className="table-wrap"><table><thead><tr>{fields.map(f => <th key={f.name}>{f.label}</th>)}<th>Actions</th></tr></thead><tbody>{data.filter(d => JSON.stringify(d).toLowerCase().includes(query.toLowerCase())).map(row => <tr key={recordId(row)}>{fields.map(f => <td key={f.name}>{f.type === 'checkbox' ? <span className={`badge ${row[f.name] ? '' : 'inactive'}`}>{row[f.name] ? 'Available' : 'Unavailable'}</span> : f.type === 'relation' ? (row[f.name === 'packageId' ? 'tourPackage' : f.name.replace('Id', '')]?.name || row.destination?.name || row.tourPackage?.packageName || row.vehicle?.vehicleNumber) : String(row[f.name] ?? '—')}</td>)}<td><div className="flex gap-2"><button className="icon-button" aria-label={`Edit ${config.singular}`} onClick={() => setEdit(row)}><Pencil size={16}/></button><button className="icon-button danger" aria-label={`Delete ${config.singular}`} onClick={() => { setActionError(''); setRemove(row); }}><Trash2 size={16}/></button></div></td></tr>)}</tbody></table></div> : <Empty text={`No ${config.title.toLowerCase()} yet.`}/>} {edit && <Editor {...{ resource, config, edit }} onClose={() => setEdit(null)} onSaved={() => { setEdit(null); reload(); }}/>}{remove && <Modal title={`Delete this ${config.singular}?`} onClose={() => setRemove(null)}><p className="prose mb-5">This removes the record permanently. Records used by other bookings or services cannot be deleted.</p><ErrorBox message={actionError}/><div className="flex gap-3"><button className="btn btn-danger" disabled={busy} onClick={destroy}>{busy ? 'Deleting…' : 'Delete record'}</button><button className="btn btn-outline" onClick={() => setRemove(null)}>Keep record</button></div></Modal>}</>;
}
export function Modal({ title, onClose, children }) { const ref = useRef(null); useEffect(() => { const dialog = ref.current; dialog.showModal(); return () => dialog.close(); }, []); return <dialog ref={ref} className="modal" onCancel={onClose}><div className="modal-heading"><h2>{title}</h2><button className="icon-button" aria-label="Close dialog" onClick={onClose}><X /></button></div>{children}</dialog>; }
function Editor({ resource, config, edit, onClose, onSaved }) {
    const initial = Object.fromEntries(config.fields.map(f => [f.name, f.type === 'relation' ? (edit[f.name === 'packageId' ? 'tourPackage' : f.name.replace('Id', '')] ? recordId(edit[f.name === 'packageId' ? 'tourPackage' : f.name.replace('Id', '')]) : '') : edit[f.name] ?? (f.type === 'checkbox' ? true : '')]));
    const [values, setValues] = useState(initial), [error, setError] = useState(''), [busy, setBusy] = useState(false), [uploading, setUploading] = useState(false);
    const set = (key, value) => setValues(v => ({ ...v, [key]: value }));
    async function upload(e) {
        const file = e.target.files?.[0];
        if (!file)
            return;
        setUploading(true);
        setError('');
        try {
            const form = new FormData();
            form.append('file', file);
            const { data } = await api.post('/images', form);
            set('imageUrl', data.url);
        }
        catch (e) {
            setError(errorMessage(e));
        }
        finally {
            setUploading(false);
        }
    }
    async function submit(e) {
        e.preventDefault();
        setBusy(true);
        setError('');
        try {
            const dto = Object.fromEntries(config.fields.map(f => [f.name, ['number', 'relation'].includes(f.type) ? Number(values[f.name]) : values[f.name]]));
            const id = recordId(edit);
            await api[id ? 'put' : 'post']('/' + resource + (id ? '/' + id : ''), dto);
            onSaved();
        }
        catch (e) {
            setError(errorMessage(e));
        }
        finally {
            setBusy(false);
        }
    }
    return <Modal title={`${recordId(edit) ? 'Edit' : 'Add'} ${config.singular}`} onClose={onClose}><form onSubmit={submit} className="form-stack"><ErrorBox message={error}/>{config.fields.map(f => <label key={f.name} className={f.type === 'checkbox' ? 'checkbox-label' : ''}>{f.label}{f.type === 'textarea' ? <textarea required maxLength={f.maxLength} value={values[f.name]} onChange={e => set(f.name, e.target.value)}/> : f.type === 'checkbox' ? <input type="checkbox" checked={values[f.name]} onChange={e => set(f.name, e.target.checked)}/> : f.type === 'relation' ? <Relation field={f} value={values[f.name]} onChange={v => set(f.name, v)}/> : f.type === 'select' ? <select required value={values[f.name]} onChange={e => set(f.name, e.target.value)}><option value="">Select {f.label.toLowerCase()}</option>{f.options.map(v => <option key={v}>{v}</option>)}</select> : f.type === 'image' ? <><input value={values[f.name]} maxLength={500} placeholder="https://… or upload an image" onChange={e => set(f.name, e.target.value)}/><span className="upload-label"><Upload size={16}/>{uploading ? 'Uploading…' : 'Upload JPEG or PNG · up to 5 MB'}<input type="file" accept="image/jpeg,image/png" onChange={upload} disabled={uploading}/></span></> : <input type={f.type} required min={f.min} max={f.max} step={f.step} maxLength={150} value={values[f.name]} onChange={e => set(f.name, e.target.value)}/>}</label>)}<button className="btn" disabled={busy || uploading}>{busy ? 'Saving…' : 'Save ' + config.singular}</button></form></Modal>;
}
function Relation({ field, value, onChange }) { const { data, error } = useData('/' + field.source); return <><select value={value} required onChange={e => onChange(e.target.value)}><option value="">Choose {field.label.toLowerCase()}</option>{data?.map(v => <option key={recordId(v)} value={recordId(v)}>{v.name || v.packageName || v.vehicleNumber}</option>)}</select><ErrorBox message={error}/></>; }
