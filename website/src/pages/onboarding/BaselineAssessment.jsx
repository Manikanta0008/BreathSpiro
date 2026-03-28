import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function BaselineHold() {
    const navigate = useNavigate();
    const [seconds, setSeconds] = useState(0);
    const [isActive, setIsActive] = useState(false);

    useEffect(() => {
        let interval = null;
        if (isActive) {
            interval = setInterval(() => setSeconds(s => s + 1), 1000);
        } else {
            clearInterval(interval);
        }
        return () => clearInterval(interval);
    }, [isActive]);

    const handleFinish = async () => {
        if (seconds === 0) {
            alert("Please record a baseline hold time");
            return;
        }

        const storedUser = JSON.parse(localStorage.getItem('user'));

        try {
            await fetch(`${API_BASE}/api/users/`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'ngrok-skip-browser-warning': 'true' },
                body: JSON.stringify({
                    device_id: storedUser.device_id,
                    username: storedUser.username,
                    baseline_hold_time_sec: seconds
                })
            });
            // End of Onboarding: Navigate to Dashboard
            navigate('/dashboard');
        } catch (err) {
            console.error(err);
        }
    };

    const formatTime = (totalSeconds) => {
        const mins = Math.floor(totalSeconds / 60);
        const secs = totalSeconds % 60;
        return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans flex items-center justify-center px-4 py-12">
            <SparkleBackground />

            <div className="w-full max-w-md bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl">
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-emerald-500/20 mb-4">
                        <span className="text-emerald-400 font-bold text-xl">8</span>
                    </div>
                    <h2 className="text-3xl font-bold text-white mb-2">Baseline Assessment</h2>
                    <p className="text-slate-400 text-sm">How long can you comfortably hold your breath?</p>
                </div>

                <div className="bg-slate-900/50 border border-white/10 rounded-2xl p-10 text-center mb-8">
                    <div className={`w-40 h-40 mx-auto rounded-full border-4 flex items-center justify-center mb-8 transition-colors ${isActive ? 'border-emerald-500 shadow-[0_0_30px_rgba(16,185,129,0.3)]' : 'border-white/10'}`}>
                        <div className="text-5xl font-mono text-white tracking-widest">{formatTime(seconds)}</div>
                    </div>

                    <div className="flex flex-col gap-4">
                        {!isActive && seconds === 0 && (
                            <button onClick={() => setIsActive(true)} className="px-8 py-3 rounded-full bg-emerald-500/20 text-emerald-400 font-bold hover:bg-emerald-500/30 transition-all border border-emerald-500/30">
                                START TIMER
                            </button>
                        )}

                        {isActive && (
                            <button onClick={() => setIsActive(false)} className="px-8 py-3 rounded-full bg-rose-500/20 text-rose-400 font-bold hover:bg-rose-500/30 transition-all border border-rose-500/30">
                                STOP
                            </button>
                        )}

                        {!isActive && seconds > 0 && (
                            <div className="flex gap-4">
                                <button onClick={() => { setSeconds(0); setIsActive(true) }} className="flex-1 px-4 py-3 rounded-lg bg-slate-800 text-white font-medium hover:bg-slate-700 transition-all border border-white/10">
                                    Retry
                                </button>
                                <button onClick={handleFinish} className="flex-1 px-4 py-3 rounded-lg bg-gradient-to-r from-emerald-500 to-teal-500 text-white font-bold hover:from-emerald-400 hover:to-teal-400 transition-all shadow-lg">
                                    Submit
                                </button>
                            </div>
                        )}
                    </div>
                </div>

                <div className="mt-8 h-1.5 w-full bg-slate-800 rounded-full overflow-hidden">
                    <div className="h-full bg-emerald-500 w-full rounded-full"></div>
                </div>
            </div>
        </div>
    );
}
