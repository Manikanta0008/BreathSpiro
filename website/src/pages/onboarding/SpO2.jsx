import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function SpO2() {
    const navigate = useNavigate();
    const [spo2, setSpo2] = useState(98);

    const handleNext = async () => {
        const storedUser = JSON.parse(localStorage.getItem('user'));

        try {
            await fetch(`${API_BASE}/api/users/`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'ngrok-skip-browser-warning': 'true' },
                body: JSON.stringify({
                    device_id: storedUser.device_id,
                    username: storedUser.username,
                    spo2_level: spo2
                })
            });
            navigate('/dyspnea-score');
        } catch (err) {
            console.error(err);
        }
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans flex items-center justify-center px-4 py-12">
            <SparkleBackground />

            <div className="w-full max-w-md bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl">
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-blue-500/20 mb-4">
                        <span className="text-blue-400 font-bold text-xl">5</span>
                    </div>
                    <h2 className="text-3xl font-bold text-white mb-2">SpO2 Level</h2>
                    <p className="text-slate-400 text-sm">Measure your oxygen saturation.</p>
                </div>

                <div className="text-center mb-10 mt-6">
                    <div className="text-7xl font-bold text-transparent bg-clip-text bg-gradient-to-br from-blue-400 to-indigo-500 mb-2">
                        {spo2}%
                    </div>
                    <p className="text-slate-400 text-sm font-medium uppercase tracking-wider">
                        {spo2 >= 95 ? 'Normal Saturation' : spo2 >= 90 ? 'Mild Hypoxemia' : 'Consult Physician'}
                    </p>
                </div>

                <div className="mb-12">
                    <input
                        type="range"
                        min="70"
                        max="100"
                        value={spo2}
                        onChange={(e) => setSpo2(parseInt(e.target.value))}
                        className="w-full h-2 bg-slate-800 rounded-lg appearance-none cursor-pointer accent-blue-500"
                    />
                    <div className="flex justify-between text-xs text-slate-500 mt-2 font-medium">
                        <span>70%</span>
                        <span>100%</span>
                    </div>
                </div>

                <button onClick={handleNext} className="w-full mx-auto block py-3.5 rounded-xl bg-gradient-to-r from-blue-500 to-indigo-500 text-white font-semibold hover:-translate-y-0.5 transition-all shadow-lg">
                    Save & Continue
                </button>

                <div className="mt-8 h-1.5 w-full bg-slate-800 rounded-full overflow-hidden">
                    <div className="h-full bg-blue-500 w-[70%] rounded-full"></div>
                </div>
            </div>
        </div>
    );
}
