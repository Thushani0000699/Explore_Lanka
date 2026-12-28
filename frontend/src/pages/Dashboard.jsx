import { useState } from 'react';
import { Navigate, NavLink, Outlet, Link, useLocation } from 'react-router-dom';
import { LayoutDashboard, UserRound, Map, Package, CalendarCheck, SlidersHorizontal, Tag, CalendarDays, MessageSquare, Truck, Route, Compass, Bell, ArrowUpRight } from 'lucide-react';
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid, LineChart, Line } from 'recharts';
import { useAuth } from '../context/AuthContext';
import { useData, Loading, ErrorBox, Empty } from '../components/UI';
import { roleNames, resources } from '../lib/resources';
import { api, errorMessage } from '../lib/api';
import { money } from '../lib/travel';
const icons = { destinations: Map, packages: Package, offers: Tag, vehicles: Truck, schedules: Route, events: CalendarDays, activities: Compass };
export default function Dashboard() {
    const { user, role, loading } = useAuth(), location = useLocation();
    if (loading)
        return <Loading />;
    if (!user)
        return <Navigate to="/login" state={{ from: location.pathname + location.search }} replace/>;
    const tourist = role === 'TOURIST';
    return <div className="dashboard-layout"><aside className="sidebar"><p className="eyebrow">YOUR EXPLORE LANKA</p><div className="sidebar-user"><span>{user.name[0]}</span><div><strong>{user.name}</strong><small>{tourist ? 'Curious traveler' : roleNames[role]}</small></div></div><nav aria-label="Dashboard navigation"><Side to="/dashboard" end icon={LayoutDashboard}>Overview</Side><Side to="/dashboard/profile" icon={UserRound}>My profile</Side>{tourist ? <><Side to="/destinations" icon={Map}>Destinations</Side><Side to="/packages" icon={Package}>Experiences</Side><Side to="/dashboard/bookings" icon={CalendarCheck}>My bookings</Side><Side to="/dashboard/customize" icon={SlidersHorizontal}>Customize a trip</Side><Side to="/offers" icon={Tag}>Offers</Side><Side to="/events" icon={CalendarDays}>Events</Side></> : <>{Object.entries(resources).filter(([, v]) => v.role === role).map(([key, v]) => <Side key={key} to={`/dashboard/manage/${key}`} icon={icons[key]}>{v.title}</Side>)}{role === 'BOOKING_MANAGER' && <><Side to="/dashboard/bookings" icon={CalendarCheck}>Bookings</Side><Side to="/dashboard/customize" icon={SlidersHorizontal}>New booking</Side></>}</>}{['TOURIST', 'MARKETING_MANAGER'].includes(role) && <Side to="/dashboard/feedback" icon={MessageSquare}>Feedback</Side>}<Side to="/dashboard/notifications" icon={Bell}>Notifications</Side></nav><div className="sidebar-callout"><Compass /><h4>Need a little inspiration?</h4><Link to="/packages">Find your next escape <ArrowUpRight size={15}/></Link></div></aside><div className="dashboard-content"><Outlet /></div></div>;
}
function Side({ to, icon: Icon, children, end }) { return <NavLink to={to} end={end}><Icon size={18}/>{children}</NavLink>; }
export function Overview() { const { user, role } = useAuth(); const { data, error, loading } = useData('/dashboard'); return <><div className="dashboard-heading"><p className="eyebrow">{roleNames[role]}</p><h1>Hello, {user.name.split(' ')[0]}<span className="sun-dot">.</span></h1><p>Here’s what’s happening with your journeys today.</p></div><ErrorBox message={error}/>{loading ? <Loading /> : data && <><div className="stat-grid">{Object.entries(data.cards).map(([label, value], i) => <div className="stat-card" key={label}><span className="stat-icon">{i === 0 ? <Compass /> : i === 1 ? <CalendarDays /> : <Map />}</span><p>{label}</p><h2>{value}</h2></div>)}</div>{data.months.length > 0 && <><div className="chart-grid"><div className="panel"><h3>Booking activity</h3><p className="muted">Bookings by travel month · last six months</p><div className="chart"><ResponsiveContainer width="100%" height="100%"><BarChart data={data.months}><CartesianGrid vertical={false} stroke="#edf0ed"/><XAxis dataKey="month" tick={{ fontSize: 11 }}/><YAxis allowDecimals={false} width={35}/><Tooltip /><Bar dataKey="bookings" fill="#176777" radius={[5, 5, 0, 0]}/></BarChart></ResponsiveContainer></div></div><div className="panel"><h3>{role === 'TOURIST' ? 'Confirmed trip value' : 'Revenue overview'}</h3><p className="muted">Approved and completed booking value · LKR</p><div className="chart"><ResponsiveContainer width="100%" height="100%"><LineChart data={data.months}><CartesianGrid vertical={false} stroke="#edf0ed"/><XAxis dataKey="month" tick={{ fontSize: 11 }}/><YAxis width={60} tick={{ fontSize: 11 }}/><Tooltip formatter={v => money(v)}/><Line dataKey="revenue" stroke="#ed8b5c" strokeWidth={3}/></LineChart></ResponsiveContainer></div></div></div><div className="panel mt-6"><h3>Popular destinations</h3><p className="muted">Bookings excluding cancelled and rejected requests</p><div className="chart"><ResponsiveContainer width="100%" height="100%"><BarChart data={data.popular}><XAxis dataKey="name" tick={{ fontSize: 11 }}/><YAxis allowDecimals={false}/><Tooltip /><Bar dataKey="bookings" fill="#9ab5a3" radius={[5, 5, 0, 0]}/></BarChart></ResponsiveContainer></div></div></>}{role === 'TOURIST' && <div className="dashboard-promo"><div><p className="eyebrow">YOUR NEXT STORY IS WAITING</p><h2>Where to next?</h2><p>Let’s turn that someday into a getaway.</p></div><Link to="/packages" className="btn btn-white">Explore experiences <ArrowUpRight size={18}/></Link></div>}</>}</>; }
export function Profile() {
    const { user, setUser } = useAuth();
    const [error, setError] = useState(''), [success, setSuccess] = useState(''), [busy, setBusy] = useState(false);
    async function save(e) {
        e.preventDefault();
        setError('');
        setSuccess('');
        setBusy(true);
        try {
            const { data } = await api.put('/me', Object.fromEntries(new FormData(e.currentTarget)));
            setUser(data);
            setSuccess('Your profile has been updated.');
        }
        catch (e) {
            setError(errorMessage(e));
        }
        finally {
            setBusy(false);
        }
    }
    return <><h1>My profile</h1><p className="muted mb-8">A little about the person behind the adventure.</p><form onSubmit={save} className="panel form-stack max-w-xl"><ErrorBox message={error}/>{success && <p className="success" role="status">{success}</p>}<label>Full name<input name="name" defaultValue={user.name} required maxLength={150}/></label><label>Email address<input value={user.email} disabled/></label><label>Account role<input value={roleNames[user.roles[0].name]} disabled/></label><button className="btn" disabled={busy}>{busy ? 'Saving…' : 'Save changes'}</button></form></>;
}
export function Notifications() {
    const { data, error, loading, reload } = useData('/notifications');
    const [actionError, setActionError] = useState('');
    async function read(id) {
        try {
            await api.patch(`/notifications/${id}/read`);
            reload();
        }
        catch (e) {
            setActionError(errorMessage(e));
        }
    }
    return <><h1>Notifications</h1><p className="muted mb-8">The latest updates for your journey.</p><ErrorBox message={error || actionError}/>{loading ? <Loading /> : data?.length ? <div className="notification-list">{data.map(n => <article key={n.id} className={`panel notification ${n.read ? 'read' : ''}`}><Bell size={20}/><div><p>{n.message}</p><small>{new Date(n.createdAt).toLocaleString()}</small></div>{!n.read && <button className="text-link" onClick={() => read(n.id)}>Mark as read</button>}</article>)}</div> : <Empty text="You’re all caught up."/>}</>;
}
