import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function RecentSessions() {
    const [sessions, setSessions] = useState([]);
    const navigate = useNavigate();

    useEffect(() => {
        const storedUser = localStorage.getItem('user');
        if (!storedUser) {
            navigate('/login');
            return;
        }
        const parsedUser = JSON.parse(storedUser);

        fetch(`${API_BASE}/api/sessions/`)
            .then(res => res.json())
            .then(data => {
                if (data && data.sessions) {
                    const userSessions = data.sessions
                        .filter(s => s.username === parsedUser.username)
                        .sort((a, b) => new Date(b.created_at) - new Date(a.created_at)); // Newest first
                    setSessions(userSessions);
                }
            })
            .catch(err => console.error(err));
    }, [navigate]);

    const formatTime = (secs) => {
        const mins = Math.floor(secs / 60);
        const s = secs % 60;
        return `${mins}:${s.toString().padStart(2, '0')}`;
    };

    const formatDate = (dateString) => {
        const d = new Date(dateString);
        return d.toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric', hour: '2-digit', minute: '2-digit' });
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans pb-12">
            <SparkleBackground />

            <div className="pt-24 px-4 sm:px-6 lg:px-8 max-w-5xl mx-auto relative z-10">
                <div className="flex justify-between items-center mb-8 border-b border-white/10 pb-6">
                    <div>
                        <h1 className="text-3xl font-bold text-white mb-2">Training History</h1>
                        <p className="text-slate-400 text-sm">Review your past breathing sessions.</p>
                    </div>
                    <button onClick={() => navigate('/dashboard')} className="px-4 py-2 rounded-lg bg-white/10 hover:bg-white/20 text-white text-sm font-medium transition-colors border border-white/20">
                        Back to Dashboard
                    </button>
                </div>

                <div className="space-y-4">
                    {sessions.length === 0 ? (
                        <div className="text-center p-12 bg-white/5 border border-white/10 rounded-2xl backdrop-blur-md">
                            <div className="w-16 h-16 bg-slate-800 rounded-full flex items-center justify-center mx-auto mb-4 text-slate-500">
                                <svg className="w-8 h-8" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
                            </div>
                            <h3 className="text-lg font-medium text-white">No Sessions Yet</h3>
                            <p className="text-slate-400 mt-2">Complete a breathing training session to see your history here.</p>
                        </div>
                    ) : (
                        sessions.map((session, i) => (
                            <div key={session.id || i} className="group bg-white/5 hover:bg-white/10 border border-white/10 rounded-2xl p-5 flex items-center justify-between transition-all backdrop-blur-md">
                                <div className="flex items-center gap-5">
                                    <div className="w-12 h-12 rounded-xl bg-blue-500/20 text-blue-400 flex items-center justify-center font-bold text-lg border border-blue-500/30">
                                        {session.completed_cycles}
                                    </div>
                                    <div>
                                        <h4 className="font-semibold text-white">Completed {session.completed_cycles} of {session.total_cycles} cycles</h4>
                                        <p className="text-xs text-slate-400 mt-1">{formatDate(session.created_at)}</p>
                                    </div>
                                </div>
                                <div className="flex items-center gap-6">
                                    <div className="text-right">
                                        <div className="text-sm font-medium text-slate-300">{formatTime(session.session_duration_sec)}</div>
                                        <div className="text-xs text-slate-500 uppercase tracking-widest mt-0.5">Duration</div>
                                    </div>
                                    <button onClick={() => navigate('/analytics/performance', { state: { session } })} className="px-4 py-2 rounded-lg bg-gradient-to-r from-blue-500 to-indigo-500 text-white text-sm font-medium opacity-0 group-hover:opacity-100 transition-opacity shadow-lg">
                                        View Details
                                    </button>
                                </div>
                            </div>
                        ))
                    )}
                </div>
            </div>
        </div>
    );
}
