import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function Progress() {
    const navigate = useNavigate();
    const [weeklyData, setWeeklyData] = useState([]);
    const [trends, setTrends] = useState({
        currentVolume: 0, pastVolume: 0, volDiff: 0,
        currentDuration: 0, pastDuration: 0, durDiff: 0,
        currentScore: 0, pastScore: 0, scoreDiff: 0
    });

    useEffect(() => {
        const storedUser = localStorage.getItem('user');
        if (!storedUser) return navigate('/login');
        const parsedUser = JSON.parse(storedUser);

        fetch(`${API_BASE}/api/sessions/`)
            .then(res => res.json())
            .then(data => {
                if (data && data.sessions) {
                    const userSessions = data.sessions.filter(s => s.username === parsedUser.username);
                    calculateTrends(userSessions);
                    calculateWeekly(userSessions);
                }
            })
            .catch(err => console.error(err));
    }, [navigate]);

    const calculateTrends = (sessions) => {
        const nowMs = Date.now();
        const thirtyDaysMs = 30 * 24 * 60 * 60 * 1000;

        let currentTotalCycles = 0, currentTotalDuration = 0, currentTotalScore = 0, currentCount = 0;
        let pastTotalCycles = 0, pastTotalDuration = 0, pastTotalScore = 0, pastCount = 0;

        sessions.forEach(session => {
            const timestamp = new Date(session.created_at).getTime();
            const score = session.total_cycles > 0 ? (session.completed_cycles / session.total_cycles) * 100 : 0;

            if (nowMs - timestamp <= thirtyDaysMs) {
                currentTotalCycles += session.total_cycles;
                currentTotalDuration += session.session_duration_sec;
                currentTotalScore += score;
                currentCount++;
            } else if (nowMs - timestamp <= thirtyDaysMs * 2) {
                pastTotalCycles += session.total_cycles;
                pastTotalDuration += session.session_duration_sec;
                pastTotalScore += score;
                pastCount++;
            }
        });

        const currentVolume = currentCount > 0 ? currentTotalCycles / currentCount : 0;
        const pastVolume = pastCount > 0 ? pastTotalCycles / pastCount : 0;
        const currentDuration = currentCount > 0 ? Math.floor((currentTotalDuration / currentCount) / 60) : 0;
        const pastDuration = pastCount > 0 ? Math.floor((pastTotalDuration / pastCount) / 60) : 0;
        const currentScore = currentCount > 0 ? Math.floor(currentTotalScore / currentCount) : 0;
        const pastScore = pastCount > 0 ? Math.floor(pastTotalScore / pastCount) : 0;

        const getDiff = (curr, past) => {
            if (past === 0 && curr === 0) return 0;
            if (past === 0) return 100;
            return ((curr - past) / past) * 100;
        };

        setTrends({
            currentVolume, pastVolume, volDiff: getDiff(currentVolume, pastVolume),
            currentDuration, pastDuration, durDiff: getDiff(currentDuration, pastDuration),
            currentScore, pastScore, scoreDiff: getDiff(currentScore, pastScore)
        });
    };

    const calculateWeekly = (sessions) => {
        const days = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
        const today = new Date();
        const weekStats = [];

        // Initialize last 7 days ending today
        for (let i = 6; i >= 0; i--) {
            const date = new Date(today);
            date.setDate(today.getDate() - i);
            weekStats.push({
                day: days[date.getDay()],
                dateStr: date.toDateString(),
                duration: 0,
                scoreSum: 0,
                count: 0
            });
        }

        sessions.forEach(session => {
            const sessionDate = new Date(session.created_at).toDateString();
            const dayStat = weekStats.find(s => s.dateStr === sessionDate);
            if (dayStat) {
                dayStat.duration += session.session_duration_sec;
                dayStat.scoreSum += session.total_cycles > 0 ? (session.completed_cycles / session.total_cycles) * 100 : 0;
                dayStat.count++;
            }
        });

        const formattedWeekly = weekStats.map(stat => ({
            day: stat.day,
            durationMin: stat.count > 0 ? Math.floor(stat.duration / 60) : 0,
            score: stat.count > 0 ? Math.floor(stat.scoreSum / stat.count) : 0,
            hasData: stat.count > 0
        }));

        setWeeklyData(formattedWeekly);
    };

    const TrendCard = ({ title, current, unit, diff, isLowerBetter }) => {
        const isPositive = diff > 0;
        const isNeutral = diff === 0;
        let colorClass = 'text-slate-400';
        if (!isNeutral) {
            if (isLowerBetter) colorClass = isPositive ? 'text-rose-400' : 'text-emerald-400';
            else colorClass = isPositive ? 'text-emerald-400' : 'text-rose-400';
        }

        return (
            <div className="bg-slate-900/40 border border-white/5 rounded-2xl p-6">
                <h3 className="text-slate-400 text-sm font-medium mb-4">{title}</h3>
                <div className="flex items-end justify-between">
                    <div>
                        <span className="text-3xl font-black text-white">{current}</span>
                        <span className="text-slate-500 ml-1 text-sm">{unit}</span>
                    </div>
                    {!isNeutral && (
                        <div className={`flex items-center gap-1 font-bold ${colorClass}`}>
                            {isPositive ? (
                                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M13 7h8m0 0v8m0-8l-8 8-4-4-6 6" /></svg>
                            ) : (
                                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M13 17h8m0 0V9m0 8l-8-8-4 4-6-6" /></svg>
                            )}
                            {isPositive ? '+' : ''}{diff.toFixed(0)}%
                        </div>
                    )}
                </div>
            </div>
        );
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans pb-12">
            <SparkleBackground />

            <div className="pt-24 px-4 sm:px-6 lg:px-8 max-w-5xl mx-auto relative z-10">
                <div className="flex justify-between items-center mb-10">
                    <div>
                        <h1 className="text-3xl font-bold text-white mb-2">Trend Analysis</h1>
                        <p className="text-slate-400 text-sm">Track your respiratory progress over the last 30 days.</p>
                    </div>
                    <button onClick={() => navigate('/dashboard')} className="px-5 py-2.5 rounded-xl bg-white/10 hover:bg-white/20 text-white text-sm font-medium transition-colors border border-white/20">
                        Back to Dashboard
                    </button>
                </div>

                {/* 30-Day Trends (Matches TrendAnalysisActivity) */}
                <h2 className="text-xl font-bold text-white mb-6">30-Day Training Trends</h2>
                <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-12">
                    <TrendCard
                        title="Average Target Volume"
                        current={(trends.currentVolume * 0.2).toFixed(1)} // Proxy: 200ml per cycle
                        unit="L"
                        diff={trends.volDiff}
                        isLowerBetter={false}
                    />
                    <TrendCard
                        title="Average Duration"
                        current={trends.currentDuration}
                        unit="min"
                        diff={trends.durDiff}
                        isLowerBetter={false}
                    />
                    <TrendCard
                        title="Consistency Score"
                        current={trends.currentScore}
                        unit="%"
                        diff={trends.scoreDiff}
                        isLowerBetter={false}
                    />
                </div>

                {/* Weekly Overview (Matches WeeklyOverviewActivity) */}
                <h2 className="text-xl font-bold text-white mb-6">Weekly Overview (Last 7 Days)</h2>
                <div className="bg-slate-900/40 border border-white/5 rounded-3xl p-8 backdrop-blur-md">

                    <div className="flex gap-4 h-64 items-end justify-between px-2 mb-6">
                        {weeklyData.map((stat, i) => (
                            <div key={i} className="flex flex-col items-center w-full group">
                                <div className="text-xs text-slate-300 font-bold mb-2 opacity-0 group-hover:opacity-100 transition-opacity">
                                    {stat.score}%
                                </div>
                                <div className="w-full max-w-[40px] bg-slate-800 rounded-t-xl overflow-hidden flex flex-col justify-end" style={{ height: '100%' }}>
                                    <div
                                        className={`w-full rounded-t-xl transition-all duration-1000 ${stat.hasData ? 'bg-gradient-to-t from-teal-600 to-emerald-400' : 'bg-slate-800'}`}
                                        style={{ height: `${stat.hasData ? Math.max(10, stat.score) : 0}%` }}
                                    ></div>
                                </div>
                                <div className="mt-4 text-sm font-medium text-slate-400">{stat.day}</div>
                            </div>
                        ))}
                    </div>

                    <div className="mt-8 pt-8 border-t border-white/10 grid grid-cols-2 text-center">
                        <div>
                            <div className="text-3xl font-black text-white mb-1">
                                {weeklyData.filter(d => d.hasData).length}
                            </div>
                            <div className="text-sm font-medium text-slate-400 uppercase tracking-wider">Active Days</div>
                        </div>
                        <div>
                            <div className="text-3xl font-black text-emerald-400 mb-1">
                                {weeklyData.length > 0 ? Math.floor(weeklyData.reduce((acc, curr) => acc + curr.score, 0) / (weeklyData.filter(d => d.hasData).length || 1)) : 0}%
                            </div>
                            <div className="text-sm font-medium text-slate-400 uppercase tracking-wider">Goal Completion</div>
                        </div>
                    </div>
                </div>

            </div>
        </div>
    );
}
