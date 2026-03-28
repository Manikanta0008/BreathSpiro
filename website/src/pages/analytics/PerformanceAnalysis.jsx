import React, { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function PerformanceAnalysis() {
    const [session, setSession] = useState(null);
    const navigate = useNavigate();
    const location = useLocation();

    useEffect(() => {
        // Check if session data was passed in route state
        if (location.state && location.state.session) {
            setSession(location.state.session);
            return;
        }

        // Otherwise fetch the latest session from API
        const storedUser = localStorage.getItem('user');
        if (!storedUser) return navigate('/login');
        const parsedUser = JSON.parse(storedUser);

        fetch(`${API_BASE}/api/sessions/`)
            .then(res => res.json())
            .then(data => {
                if (data && data.sessions) {
                    const userSessions = data.sessions
                        .filter(s => s.username === parsedUser.username)
                        .sort((a, b) => new Date(b.created_at) - new Date(a.created_at));
                    if (userSessions.length > 0) {
                        setSession(userSessions[0]);
                    }
                }
            })
            .catch(err => console.error(err));
    }, [location.state, navigate]);

    if (!session) return null;

    // Replicating Android Java Performance Analysis Logic
    const cycles = session.completed_cycles;
    const totalCycles = session.total_cycles;
    const durationSec = session.session_duration_sec;

    const completionRate = totalCycles > 0 ? Math.round((cycles * 100) / totalCycles) : 0;

    // Expected duration: ~16 seconds per cycle (4 in, 4 hold, 6 ex, 2 hold)
    // Adjusted Android expectation logic
    const expectedDuration = cycles * 16;
    let durationScore = 0;
    if (expectedDuration > 0 && durationSec > 0) {
        const ratio = durationSec / expectedDuration;
        if (ratio >= 0.9 && ratio <= 1.2) durationScore = 95;
        else if (ratio >= 0.7 && ratio <= 1.5) durationScore = 80;
        else if (ratio >= 0.5) durationScore = 65;
        else durationScore = 40;
    }

    // Calculate 5 Core Metrics
    const mInspiratory = Math.min(100, completionRate + 5);
    const mExpiratory = Math.max(0, Math.min(100, durationScore > 0 ? durationScore : completionRate - 10));
    const mHolding = Math.min(100, completionRate + 10);
    const mRhythm = Math.max(0, Math.min(100, Math.round((completionRate + (durationScore > 0 ? durationScore : completionRate)) / 2)));
    const mVolume = Math.min(100, completionRate); // Proxy for breaths since we don't track raw volume yet

    // Dynamic Recommendation
    let recommendation = "";
    if (completionRate >= 90) {
        recommendation = `Excellent session! You completed ${cycles}/${totalCycles} cycles with great consistency. Keep up the amazing work!`;
    } else if (completionRate >= 70) {
        recommendation = `Good effort! You completed ${cycles}/${totalCycles} cycles. Try to complete all cycles next time for maximum benefit.`;
    } else if (completionRate >= 50) {
        recommendation = `You completed ${cycles}/${totalCycles} cycles. Focus on maintaining a steady rhythm and try to push through more cycles gradually.`;
    } else {
        recommendation = `You completed ${cycles}/${totalCycles} cycles. Start with shorter sessions and gradually build up. Focus on slow, controlled breathing.`;
    }

    const MetricRow = ({ title, score, color, bg }) => (
        <div className="bg-slate-900/40 border border-white/5 rounded-2xl p-5 mb-4">
            <div className="flex justify-between items-end mb-3">
                <div>
                    <h4 className="font-semibold text-white">{title}</h4>
                    <p className="text-xs text-slate-400 mt-0.5">
                        {score >= 90 ? 'Excellent' : score >= 75 ? 'Good' : score >= 60 ? 'Fair' : 'Needs improvement'}
                    </p>
                </div>
                <div className={`text-2xl font-black ${color}`}>{score}%</div>
            </div>
            <div className="h-2 w-full bg-slate-800 rounded-full overflow-hidden">
                <div className={`h-full ${bg} rounded-full`} style={{ width: `${score}%` }}></div>
            </div>
        </div>
    );

    return (
        <div className="relative min-h-screen text-slate-100 font-sans pb-12">
            <SparkleBackground />

            <div className="pt-24 px-4 sm:px-6 lg:px-8 max-w-4xl mx-auto relative z-10">
                <div className="flex justify-between items-center mb-8">
                    <div>
                        <h1 className="text-3xl font-bold text-white mb-2">Performance Analysis</h1>
                        <p className="text-slate-400 text-sm">Detailed clinical breakdown of your training session.</p>
                    </div>
                    <button onClick={() => navigate('/analytics/history')} className="px-5 py-2.5 rounded-xl bg-white/10 hover:bg-white/20 text-white text-sm font-medium transition-colors border border-white/20">
                        View History
                    </button>
                </div>

                <div className="bg-gradient-to-r from-blue-900/40 to-indigo-900/40 border border-blue-500/20 backdrop-blur-xl rounded-3xl p-8 mb-8 shadow-2xl">
                    <h3 className="text-lg font-bold text-white mb-3">Clinical Recommendation</h3>
                    <p className="text-blue-200 leading-relaxed">{recommendation}</p>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <div className="space-y-2">
                        <h3 className="text-lg font-bold text-white mb-4 px-2">Core Metrics</h3>
                        <MetricRow title="Inspiratory Strength" score={mInspiratory} color="text-emerald-400" bg="bg-emerald-500" />
                        <MetricRow title="Expiratory Control" score={mExpiratory} color="text-blue-400" bg="bg-blue-500" />
                        <MetricRow title="Breath Holding" score={mHolding} color="text-purple-400" bg="bg-purple-500" />
                        <MetricRow title="Rhythm Consistency" score={mRhythm} color="text-amber-400" bg="bg-amber-500" />
                        <MetricRow title="Volume Achievement" score={mVolume} color="text-cyan-400" bg="bg-cyan-500" />
                    </div>

                    <div className="space-y-6">
                        <div className="bg-white/5 border border-white/10 rounded-3xl p-8 backdrop-blur-xl h-full flex flex-col justify-center text-center">
                            <div className="w-24 h-24 rounded-full bg-blue-500/20 border border-blue-500/50 flex items-center justify-center mx-auto mb-6">
                                <svg className="w-10 h-10 text-blue-400" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" /></svg>
                            </div>
                            <h3 className="text-2xl font-bold text-white mb-2">Overall Score: {mRhythm}%</h3>
                            <p className="text-slate-400 text-sm">Your rhythm and completion consistency determine your overall score.</p>

                            <div className="mt-8 grid grid-cols-2 gap-4">
                                <div className="bg-slate-900/50 rounded-xl p-4">
                                    <div className="text-xs text-slate-500 font-bold uppercase tracking-wider mb-1">Time Elapsed</div>
                                    <div className="text-xl font-bold text-white">{durationSec} sec</div>
                                </div>
                                <div className="bg-slate-900/50 rounded-xl p-4">
                                    <div className="text-xs text-slate-500 font-bold uppercase tracking-wider mb-1">Cycles</div>
                                    <div className="text-xl font-bold text-white">{cycles}</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}
