import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import SparkleBackground from '../components/SparkleBackground';
import { API_BASE } from '../api';

export default function Dashboard() {
    const [user, setUser] = useState(null);
    const [liveProfile, setLiveProfile] = useState(null);
    const [sessions, setSessions] = useState([]);
    const navigate = useNavigate();

    useEffect(() => {
        const storedUser = localStorage.getItem('user');
        if (!storedUser) {
            navigate('/login');
            return;
        }
        const parsedUser = JSON.parse(storedUser);
        setUser(parsedUser);
        setLiveProfile(parsedUser); // fallback to stored data

        // Fetch latest synced clinical profile from Django
        fetch(`${API_BASE}/api/user-count/`)
            .then(res => res.json())
            .then(data => {
                if (data && data.users) {
                    // Find the latest record matching this username
                    const latestMatches = data.users.filter(u => u.username === parsedUser.username);
                    if (latestMatches.length > 0) {
                        const profile = latestMatches[latestMatches.length - 1];
                        setLiveProfile(profile);

                        // NEW USER CHECK: If they haven't set their condition yet, they need onboarding
                        if (!profile.condition || profile.condition === '') {
                            console.log("Incomplete profile detected. Redirecting to 8-step onboarding.");
                            navigate('/basic-profile');
                        }
                    } else {
                        // Truly new user, no DB record yet
                        navigate('/basic-profile');
                    }
                }
            })
            .catch(err => console.error("Error fetching live profile:", err));

        // Fetch user's training sessions
        fetch(`${API_BASE}/api/sessions/`)
            .then(res => res.json())
            .then(data => {
                if (data && data.sessions) {
                    const userSessions = data.sessions.filter(s => s.username === parsedUser.username);
                    setSessions(userSessions);
                }
            })
            .catch(err => console.error("Error fetching sessions:", err));
    }, [navigate]);

    const handleSignOut = () => {
        localStorage.removeItem('user');
        navigate('/');
    };

    if (!user || !liveProfile) return null;

    const totalCycles = sessions.reduce((sum, s) => sum + s.completed_cycles, 0);

    return (
        <div className="relative min-h-screen text-slate-100 font-sans pb-12">
            <SparkleBackground />

            <nav className="fixed w-full z-50 top-0 bg-slate-900/80 backdrop-blur-md border-b border-white/10">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                    <div className="flex justify-between items-center h-16">
                        <Link to="/" className="flex items-center gap-2">
                            <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-teal-400 to-emerald-500 flex items-center justify-center">
                                <svg className="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
                                </svg>
                            </div>
                            <span className="text-xl font-bold tracking-tight text-white drop-shadow-sm">BreathSpiro Panel</span>
                        </Link>

                        <div className="flex items-center gap-4">
                            <span className="text-sm text-slate-300">@{liveProfile.username}</span>
                            <button onClick={handleSignOut} className="text-sm font-medium text-teal-400 hover:text-teal-300 transition-colors">
                                Sign out
                            </button>
                        </div>
                    </div>
                </div>
            </nav>

            <main className="pt-24 px-4 sm:px-6 lg:px-8 max-w-7xl mx-auto">
                <div className="mb-8 flex justify-between items-end">
                    <div>
                        <h1 className="text-3xl font-bold text-white mb-2">Patient Dashboard</h1>
                        <p className="text-slate-400">Welcome back, {liveProfile.name || liveProfile.username}. Comprehensive overview of your synchronized pulmonary data.</p>
                    </div>
                    <div className="hidden sm:flex items-center gap-4">
                        <Link to="/basic-profile" className="px-4 py-1.5 rounded-full bg-white/10 hover:bg-white/20 text-white text-sm font-medium transition-colors border border-white/20">
                            Edit Profile
                        </Link>
                        <Link to="/profile-settings" className="text-xs text-slate-500 hover:text-teal-400 font-medium transition-colors">
                            Fast Edit
                        </Link>
                        <div className="flex items-center gap-2 px-3 py-1.5 rounded-full bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-sm">
                            <span className="relative flex h-2.5 w-2.5">
                                <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
                                <span className="relative inline-flex rounded-full h-2.5 w-2.5 bg-emerald-500"></span>
                            </span>
                            Live Sync Active
                        </div>
                    </div>
                </div>

                {/* Primary Health Metrics Grid */}
                <h2 className="text-xl font-semibold text-white mb-4">Core Vitals</h2>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-10">

                    <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-2xl p-5">
                        <div className="text-xs font-medium text-slate-400 uppercase tracking-wider mb-1">SpO2 Level</div>
                        <div className="text-3xl font-bold text-blue-400">{liveProfile.spo2_level ? `${liveProfile.spo2_level}%` : '--'}</div>
                        <div className="mt-2 text-xs text-slate-500 flex items-center gap-1">Oxygen Saturation</div>
                    </div>

                    <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-2xl p-5">
                        <div className="text-xs font-medium text-slate-400 uppercase tracking-wider mb-1">Resp. Rate</div>
                        <div className="text-3xl font-bold text-cyan-400">{liveProfile.respiratory_rate ? `${liveProfile.respiratory_rate}` : '--'}</div>
                        <div className="mt-2 text-xs text-slate-500 flex items-center gap-1">Breaths / min</div>
                    </div>

                    <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-2xl p-5">
                        <div className="text-xs font-medium text-slate-400 uppercase tracking-wider mb-1">Dyspnea (mMRC)</div>
                        <div className="text-3xl font-bold text-purple-400">{liveProfile.dyspnea_score != null ? `Gr. ${liveProfile.dyspnea_score}` : '--'}</div>
                        <div className="mt-1 text-xs text-slate-400 truncate" title={liveProfile.dyspnea_description}>{liveProfile.dyspnea_description || 'No score'}</div>
                    </div>

                    <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-2xl p-5">
                        <div className="text-xs font-medium text-slate-400 uppercase tracking-wider mb-1">Training Sessions</div>
                        <div className="text-3xl font-bold text-emerald-400">{sessions.length}</div>
                        <div className="mt-2 text-xs text-slate-500 flex items-center gap-1">{totalCycles} total cycles</div>
                    </div>

                </div>

                {/* Detailed Clinical Profile Grid */}
                <h2 className="text-xl font-semibold text-white mb-4">Detailed Clinical Profile</h2>
                <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-10">

                    {/* Basic Info */}
                    <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-2xl p-6">
                        <div className="flex items-center gap-3 mb-4 border-b border-white/10 pb-3">
                            <div className="w-8 h-8 rounded-lg bg-teal-500/20 flex items-center justify-center text-teal-400">
                                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" /></svg>
                            </div>
                            <h3 className="text-lg font-semibold text-white">Demographics</h3>
                        </div>
                        <div className="space-y-3 text-sm">
                            <div className="flex justify-between"><span className="text-slate-400">Condition</span> <span className="text-white font-medium">{liveProfile.condition || '--'}</span></div>
                            <div className="flex justify-between"><span className="text-slate-400">Age / Gender</span> <span className="text-white font-medium">{liveProfile.age || '--'} / {liveProfile.gender || '--'}</span></div>
                            <div className="flex justify-between"><span className="text-slate-400">Height / Weight</span> <span className="text-white font-medium">{liveProfile.height ? `${liveProfile.height} cm` : '--'} / {liveProfile.weight ? `${liveProfile.weight} kg` : '--'}</span></div>
                        </div>
                    </div>

                    {/* Smoking & Baseline */}
                    <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-2xl p-6">
                        <div className="flex items-center gap-3 mb-4 border-b border-white/10 pb-3">
                            <div className="w-8 h-8 rounded-lg bg-orange-500/20 flex items-center justify-center text-orange-400">
                                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M17.657 18.657A8 8 0 016.343 7.343S7 9 9 10c0-2 .5-5 2.986-7C14 5 16.09 5.777 17.656 7.343A7.975 7.975 0 0120 13a7.975 7.975 0 01-2.343 5.657z" /><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9.879 16.121A3 3 0 1012.015 11L11 14H9c0 .768.293 1.536.879 2.121z" /></svg>
                            </div>
                            <h3 className="text-lg font-semibold text-white">History & Baseline</h3>
                        </div>
                        <div className="space-y-3 text-sm">
                            <div className="flex justify-between"><span className="text-slate-400">Smoking Status</span> <span className="text-white font-medium">{liveProfile.smoking_status || '--'}</span></div>
                            <div className="flex justify-between"><span className="text-slate-400">Pack Years</span> <span className="text-white font-medium">{liveProfile.pack_years !== null ? liveProfile.pack_years : '--'}</span></div>
                            <div className="flex justify-between"><span className="text-slate-400">Baseline Hold</span> <span className="text-emerald-400 font-bold">{liveProfile.baseline_hold_time_sec ? `${liveProfile.baseline_hold_time_sec} sec` : '--'}</span></div>
                        </div>
                    </div>

                    {/* Muscle Strength */}
                    <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-2xl p-6">
                        <div className="flex items-center gap-3 mb-4 border-b border-white/10 pb-3">
                            <div className="w-8 h-8 rounded-lg bg-pink-500/20 flex items-center justify-center text-pink-400">
                                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" /></svg>
                            </div>
                            <h3 className="text-lg font-semibold text-white">Muscle Strength</h3>
                        </div>
                        <div className="space-y-3 text-sm">
                            <div className="flex justify-between"><span className="text-slate-400">Strength Level</span> <span className="text-white font-medium uppercase">{liveProfile.muscle_strength_level || '--'}</span></div>
                            <div className="flex justify-between"><span className="text-slate-400">MIP Value</span> <span className="text-white font-medium">{liveProfile.mip_value ? `${liveProfile.mip_value} cmH2O` : '--'}</span></div>
                            <div className="flex justify-between"><span className="text-slate-400">MEP Value</span> <span className="text-white font-medium">{liveProfile.mep_value ? `${liveProfile.mep_value} cmH2O` : '--'}</span></div>
                        </div>
                    </div>

                </div>

                {/* Quick Actions */}
                <h2 className="text-xl font-semibold text-white mb-4 mt-8">Training & Therapy</h2>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-10">
                    {/* Training Card */}
                    <div className="bg-gradient-to-br from-emerald-900/40 to-teal-900/40 border border-emerald-500/20 backdrop-blur-xl rounded-2xl p-8 flex flex-col justify-between shadow-[0_0_30px_rgba(16,185,129,0.1)]">
                        <div>
                            <h3 className="text-2xl font-bold text-white mb-2">Start Training</h3>
                            <p className="text-teal-200/70 text-sm mb-6">Improve your lung capacity and stamina with our interactive guided breathing exercise.</p>
                        </div>
                        <div className="flex gap-3 mt-auto">
                            <Link to="/settings" className="flex items-center justify-center px-5 py-3.5 rounded-xl bg-white/5 border border-white/10 text-emerald-400 hover:bg-white/10 transition-all" title="Training Settings">
                                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" /><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
                            </Link>
                            <Link to="/training/start" className="flex-1 text-center px-6 py-3.5 rounded-xl font-bold bg-gradient-to-r from-emerald-500 to-teal-500 text-white hover:shadow-[0_0_20px_rgba(16,185,129,0.4)] hover:-translate-y-1 transition-all">
                                Begin Session
                            </Link>
                        </div>
                    </div>

                    {/* History Card */}
                    <div className="bg-gradient-to-br from-blue-900/40 to-indigo-900/40 border border-blue-500/20 backdrop-blur-xl rounded-2xl p-8 flex flex-col justify-between shadow-[0_0_30px_rgba(59,130,246,0.1)]">
                        <div>
                            <h3 className="text-2xl font-bold text-white mb-2">History & Analytics</h3>
                            <p className="text-blue-200/70 text-sm mb-6">Review your past sessions, track your performance, and monitor your long-term respiratory progress.</p>
                        </div>
                        <div className="flex flex-col gap-3 mt-auto">
                            <Link to="/analytics/progress" className="w-full text-center px-6 py-3.5 rounded-xl font-bold bg-white/10 border border-white/20 text-white hover:bg-white/20 transition-all flex justify-center items-center gap-2">
                                <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" /></svg>
                                Visual Progress
                            </Link>
                            <Link to="/analytics/export" className="w-full text-center px-6 py-3.5 rounded-xl font-bold bg-white/10 border border-white/20 text-emerald-400 hover:bg-white/20 transition-all flex justify-center items-center gap-2">
                                <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" /></svg>
                                Export PDF Report
                            </Link>
                            <Link to="/analytics/history" className="w-full text-center px-6 py-3.5 rounded-xl font-bold bg-gradient-to-r from-blue-500 to-indigo-500 text-white hover:shadow-[0_0_20px_rgba(59,130,246,0.4)] hover:-translate-y-1 transition-all">
                                View History List
                            </Link>
                        </div>
                    </div>
                </div>

            </main>
        </div>
    );
}
