import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import SparkleBackground from '../components/SparkleBackground';

export default function Settings() {
    const navigate = useNavigate();

    // Default values matching Android app
    const DEFAULT_VOLUME = 2000;
    const DEFAULT_RESISTANCE = 3;
    const DEFAULT_BREATHS = 10;
    const DEFAULT_REST = 30;

    const [targetVolume, setTargetVolume] = useState(DEFAULT_VOLUME);
    const [resistanceLevel, setResistanceLevel] = useState(DEFAULT_RESISTANCE);
    const [breathsPerSet, setBreathsPerSet] = useState(DEFAULT_BREATHS);
    const [restTimeSec, setRestTimeSec] = useState(DEFAULT_REST);

    const [showToast, setShowToast] = useState(false);

    useEffect(() => {
        // Load settings from local storage
        const savedSettings = localStorage.getItem('training_settings');
        if (savedSettings) {
            const parsed = JSON.parse(savedSettings);
            if (parsed.targetVolume) setTargetVolume(parsed.targetVolume);
            if (parsed.resistanceLevel) setResistanceLevel(parsed.resistanceLevel);
            if (parsed.breathsPerSet) setBreathsPerSet(parsed.breathsPerSet);
            if (parsed.restTimeSec) setRestTimeSec(parsed.restTimeSec);
        }
    }, []);

    const saveSettings = (e) => {
        e.preventDefault();
        const settings = {
            targetVolume,
            resistanceLevel,
            breathsPerSet,
            restTimeSec
        };
        localStorage.setItem('training_settings', JSON.stringify(settings));

        setShowToast(true);
        setTimeout(() => setShowToast(false), 3000);
    };

    const useRecommended = () => {
        setTargetVolume(DEFAULT_VOLUME);
        setResistanceLevel(DEFAULT_RESISTANCE);
        setBreathsPerSet(DEFAULT_BREATHS);
        setRestTimeSec(DEFAULT_REST);

        const settings = {
            targetVolume: DEFAULT_VOLUME,
            resistanceLevel: DEFAULT_RESISTANCE,
            breathsPerSet: DEFAULT_BREATHS,
            restTimeSec: DEFAULT_REST
        };
        localStorage.setItem('training_settings', JSON.stringify(settings));

        setShowToast(true);
        setTimeout(() => setShowToast(false), 3000);
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans pb-12">
            <SparkleBackground />

            <div className="pt-12 px-4 sm:px-6 lg:px-8 max-w-3xl mx-auto relative z-10">
                <div className="flex items-center gap-4 mb-8">
                    <button onClick={() => navigate(-1)} className="p-2 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 transition-colors">
                        <svg className="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M15 19l-7-7 7-7" /></svg>
                    </button>
                    <div>
                        <h1 className="text-3xl font-bold text-white mb-1">Training Settings</h1>
                        <p className="text-slate-400 text-sm">Customize your breathing session parameters.</p>
                    </div>
                </div>

                <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-6 sm:p-8 shadow-2xl relative overflow-hidden">

                    {/* Success Toast */}
                    {showToast && (
                        <div className="absolute top-0 left-0 w-full bg-emerald-500/90 text-white text-center py-3 text-sm font-bold z-20 animate-fade-in-down">
                            Settings saved successfully!
                        </div>
                    )}

                    <form onSubmit={saveSettings} className="space-y-8 mt-4">

                        {/* Target Volume */}
                        <div>
                            <div className="flex justify-between items-end mb-4">
                                <div>
                                    <label className="block text-lg font-bold text-white">Target Volume</label>
                                    <span className="text-slate-400 text-sm">Goal inhalation volume (500 - 4000 ml)</span>
                                </div>
                                <div className="text-2xl font-black text-teal-400">{targetVolume} <span className="text-sm font-normal text-slate-500">ml</span></div>
                            </div>
                            <input
                                type="range"
                                min="500"
                                max="4000"
                                step="100"
                                value={targetVolume}
                                onChange={(e) => setTargetVolume(Number(e.target.value))}
                                className="w-full h-2 bg-slate-800 rounded-lg appearance-none cursor-pointer accent-teal-500"
                            />
                        </div>

                        {/* Resistance Level */}
                        <div>
                            <div className="flex justify-between items-end mb-4">
                                <div>
                                    <label className="block text-lg font-bold text-white">Resistance Level</label>
                                    <span className="text-slate-400 text-sm">Exhalation difficulty (1 - 5)</span>
                                </div>
                                <div className="text-2xl font-black text-blue-400">Level {resistanceLevel}</div>
                            </div>
                            <input
                                type="range"
                                min="1"
                                max="5"
                                step="1"
                                value={resistanceLevel}
                                onChange={(e) => setResistanceLevel(Number(e.target.value))}
                                className="w-full h-2 bg-slate-800 rounded-lg appearance-none cursor-pointer accent-blue-500"
                            />
                            <div className="flex justify-between text-xs text-slate-500 mt-2 font-medium px-1">
                                <span>Easy</span>
                                <span>Light</span>
                                <span>Med</span>
                                <span>Hard</span>
                                <span>Max</span>
                            </div>
                        </div>

                        {/* Breaths Per Set */}
                        <div>
                            <div className="flex justify-between items-end mb-4">
                                <div>
                                    <label className="block text-lg font-bold text-white">Session Cycles</label>
                                    <span className="text-slate-400 text-sm">Total breaths per training session</span>
                                </div>
                                <div className="text-2xl font-black text-purple-400">{breathsPerSet}</div>
                            </div>
                            <div className="flex gap-3 overflow-x-auto pb-2 scrollbar-hide">
                                {[5, 8, 10, 12, 15, 20].map(val => (
                                    <button
                                        key={val}
                                        type="button"
                                        onClick={() => setBreathsPerSet(val)}
                                        className={`shrink-0 w-14 h-14 rounded-2xl border flex items-center justify-center text-lg font-bold transition-all ${breathsPerSet === val ? 'bg-purple-500/20 border-purple-500 text-purple-400 scale-110 shadow-[0_0_15px_rgba(168,85,247,0.3)]' : 'bg-slate-900/50 border-white/10 text-slate-400 hover:border-white/30'}`}
                                    >
                                        {val}
                                    </button>
                                ))}
                            </div>
                        </div>

                        {/* Rest Time */}
                        <div>
                            <div className="flex justify-between items-end mb-4">
                                <div>
                                    <label className="block text-lg font-bold text-white">Rest Time / Hold Out</label>
                                    <span className="text-slate-400 text-sm">Duration to hold or rest between inflations (10 - 60 sec)</span>
                                </div>
                                <div className="text-2xl font-black text-amber-400">{restTimeSec} <span className="text-sm font-normal text-slate-500">sec</span></div>
                            </div>
                            <input
                                type="range"
                                min="10"
                                max="60"
                                step="5"
                                value={restTimeSec}
                                onChange={(e) => setRestTimeSec(Number(e.target.value))}
                                className="w-full h-2 bg-slate-800 rounded-lg appearance-none cursor-pointer accent-amber-500"
                            />
                        </div>

                        <hr className="border-white/10 !my-8" />

                        <div className="flex flex-col sm:flex-row gap-4">
                            <button
                                type="submit"
                                className="flex-1 py-4 rounded-xl font-bold bg-gradient-to-r from-teal-500 to-emerald-500 text-white hover:shadow-[0_0_20px_rgba(16,185,129,0.4)] hover:-translate-y-1 transition-all"
                            >
                                Apply Settings
                            </button>
                            <button
                                type="button"
                                onClick={useRecommended}
                                className="sm:w-1/3 py-4 rounded-xl font-bold bg-white/10 border border-white/10 text-white hover:bg-white/20 transition-all"
                            >
                                Use Recommended
                            </button>
                        </div>

                    </form>
                </div>
            </div>
        </div>
    );
}
