import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function Diagnosis() {
    const navigate = useNavigate();
    const [condition, setCondition] = useState('');

    const handleNext = async () => {
        if (!condition) {
            alert("Please select a condition");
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
                    condition: condition
                })
            });
            navigate('/smoking-history');
        } catch (err) {
            console.error(err);
        }
    };

    const conditions = ["Healthy / None", "Asthma", "COPD", "Cystic Fibrosis", "Bronchiectasis", "Other"];

    return (
        <div className="relative min-h-screen text-slate-100 font-sans flex items-center justify-center px-4 py-12">
            <SparkleBackground />

            <div className="w-full max-w-md bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl">
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-teal-500/20 mb-4">
                        <span className="text-teal-400 font-bold text-xl">2</span>
                    </div>
                    <h2 className="text-3xl font-bold text-white mb-2">Diagnosis</h2>
                    <p className="text-slate-400 text-sm">Select any known respiratory conditions.</p>
                </div>

                <div className="space-y-3">
                    {conditions.map(c => (
                        <div
                            key={c}
                            onClick={() => setCondition(c)}
                            className={`cursor-pointer p-4 rounded-xl border transition-all ${condition === c ? 'border-teal-500 bg-teal-500/10 text-teal-300' : 'border-white/10 bg-slate-900/50 hover:bg-slate-800'}`}
                        >
                            <div className="flex items-center gap-3">
                                <div className={`w-5 h-5 rounded-full border flex items-center justify-center ${condition === c ? 'border-teal-500' : 'border-slate-500'}`}>
                                    {condition === c && <div className="w-2.5 h-2.5 rounded-full bg-teal-500" />}
                                </div>
                                <span className="font-medium">{c}</span>
                            </div>
                        </div>
                    ))}
                </div>

                <button onClick={handleNext} className="w-full mx-auto block py-3.5 mt-8 rounded-xl bg-gradient-to-r from-teal-500 to-emerald-500 text-white font-semibold hover:-translate-y-0.5 transition-all shadow-lg">
                    Save & Continue
                </button>

                <div className="mt-8 h-1.5 w-full bg-slate-800 rounded-full overflow-hidden">
                    <div className="h-full bg-teal-500 w-[28%] rounded-full"></div>
                </div>
            </div>
        </div>
    );
}
