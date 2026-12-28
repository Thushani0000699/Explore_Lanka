import { useEffect } from 'react';
import Payment from './pages/Payment';
import { Routes, Route, Link, useLocation } from 'react-router-dom';
import Layout from './components/Layout';
import Home from './pages/Home';
import { Catalog, Packages, PackageDetail } from './pages/Catalog';
import Auth from './pages/Auth';
import Dashboard, { Overview, Profile, Notifications } from './pages/Dashboard';
import Manage from './pages/Manage';
import { Bookings, Customize } from './pages/Bookings';
import Feedback from './pages/Feedback';
export default function App() { const { pathname } = useLocation(); useEffect(() => { window.scrollTo(0, 0); }, [pathname]); return <Routes><Route element={<Layout />}><Route index element={<Home />}/><Route path="packages" element={<Packages />}/><Route path="packages/:id" element={<PackageDetail />}/>{['destinations', 'offers', 'events', 'transport', 'activities'].map(type => <Route key={type} path={type} element={<Catalog type={type}/>}/>)}<Route path="login" element={<Auth />}/><Route path="register" element={<Auth register/>}/><Route path="dashboard" element={<Dashboard />}><Route index element={<Overview />}/><Route path="profile" element={<Profile />}/><Route path="notifications" element={<Notifications />}/><Route path="bookings" element={<Bookings />}/><Route path="customize" element={<Customize />}/><Route path="payment/:bookingId" element={<Payment />}/><Route path="feedback" element={<Feedback />}/><Route path="manage/:resource" element={<Manage />}/></Route><Route path="*" element={<div className="container page text-center"><p className="eyebrow">A LITTLE OFF THE BEATEN PATH</p><h1>This page has wandered off.</h1><Link to="/" className="btn mt-8">Back to the island</Link></div>}/></Route></Routes>; }
