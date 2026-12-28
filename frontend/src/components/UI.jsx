import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowUpRight, MapPin, Clock, ArrowRight, Mountain, AlertCircle } from 'lucide-react';
import { api, errorMessage } from '../lib/api';
import { money } from '../lib/travel';
export function useData(url) {
    const [data, setData] = useState(null), [error, setError] = useState(''), [loading, setLoading] = useState(true), [version, setVersion] = useState(0);
    useEffect(() => {
        let live = true;
        setLoading(true);
        setData(null);
        setError('');
        api.get(url).then(r => {
            if (live)
                setData(r.data);
        }).catch(e => {
            if (live)
                setError(errorMessage(e));
        }).finally(() => {
            if (live)
                setLoading(false);
        });
        return () => { live = false; };
    }, [url, version]);
    return { data, error, loading, reload: () => setVersion(v => v + 1) };
}
export function Brand() { return <Link to="/" className="brand"><span className="brand-icon"><Mountain size={23}/></span><span>explore<span className="brand-light">lanka</span><small>THE ISLAND IS CALLING</small></span></Link>; }
export function ErrorBox({ message }) { return message ? <div className="error" role="alert"><AlertCircle size={18}/>{message}</div> : null; }
export function Loading() { return <div className="loading" role="status"><span className="spinner"/> Finding your next adventure…</div>; }
export function Empty({ text = 'There’s nothing here yet.' }) { return <div className="empty"><Mountain size={32}/><h3>{text}</h3><p>A new adventure is just around the corner.</p></div>; }
export function SectionTitle({ eyebrow, title, to, label = 'Explore all' }) { return <div className="section-heading"><div><p className="eyebrow">{eyebrow}</p><h2>{title}</h2></div>{to && <Link className="text-link" to={to}>{label}<ArrowUpRight size={18}/></Link>}</div>; }
export function TravelImage({ src, alt, ...props }) { const [failed, setFailed] = useState(false); useEffect(() => setFailed(false), [src]); return failed || !src ? <div className={`image-fallback ${props.className || ''}`} role="img" aria-label={alt}><Mountain size={40}/><span>{alt}</span></div> : <img src={src} alt={alt} loading="lazy" onError={() => setFailed(true)} {...props}/>; }
export function PackageCard({ item }) { return <article className="package-card"><Link to={`/packages/${item.packageId}`} className="card-image"><TravelImage src={item.imageUrl || item.destination?.imageUrl} alt={item.packageName}/><span className="image-tag">{item.destination?.category}</span><span className="round-arrow"><ArrowUpRight size={19}/></span></Link><div className="card-body"><div className="muted flex items-center gap-1 text-xs"><MapPin size={13}/>{item.destination?.name} · Sri Lanka</div><Link to={`/packages/${item.packageId}`}><h3>{item.packageName}</h3></Link><p className="card-description">{item.description}</p><div className="card-bottom"><span><strong>{money(item.price)}</strong><small> / person</small></span><span className="duration"><Clock size={13}/>{item.duration} days</span></div></div></article>; }
export function DestinationCard({ item }) { return <Link className="destination-card" to={`/packages?q=${encodeURIComponent(item.name)}`}><TravelImage src={item.imageUrl} alt={item.name}/><div className="destination-overlay"><span>{item.category}</span><h3>{item.name}</h3><p><MapPin size={13}/>{item.location}</p></div><ArrowUpRight className="destination-arrow" size={22}/></Link>; }
export function PageIntro({ eyebrow, title, description }) { return <div className="page-intro"><p className="eyebrow">{eyebrow}</p><h1>{title}</h1><p>{description}</p></div>; }
export function Callout() { return <section className="callout"><div><p className="eyebrow">YOUR JOURNEY, YOUR WAY</p><h2>A little island.<br />Endless possibilities.</h2><p>Tell us what you love. We’ll help make it a journey to remember.</p></div><Link to="/dashboard/customize" className="btn btn-white">Plan my trip <ArrowRight size={18}/></Link></section>; }
