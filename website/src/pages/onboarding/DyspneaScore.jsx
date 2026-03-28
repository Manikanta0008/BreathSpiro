import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function DyspneaScore() {
    const navigate = useNavigate();
    const [score, setScore] = useState(0);

    const scales = [
        { grade: 0, title: "No breathlessness except with strenuous exercise." },
        { grade: 1, title: "Short of breath when hurrying or walking up a slight hill." },
        { grade: 2, title: "Walks slower than people of similar age on level ground because of breathlessness." },
        { grade: 3, title: "Stops for breath after walking about 100 yards or after a few minutes." },
        { grade: 4, title: "Too breathless to leave the house, or breathless when dressing/undressing." }
    ];

    const handleNext = async () => {
        const storedUser = JSON.parse(localStorage.getItem('user'));

        try {
            await fetch(`${API_BASE}/api/users/`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'ngrok-skip-browser-warning': 'true' },
                body: JSON.stringify({
                    device_id: storedUser.device_id,
                    username: storedUser.username,
                    dyspnea_score: score,
                    dyspnea_description: scales[score].title
                })
            });
            navigate('/muscle-strength');
        } catch (err) {
            console.error(err);
        }
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans flex items-center justify-center px-4 py-12">
            <SparkleBackground />

            <div className="w-full max-w-lg bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl">
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-purple-500/20 mb-4">
                        <span className="text-purple-400 font-bold text-xl">6</span>
                    </div>
                    <h2 className="text-3xl font-bold text-white mb-2">Dyspnea Score (mMRC)</h2>
                    <p className="text-slate-400 text-sm">Select the grade that best matches your breathlessness.</p>
                </div>

                <div className="space-y-3 mb-8">
                    {scales.map((s, index) => (
                        <div
                            key={index}
                            onClick={() => setScore(index)}
                            className={`cursor-pointer p-5 rounded-xl border transition-all ${score === index ? 'border-purple-500 bg-purple-500/10' : 'border-white/10 bg-slate-900/50 hover:bg-slate-800'}`}
                        >
                            <div className="flex gap-4">
                                <div className={`shrink-0 w-8 h-8 rounded-full border-2 flex items-center justify-center font-bold text-sm ${score === index ? 'border-purple-500 text-purple-400' : 'border-slate-600 text-slate-400'}`}>
                                    {s.grade}
                                </div>
                                <span className={`text-sm leading-relaxed ${score === index ? 'text-purple-100 font-medium' : 'text-slate-300'}`}>
                                    {s.title}
                                </span>
                            </div>
                        </div>
                    ))}
                </div>

                <button onClick={handleNext} className="w-full mx-auto block py-3.5 rounded-xl bg-gradient-to-r from-purple-500 to-fuchsia-500 text-white font-semibold hover:-translate-y-0.5 transition-all shadow-lg">
                    Save & Continue
                </button>

                <div className="mt-8 h-1.5 w-full bg-slate-800 rounded-full overflow-hidden">
                    <div className="h-full bg-purple-500 w-[84%] rounded-full"></div>
                </div>
            </div>
        </div>
    );
}
