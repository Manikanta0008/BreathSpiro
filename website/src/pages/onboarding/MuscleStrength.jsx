import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function MuscleStrength() {
    const navigate = useNavigate();
    const [mipLevel, setMipLevel] = useState('');
    const [mepLevel, setMepLevel] = useState('');

    const handleNext = async (e) => {
        e.preventDefault();

        let strength = "weak";
        const mip = parseInt(mipLevel);
        const mep = parseInt(mepLevel);

        if (mip > 80 && mep > 100) strength = "strong";
        else if (mip > 60 && mep > 80) strength = "moderate";

        const storedUser = JSON.parse(localStorage.getItem('user'));

        try {
            await fetch(`${API_BASE}/api/users/`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'ngrok-skip-browser-warning': 'true' },
                body: JSON.stringify({
                    device_id: storedUser.device_id,
                    username: storedUser.username,
                    mip_value: mip,
                    mep_value: mep,
                    muscle_strength_level: strength
                })
            });
            navigate('/baseline-hold');
        } catch (err) {
            console.error(err);
        }
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans flex items-center justify-center px-4 py-12">
            <SparkleBackground />

            <div className="w-full max-w-md bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl">
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-pink-500/20 mb-4">
                        <span className="text-pink-400 font-bold text-xl">7</span>
                    </div>
                    <h2 className="text-3xl font-bold text-white mb-2">Muscle Strength</h2>
                    <p className="text-slate-400 text-sm">Input your manometry values (cmH2O).</p>
                </div>

                <form onSubmit={handleNext} className="space-y-6">

                    <div className="bg-slate-900/50 p-6 rounded-2xl border border-white/10">
                        <label className="flex items-center gap-3 text-sm font-medium text-slate-300 mb-4">
                            <div className="w-8 h-8 rounded-full bg-pink-500/20 flex items-center justify-center text-pink-400 font-bold">In</div>
                            MIP (Maximal Inspiratory Pressure)
                        </label>
                        <div className="flex items-center gap-4">
                            <input
                                type="number"
                                required
                                value={mipLevel}
                                onChange={(e) => setMipLevel(e.target.value)}
                                className="flex-1 bg-slate-800/50 border border-white/10 rounded-xl px-4 py-3 text-white text-xl font-bold focus:ring-2 focus:ring-pink-500/50"
                                placeholder="100"
                            />
                            <span className="text-slate-500 font-medium">cmH2O</span>
                        </div>
                        <p className="text-xs text-slate-500 mt-3">Normal: &gt; 80 cmH2O</p>
                    </div>

                    <div className="bg-slate-900/50 p-6 rounded-2xl border border-white/10">
                        <label className="flex items-center gap-3 text-sm font-medium text-slate-300 mb-4">
                            <div className="w-8 h-8 rounded-full bg-rose-500/20 flex items-center justify-center text-rose-400 font-bold">Ex</div>
                            MEP (Maximal Expiratory Pressure)
                        </label>
                        <div className="flex items-center gap-4">
                            <input
                                type="number"
                                required
                                value={mepLevel}
                                onChange={(e) => setMepLevel(e.target.value)}
                                className="flex-1 bg-slate-800/50 border border-white/10 rounded-xl px-4 py-3 text-white text-xl font-bold focus:ring-2 focus:ring-rose-500/50"
                                placeholder="120"
                            />
                            <span className="text-slate-500 font-medium">cmH2O</span>
                        </div>
                        <p className="text-xs text-slate-500 mt-3">Normal: &gt; 100 cmH2O</p>
                    </div>

                    <button type="submit" className="w-full py-3.5 mt-8 rounded-xl bg-gradient-to-r from-pink-500 to-rose-500 text-white font-semibold hover:-translate-y-0.5 transition-all shadow-lg">
                        Save & Continue
                    </button>
                </form>

                <div className="mt-8 h-1.5 w-full bg-slate-800 rounded-full overflow-hidden">
                    <div className="h-full bg-pink-500 w-[98%] rounded-full"></div>
                </div>
            </div>
        </div>
    );
}
