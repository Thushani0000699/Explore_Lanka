import { useState } from 'react';
import { Link, useNavigate, useLocation, Navigate } from 'react-router-dom';
import { ArrowRight, ShieldCheck } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { ErrorBox } from '../components/UI';
import { errorMessage } from '../lib/api';
export default function Auth({ register = false }) {
    const { user, signIn } = useAuth(), navigate = useNavigate(), location = useLocation();
    const [error, setError] = useState(''), [busy, setBusy] = useState(false);
    if (user)
        return <Navigate to="/dashboard" replace/>;
    async function submit(e) {
        e.preventDefault();
        setError('');
        setBusy(true);
        try {
            await signIn(Object.fromEntries(new FormData(e.currentTarget)), register);
            navigate(location.state?.from || '/dashboard', { replace: true });
        }
        catch (e) {
            setError(errorMessage(e));
        }
        finally {
            setBusy(false);
        }
    }
    return <div className="auth-page"><div className="auth-story"><p className="eyebrow">THE ISLAND IS CALLING</p><h1>Your next story<br />starts here.</h1><p>One account. A world of Sri Lankan experiences.</p><span><ShieldCheck size={20}/> Thoughtfully planned. Personally yours.</span></div><div className="auth-form"><p className="eyebrow">AYUBOWAN</p><h2>{register ? 'Let’s begin your journey.' : 'Welcome back, explorer.'}</h2><p className="muted">{register ? 'Create your account and start making memories.' : 'Sign in to pick up where you left off.'}</p><form onSubmit={submit} className="form-stack"><ErrorBox message={error}/>{register && <label>Full name<input name="name" required maxLength={150} autoComplete="name" placeholder="Your full name"/></label>}<label>Email address<input name="email" type="email" required autoComplete="email" placeholder="you@example.com"/></label><label>Password<input name="password" type="password" required minLength={register ? 10 : 1} maxLength={72} autoComplete={register ? 'new-password' : 'current-password'} placeholder="Your password"/>{register && <small>At least 10 characters, including uppercase, lowercase, and a number.</small>}</label><button className="btn" disabled={busy}>{busy ? 'Please wait…' : register ? 'Create my account' : 'Sign in'}<ArrowRight size={17}/></button></form><p className="auth-switch">{register ? 'Already have an account?' : 'New around here?'} <Link to={register ? '/login' : '/register'}>{register ? 'Sign in' : 'Create an account'}</Link></p></div></div>;
}
