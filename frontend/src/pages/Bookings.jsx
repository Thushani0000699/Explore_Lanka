import { useState } from 'react';
import { Link, useSearchParams, useNavigate, Navigate } from 'react-router-dom';
import { ArrowRight, Plus, Check, X, Pencil, Trash2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useData, ErrorBox, Empty, Loading } from '../components/UI';
import { api, errorMessage } from '../lib/api';
import { money, today } from '../lib/travel';
import { Modal } from './Manage';
export function Bookings() {
    const { role } = useAuth();
    const manager = role === 'BOOKING_MANAGER';
    const { data, error, loading, reload } = useData('/bookings');
    const [actionError, setActionError] = useState(''), [action, setAction] = useState(null), [busy, setBusy] = useState(false), [filter, setFilter] = useState('');
    if (!['TOURIST', 'BOOKING_MANAGER'].includes(role))
        return <Navigate to="/dashboard"/>;
    async function execute() {
        setBusy(true);
        setActionError('');
        try {
            if (action.status === 'DELETE')
                await api.delete(`/bookings/${action.id}`);
            else
                await api.patch(`/bookings/${action.id}/status`, { status: action.status });
            setAction(null);
            reload();
        }
        catch (e) {
            setActionError(errorMessage(e));
        }
        finally {
            setBusy(false);
        }
    }
    return <><div className="management-heading"><div><p className="eyebrow">YOUR JOURNEYS, ALL IN ONE PLACE</p><h1>{manager ? 'Booking management' : 'My bookings'}</h1></div><Link to="/dashboard/customize" className="btn"><Plus size={18}/> New booking</Link></div><div className="filter-bar"><select aria-label="Filter booking status" value={filter} onChange={e => setFilter(e.target.value)}><option value="">All statuses</option>{['PENDING', 'APPROVED', 'REJECTED', 'COMPLETED', 'CANCELLED'].map(s => <option key={s}>{s}</option>)}</select></div><ErrorBox message={error || (!action && actionError)}/>{loading ? <Loading /> : data?.filter(b => !filter || b.status === filter).length ? <div className="booking-list">{data.filter(b => !filter || b.status === filter).map(b => <article className="panel booking-card" key={b.bookingId}><div className="booking-card-top"><span className="eyebrow">BOOKING #{String(b.bookingId).padStart(4, '0')}</span><span className={`badge status-${b.status.toLowerCase()}`}>{b.status}</span></div><h3>{b.tourPackage.packageName}</h3><p className="muted">{b.bookingDate} · {b.numberOfPeople} {b.numberOfPeople === 1 ? 'traveler' : 'travelers'}{manager ? ` · ${b.tourist.name} (${b.tourist.email})` : ''}</p><strong className="booking-price">{money(b.totalPrice)}</strong>{b.specialRequests && <p className="prose">Requests: {b.specialRequests}</p>}{b.customization && <div className="customization-tags">{Object.entries(b.customization).filter(([k, v]) => k !== 'id' && v).map(([k, v]) => <span key={k}>{k.replace(/([A-Z])/g, ' $1')}: {v}</span>)}</div>}<div className="booking-actions">{b.status === 'PENDING' && <Link className="btn btn-outline btn-small" to={`/dashboard/customize?edit=${b.bookingId}`}><Pencil size={15}/> Customize</Link>}{manager && b.status === 'PENDING' && <><button className="btn btn-small" onClick={() => setAction({ id: b.bookingId, status: 'APPROVED' })}><Check size={15}/> Approve</button><button className="btn btn-outline btn-small" onClick={() => setAction({ id: b.bookingId, status: 'REJECTED' })}>Reject</button></>}{/* Show payment button for approved tourist bookings */}
        {!manager && b.status === 'APPROVED' && (
            <Link
                className="btn btn-small"
                to={`/dashboard/payment/${b.bookingId}`}
            >
                Pay Now
            </Link>
        )}{['PENDING', 'APPROVED'].includes(b.status) && <button className="text-link danger" onClick={() => setAction({ id: b.bookingId, status: 'CANCELLED' })}>Cancel booking</button>}{manager && b.status === 'APPROVED' && b.bookingDate <= today() && <button className="btn btn-small" onClick={() => setAction({ id: b.bookingId, status: 'COMPLETED' })}>Mark completed</button>}{manager && ['CANCELLED', 'REJECTED'].includes(b.status) && <button className="icon-button danger" aria-label="Delete booking" onClick={() => setAction({ id: b.bookingId, status: 'DELETE' })}><Trash2 size={17}/></button>}</div></article>)}</div> : !error && <Empty text="No bookings to show yet."/>}{action && <Modal title={action.status === 'DELETE' ? 'Delete this booking?' : `Set booking to ${action.status.toLowerCase()}?`} onClose={() => { setAction(null); setActionError(''); }}><p className="prose mb-5">{action.status === 'DELETE' ? 'This permanently removes this booking.' : 'The traveler will receive a notification. This change may prevent further customization.'}</p><ErrorBox message={actionError}/><div className="flex gap-3"><button className="btn" disabled={busy} onClick={execute}>{busy ? 'Updating…' : 'Confirm'}</button><button className="btn btn-outline" onClick={() => setAction(null)}>Go back</button></div></Modal>}</>;
}
export function Customize() {
    const { role } = useAuth();
    const [params] = useSearchParams();
    if (!['TOURIST', 'BOOKING_MANAGER'].includes(role))
        return <Navigate to="/dashboard"/>;
    return params.get('edit') ? <EditBooking id={params.get('edit')}/> : <BookingForm key={params.toString()}/>;
}
function EditBooking({ id }) { const { data, error, loading } = useData('/bookings/' + id); return loading ? <Loading /> : error ? <ErrorBox message={error}/> : <BookingForm initial={data}/>; }
function BookingForm({ initial }) {
    const { role } = useAuth(), navigate = useNavigate();
    const [params] = useSearchParams();
    const packages = useData('/packages'), offers = useData('/offers'), activities = useData('/activities');
    const [packageId, setPackageId] = useState(initial?.tourPackage.packageId || params.get('packageId') || ''), [people, setPeople] = useState(initial?.numberOfPeople || 1), [error, setError] = useState(''), [busy, setBusy] = useState(false);
    const p = packages.data?.find(p => String(p.packageId) === String(packageId));
    const discount = Math.max(0, ...(offers.data || []).filter(o => String(o.tourPackage.packageId) === String(packageId) && o.startDate <= today() && o.endDate >= today()).map(o => o.discountPercentage));
    async function submit(e) {
        e.preventDefault();
        setError('');
        setBusy(true);
        const values = Object.fromEntries(new FormData(e.currentTarget));
        const payload = { packageId: Number(packageId), bookingDate: values.bookingDate, numberOfPeople: Number(people), specialRequests: values.specialRequests, touristId: values.touristId ? Number(values.touristId) : null, customization: { hotelPreference: values.hotelPreference, transportPreference: values.transportPreference, activities: values.activities, mealPreference: values.mealPreference } };
        try {
            await api[initial ? 'put' : 'post']('/bookings' + (initial ? '/' + initial.bookingId : ''), payload);
            navigate('/dashboard/bookings');
        }
        catch (e) {
            setError(errorMessage(e));
        }
        finally {
            setBusy(false);
        }
    }
    return <><p className="eyebrow">YOUR JOURNEY, YOUR WAY</p><h1>{initial ? 'Customize your booking' : 'Let’s make it yours.'}</h1><p className="muted mb-8">Choose your experience and add the little details that make it special.</p><ErrorBox message={packages.error || offers.error || activities.error}/><form className="customize-grid" onSubmit={submit}><div className="panel form-stack"><ErrorBox message={error}/>{role === 'BOOKING_MANAGER' && !initial && <TouristSelect />}<h3>01 — The essentials</h3><label>Your experience<select required value={packageId} onChange={e => setPackageId(e.target.value)}><option value="">Choose a package</option>{packages.data?.filter(p => p.availability && p.destination.availability).map(p => <option key={p.packageId} value={p.packageId}>{p.packageName} · {money(p.price)}</option>)}</select></label><div className="form-row"><label>Travel date<input name="bookingDate" type="date" required min={today()} defaultValue={initial?.bookingDate || params.get('date') || today()}/></label><label>Travelers<input type="number" required min={1} max={50} value={people} onChange={e => setPeople(e.target.value)}/></label></div><h3>02 — Your preferences</h3><label>Hotel preference<select name="hotelPreference" defaultValue={initial?.customization?.hotelPreference || 'Boutique hotel'}>{['Boutique hotel', 'Luxury resort', 'Eco lodge', 'Budget-friendly stay', 'No preference'].map(x => <option key={x}>{x}</option>)}</select></label><div className="form-row"><label>Transport<select name="transportPreference" defaultValue={initial?.customization?.transportPreference || 'Private car'}>{['Private car', 'Touring van', 'Scenic train', 'No preference'].map(x => <option key={x}>{x}</option>)}</select></label><label>Meals<select name="mealPreference" defaultValue={initial?.customization?.mealPreference || 'Local cuisine'}>{['Local cuisine', 'Vegetarian', 'Vegan', 'Halal', 'No preference'].map(x => <option key={x}>{x}</option>)}</select></label></div><label>Activities you’d love<textarea name="activities" maxLength={1000} defaultValue={initial?.customization?.activities || ''} placeholder="Tea trails, surfing, temple visits…"/><small>Ideas: {activities.data?.map(a => `${a.name} (${money(a.price)})`).join(' · ') || 'Browse our activities for inspiration.'}</small></label><label>Anything else we should know?<textarea name="specialRequests" maxLength={2000} defaultValue={initial?.specialRequests || ''} placeholder="Accessibility needs, special occasions, or a little wish list…"/></label><button className="btn" disabled={busy || packages.loading}>{busy ? 'Saving your journey…' : initial ? 'Save customization' : 'Request my booking'}<ArrowRight size={17}/></button></div><aside className="booking-summary"><p className="eyebrow">YOUR JOURNEY AT A GLANCE</p><h3>{p?.packageName || 'An adventure awaits'}</h3><p className="muted">{p ? `${p.duration} days · ${p.destination.name}` : 'Choose your experience to get started.'}</p><hr /><div className="summary-line"><span>Travelers</span><strong>{people || 0}</strong></div><div className="summary-line"><span>Per person</span><strong>{money(p?.price)}</strong></div>{discount > 0 && <div className="summary-line"><span>Active offer</span><strong>−{discount}%</strong></div>}<hr /><p className="muted">Package total</p><h2>{money((p?.price || 0) * Number(people) * (1 - discount / 100))}</h2><small>Preferences are requests, subject to availability. Additional activity and accommodation costs will be discussed by the team. No online payment is collected.</small></aside></form></>;
}
function TouristSelect() { const { data, error } = useData('/tourists'); return <label>Tourist account<select name="touristId" required><option value="">Select a traveler</option>{data?.map(u => <option key={u.id} value={u.id}>{u.name} · {u.email}</option>)}</select><ErrorBox message={error}/></label>; }
