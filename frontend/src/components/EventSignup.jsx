import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { api, errorMessage } from '../lib/api';
import { useData, ErrorBox } from './UI';
import { today } from '../lib/travel';
export default function EventSignup({ event }) {
    const { user, role } = useAuth();
    if (!user)
        return <Link className="text-link mt-5" to="/login">Sign in to join this event →</Link>;
    if (role !== 'TOURIST')
        return null;
    return <Signup event={event}/>;
}
function Signup({ event }) {
    const { data, error, reload } = useData('/event-registrations');
    const [busy, setBusy] = useState(false), [actionError, setActionError] = useState('');
    const joined = data?.some(r => r.event.eventId === event.eventId);
    async function toggle() {
        setBusy(true);
        setActionError('');
        try {
            await api[joined ? 'delete' : 'post']('/event-registrations/' + event.eventId);
            reload();
        }
        catch (e) {
            setActionError(errorMessage(e));
        }
        finally {
            setBusy(false);
        }
    }
    return <><ErrorBox message={error || actionError}/>{(joined || (event.availability && event.date >= today())) && <button className="btn btn-small mt-5" disabled={busy || !data} onClick={toggle}>{busy ? 'Updating…' : joined ? 'Cancel event registration' : 'Join this event'}</button>}</>;
}
