import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function RespiratoryRate() {
    const navigate = useNavigate();
    const [bpm, setBpm] = useState('');
    const [timeLeft, setTimeLeft] = useState(30);
    const [isActive, setIsActive] = useState(false);
    const [count, setCount] = useState(0);

    useEffect(() => {
        let interval = null;
        if (isActive && timeLeft > 0) {
            interval = setInterval(() => setTimeLeft(prev => prev - 1), 1000);
        } else if (timeLeft === 0 && isActive) {
            setIsActive(false);
            setBpm(count * 2); // 30 sec count * 2 = breaths per minute
        }
        return () => clearInterval(interval);
    }, [isActive, timeLeft, count]);

    const toggleTimer = () => {
        setIsActive(!isActive);
    };

    const handleNext = async () => {
        if (!bpm) {
            alert("Please determine your respiratory rate first");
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
                    respiratory_rate: parseInt(bpm)
                })
            });
            navigate('/spo2');
        } catch (err) {
            console.error(err);
        }
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans flex items-center justify-center px-4 py-12">
            <SparkleBackground />

            <div className="w-full max-w-md bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl">
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-cyan-500/20 mb-4">
                        <span className="text-cyan-400 font-bold text-xl">4</span>
                    </div>
                    <h2 className="text-3xl font-bold text-white mb-2">Respiratory Rate</h2>
                    <p className="text-slate-400 text-sm">Let's measure your natural breathing rhythm.</p>
                </div>

                <div className="bg-slate-900/50 border border-white/10 rounded-2xl p-6 text-center mb-6">
                    <div className="text-5xl font-mono text-cyan-400 mb-2 font-light">00:{timeLeft.toString().padStart(2, '0')}</div>
                    <p className="text-slate-400 text-sm mb-6">Count your breaths for 30 seconds</p>

                    <div className="flex justify-center gap-4">
                        <button onClick={toggleTimer} className={`px-6 py-2.5 rounded-full font-semibold transition-all ${isActive ? 'bg-red-500/20 text-red-400 hover:bg-red-500/30' : 'bg-cyan-500/20 text-cyan-400 hover:bg-cyan-500/30'}`}>
                            {isActive ? 'Pause' : 'Start Timer'}
                        </button>
                    </div>
                </div>

                <div className="mb-8">
                    <label className="block text-sm font-medium text-slate-300 mb-1.5 flex justify-between">
                        <span>Enter Breaths Counted</span>
                        {count > 0 && <span className="text-cyan-400">= {count * 2} BPM</span>}
                    </label>
                    <div className="flex gap-4 items-center">
                        <input
                            type="number"
                            value={count || ''}
                            onChange={(e) => {
                                setCount(parseInt(e.target.value) || 0);
                                setBpm((parseInt(e.target.value) || 0) * 2);
                            }}
                            className="flex-1 bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white text-center text-xl font-bold focus:ring-2 focus:ring-cyan-500/50"
                            placeholder="0"
                        />
                        <div className="flex flex-col gap-2">
                            <button onClick={() => { setCount(prev => prev + 1); setBpm((count + 1) * 2) }} className="w-10 h-10 rounded-lg bg-white/10 hover:bg-white/20 flex items-center justify-center text-lg font-bold transition-colors">+</button>
                            <button onClick={() => { if (count > 0) { setCount(prev => prev - 1); setBpm((count - 1) * 2) } }} className="w-10 h-10 rounded-lg bg-white/10 hover:bg-white/20 flex items-center justify-center text-lg font-bold transition-colors">-</button>
                        </div>
                    </div>
                </div>

                <button onClick={handleNext} className="w-full mx-auto block py-3.5 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-500 text-white font-semibold hover:-translate-y-0.5 transition-all shadow-lg">
                    Save & Continue
                </button>

                <div className="mt-8 h-1.5 w-full bg-slate-800 rounded-full overflow-hidden">
                    <div className="h-full bg-cyan-500 w-[56%] rounded-full"></div>
                </div>
            </div>
        </div>
    );
}
