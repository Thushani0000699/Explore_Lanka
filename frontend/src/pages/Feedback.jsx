import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useData, ErrorBox, Loading, Empty } from '../components/UI';
import { api, errorMessage } from '../lib/api';
import { Modal } from './Manage';
export default function Feedback() {
    const { role } = useAuth();
    const { data, error, loading, reload } = useData('/feedback');
    const [actionError, setActionError] = useState(''), [busy, setBusy] = useState(false), [remove, setRemove] = useState(null);
    if (!['TOURIST', 'MARKETING_MANAGER'].includes(role))
        return <Navigate to="/dashboard"/>;
    async function submit(e, id) {
        e.preventDefault();
        const form = e.currentTarget;
        setBusy(true);
        setActionError('');
        try {
            const values = Object.fromEntries(new FormData(form));
            if (id)
                await api.put(`/feedback/${id}/response`, values);
            else
                await api.post('/feedback', { ...values, rating: Number(values.rating) });
            form.reset();
            reload();
        }
        catch (e) {
            setActionError(errorMessage(e));
        }
        finally {
            setBusy(false);
        }
    }
    async function destroy() {
        setBusy(true);
        try {
            await api.delete('/feedback/' + remove);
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
    return <><p className="eyebrow">EVERY STORY MATTERS</p><h1>{role === 'TOURIST' ? 'How was your journey?' : 'Traveler feedback'}</h1><p className="muted mb-8">Your experiences help us make the next journey even better.</p><ErrorBox message={error || actionError}/>{role === 'TOURIST' && <form className="panel form-stack mb-8" onSubmit={e => submit(e)}><label>Your rating<select name="rating" defaultValue="5">{[5, 4, 3, 2, 1].map(n => <option key={n} value={n}>{n} stars</option>)}</select></label><label>Share your experience<textarea required name="message" maxLength={2000} placeholder="The moments you loved, and what we could do better…"/></label><small>Your review and display name will appear publicly.</small><button className="btn" disabled={busy}>{busy ? 'Sending…' : 'Share my feedback'}</button></form>}{loading ? <Loading /> : data?.length ? <div className="feedback-list">{data.map(f => <article className="panel" key={f.id}><p className="stars">{'★'.repeat(f.rating)}</p><h3>{f.user.name}</h3><p className="prose">{f.message}</p>{f.response && <div className="feedback-response"><strong>Explore Lanka replied</strong><p>{f.response}</p></div>}{role === 'MARKETING_MANAGER' && <><form className="form-stack mt-5" onSubmit={e => submit(e, f.id)}><label>Response<textarea required name="response" maxLength={2000} defaultValue={f.response || ''}/></label><div className="flex gap-4"><button disabled={busy} className="btn btn-small">Save response</button><button type="button" className="text-link danger" onClick={() => setRemove(f.id)}>Delete feedback</button></div></form></>}</article>)}</div> : <Empty text="No feedback yet."/>}{remove && <Modal title="Delete this feedback?" onClose={() => setRemove(null)}><p className="prose mb-4">The review and its response will be permanently removed.</p><button className="btn btn-danger" disabled={busy} onClick={destroy}>Delete feedback</button></Modal>}</>;
}
