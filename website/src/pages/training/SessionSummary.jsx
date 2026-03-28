import React from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';

export default function SessionSummary() {
    const navigate = useNavigate();
    const location = useLocation();
    const { 
        cycles = 0, 
        duration = 0,
        inhale_accuracy = 0,
        hold_accuracy = 0,
        exhale_accuracy = 0,
        overall_accuracy = 0
    } = location.state || {};

    // Use overall accuracy from state or fallback
    const healthScore = overall_accuracy || Math.round((cycles / 10) * 100) || 0;

    let feedback = "Great job! Your respiratory muscles are getting stronger.";
    let color = "text-emerald-400";

    if (healthScore < 50) {
        feedback = "Good attempt! Keep practicing to increase your stamina.";
        color = "text-orange-400";
    } else if (healthScore < 80) {
        feedback = "Well done! You are consistently improving your capacity.";
        color = "text-blue-400";
    }

    const formatTime = (secs) => {
        const mins = Math.floor(secs / 60);
        const s = secs % 60;
        return `${mins}:${s.toString().padStart(2, '0')}`;
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans flex items-center justify-center px-4 py-12">
            <SparkleBackground />

            <div className="w-full max-w-lg bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl relative overflow-hidden">
                {/* Decorative top blur */}
                <div className="absolute top-0 inset-x-0 h-40 bg-gradient-to-b from-blue-500/10 to-transparent"></div>

                <div className="text-center mb-6 relative z-10">
                    <h2 className="text-4xl font-black text-transparent bg-clip-text bg-gradient-to-r from-blue-400 to-indigo-500 mb-2">Session Complete</h2>
                    <p className="text-slate-400">{feedback}</p>
                </div>

                {/* Accuracy Metrics Grid */}
                <div className="grid grid-cols-3 gap-3 mb-8 relative z-10">
                    <div className="bg-slate-900/50 border border-white/10 rounded-2xl p-4 text-center">
                        <div className="text-blue-400 text-[10px] font-bold uppercase tracking-wider mb-1">Inhale</div>
                        <div className="text-2xl font-black text-white">{inhale_accuracy}%</div>
                    </div>
                    <div className="bg-slate-900/50 border border-white/10 rounded-2xl p-4 text-center">
                        <div className="text-purple-400 text-[10px] font-bold uppercase tracking-wider mb-1">Hold</div>
                        <div className="text-2xl font-black text-white">{hold_accuracy}%</div>
                    </div>
                    <div className="bg-slate-900/50 border border-white/10 rounded-2xl p-4 text-center">
                        <div className="text-emerald-400 text-[10px] font-bold uppercase tracking-wider mb-1">Exhale</div>
                        <div className="text-2xl font-black text-white">{exhale_accuracy}%</div>
                    </div>
                </div>

                <div className="flex justify-center mb-10 relative z-10">
                    <div className="relative flex items-center justify-center w-40 h-40 rounded-full border-8 border-white/5 bg-slate-900/50 shadow-[0_0_50px_rgba(0,0,0,0.5)]">
                        {/* Progress Circle SVGs */}
                        <svg className="absolute w-full h-full -rotate-90">
                            <circle cx="50%" cy="50%" r="42%" className="fill-none stroke-slate-800" strokeWidth="10" />
                            <circle
                                cx="50%" cy="50%" r="42%"
                                className="fill-none stroke-blue-500 drop-shadow-[0_0_10px_rgba(59,130,246,0.8)]"
                                strokeWidth="10"
                                strokeDasharray="264"
                                strokeDashoffset={264 - (264 * healthScore) / 100}
                                strokeLinecap="round"
                            />
                        </svg>

                        <div className="flex flex-col items-center justify-center">
                            <span className="text-4xl font-black text-white">{healthScore}%</span>
                            <span className="text-[10px] text-slate-400 font-bold tracking-widest uppercase">Overall</span>
                        </div>
                    </div>
                </div>

                <div className="grid grid-cols-2 gap-4 mb-8 relative z-10">
                    <div className="bg-slate-900/50 border border-white/10 rounded-2xl p-5 text-center">
                        <div className="text-slate-400 text-xs font-semibold uppercase tracking-wider mb-2">Cycles</div>
                        <div className={`text-4xl font-bold ${color}`}>{cycles} <span className="text-xl text-slate-500">/ 10</span></div>
                    </div>

                    <div className="bg-slate-900/50 border border-white/10 rounded-2xl p-5 text-center">
                        <div className="text-slate-400 text-xs font-semibold uppercase tracking-wider mb-2">Time</div>
                        <div className={`text-4xl font-bold ${color}`}>{formatTime(duration)}</div>
                    </div>
                </div>

                <button
                    onClick={() => navigate('/dashboard')}
                    className="relative z-10 w-full py-4 rounded-xl bg-gradient-to-r from-blue-600 to-indigo-600 text-white font-bold text-lg hover:-translate-y-0.5 transition-all shadow-[0_10px_30px_rgba(59,130,246,0.3)]"
                >
                    Return to Dashboard
                </button>
            </div>
        </div>
    );
}
