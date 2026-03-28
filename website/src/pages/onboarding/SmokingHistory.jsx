import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function SmokingHistory() {
    const navigate = useNavigate();
    const [status, setStatus] = useState('Never Smoked');
    const [packYears, setPackYears] = useState('');

    const handleNext = async (e) => {
        e.preventDefault();

        const storedUser = JSON.parse(localStorage.getItem('user'));

        try {
            await fetch(`${API_BASE}/api/users/`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'ngrok-skip-browser-warning': 'true' },
                body: JSON.stringify({
                    device_id: storedUser.device_id,
                    username: storedUser.username,
                    smoking_status: status,
                    pack_years: packYears ? parseInt(packYears) : 0
                })
            });
            navigate('/respiratory-rate');
        } catch (err) {
            console.error(err);
        }
    };

    const statuses = ["Never Smoked", "Former Smoker", "Current Smoker"];

    return (
        <div className="relative min-h-screen text-slate-100 font-sans flex items-center justify-center px-4 py-12">
            <SparkleBackground />

            <div className="w-full max-w-md bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl">
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-orange-500/20 mb-4">
                        <span className="text-orange-400 font-bold text-xl">3</span>
                    </div>
                    <h2 className="text-3xl font-bold text-white mb-2">Smoking History</h2>
                    <p className="text-slate-400 text-sm">Vital context for pulmonary capacity.</p>
                </div>

                <form onSubmit={handleNext} className="space-y-6">
                    <div className="space-y-3">
                        <label className="block text-sm font-medium text-slate-300 mb-1.5">Status</label>
                        {statuses.map(s => (
                            <div
                                key={s}
                                onClick={() => setStatus(s)}
                                className={`cursor-pointer p-4 rounded-xl border transition-all ${status === s ? 'border-orange-500 bg-orange-500/10 text-orange-300' : 'border-white/10 bg-slate-900/50 hover:bg-slate-800'}`}
                            >
                                <div className="flex items-center gap-3">
                                    <div className={`w-5 h-5 rounded-full border flex items-center justify-center ${status === s ? 'border-orange-500' : 'border-slate-500'}`}>
                                        {status === s && <div className="w-2.5 h-2.5 rounded-full bg-orange-500" />}
                                    </div>
                                    <span className="font-medium">{s}</span>
                                </div>
                            </div>
                        ))}
                    </div>

                    {(status === "Former Smoker" || status === "Current Smoker") && (
                        <div className="animate-fade-in-up">
                            <label className="block text-sm font-medium text-slate-300 mb-1.5">Pack Years</label>
                            <input
                                type="number"
                                required
                                value={packYears}
                                onChange={(e) => setPackYears(e.target.value)}
                                className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-orange-500/50"
                                placeholder="(Packs per day) × (Years smoked)"
                            />
                            <p className="mt-2 text-xs text-slate-500">Example: 1 pack/day for 10 years = 10 pack years</p>
                        </div>
                    )}

                    <button type="submit" className="w-full py-3.5 mt-8 border border-white/10 rounded-xl bg-gradient-to-r from-orange-500 to-amber-500 text-white font-semibold hover:-translate-y-0.5 transition-all shadow-lg">
                        Save & Continue
                    </button>
                </form>

                <div className="mt-8 h-1.5 w-full bg-slate-800 rounded-full overflow-hidden">
                    <div className="h-full bg-orange-500 w-[42%] rounded-full"></div>
                </div>
            </div>
        </div>
    );
}
