import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';

export default function StartTraining() {
    const navigate = useNavigate();
    const [agreed, setAgreed] = useState(false);

    return (
        <div className="relative min-h-screen text-slate-100 font-sans flex items-center justify-center px-4 py-12">
            <SparkleBackground />

            <div className="w-full max-w-lg bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl z-10">
                <div className="text-center mb-10">
                    <div className="mx-auto w-20 h-20 bg-emerald-500/20 rounded-full flex items-center justify-center mb-6 shadow-[0_0_30px_rgba(16,185,129,0.2)]">
                        <svg className="w-10 h-10 text-emerald-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M14.828 14.828a4 4 0 01-5.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                    </div>
                    <h2 className="text-3xl font-bold text-white mb-3">Ready to Train?</h2>
                    <p className="text-slate-400">Complete 10 cycles of deep breathing to improve your lung capacity.</p>
                </div>

                <div className="bg-slate-900/50 border border-white/10 rounded-2xl p-6 mb-8">
                    <h3 className="text-lg font-semibold text-white mb-4">Instructions</h3>
                    <ul className="space-y-4 text-sm text-slate-300">
                        <li className="flex gap-3">
                            <div className="w-6 h-6 rounded-full bg-cyan-500/20 text-cyan-400 flex items-center justify-center shrink-0 mt-0.5">1</div>
                            <p><strong>Inhale slowly (4s)</strong>: Press and hold as you breathe in deeply.</p>
                        </li>
                        <li className="flex gap-3">
                            <div className="w-6 h-6 rounded-full bg-purple-500/20 text-purple-400 flex items-center justify-center shrink-0 mt-0.5">2</div>
                            <p><strong>Hold (4s)</strong>: Keep pressing and hold your breath.</p>
                        </li>
                        <li className="flex gap-3">
                            <div className="w-6 h-6 rounded-full bg-emerald-500/20 text-emerald-400 flex items-center justify-center shrink-0 mt-0.5">3</div>
                            <p><strong>Exhale slowly (6s)</strong>: Release the screen and let the air out.</p>
                        </li>
                        <li className="flex gap-3">
                            <div className="w-6 h-6 rounded-full bg-amber-500/20 text-amber-400 flex items-center justify-center shrink-0 mt-0.5">4</div>
                            <p><strong>Hold Out (2s)</strong>: Stay released before the next breath.</p>
                        </li>
                    </ul>
                </div>

                <div className="flex items-start gap-4 mb-8">
                    <div className="flex items-center h-6">
                        <input
                            id="agree"
                            type="checkbox"
                            checked={agreed}
                            onChange={(e) => setAgreed(e.target.checked)}
                            className="w-5 h-5 rounded border-white/20 bg-slate-900/50 text-emerald-500 focus:ring-emerald-500/50 cursor-pointer"
                        />
                    </div>
                    <label htmlFor="agree" className="text-sm text-slate-400 cursor-pointer select-none">
                        I am sitting comfortably and ready to begin my breathing exercise. I understand I can stop at any time.
                    </label>
                </div>

                <button
                    onClick={() => navigate('/training/active')}
                    disabled={!agreed}
                    className={`w-full py-4 rounded-xl font-bold text-lg transition-all shadow-lg ${agreed ? 'bg-gradient-to-r from-emerald-500 to-teal-500 text-white hover:-translate-y-0.5 hover:shadow-[0_0_20px_rgba(16,185,129,0.3)]' : 'bg-slate-800 text-slate-500 cursor-not-allowed'}`}
                >
                    Start Session
                </button>
            </div>
        </div>
    );
}
