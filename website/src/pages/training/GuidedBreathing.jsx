import React, { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';



export default function GuidedBreathing() {
    const navigate = useNavigate();

    // Read custom settings
    const savedSettings = JSON.parse(localStorage.getItem('training_settings') || '{}');
    const TOTAL_CYCLES = savedSettings.breathsPerSet || 10;
    // We could use savedSettings.restTimeSec here, but we'll stick to 2s for HOLD_OUT to keep the cycle rhythmic.
    const PHASES = {
        PREPARE: { text: "Get Ready", time: 3, color: "text-white", circle: "scale-100 bg-white/10 border-white/20" },
        INHALE: { text: "Inhale", time: 4, color: "text-blue-400", circle: "scale-150 bg-blue-500/20 border-blue-500/50 transition-[transform,background-color] duration-[4000ms] ease-out" },
        HOLD_IN: { text: "Hold", time: 4, color: "text-purple-400", circle: "scale-150 bg-purple-500/20 border-purple-500/50" },
        EXHALE: { text: "Exhale", time: 6, color: "text-emerald-400", circle: "scale-100 bg-emerald-500/20 border-emerald-500/50 transition-[transform,background-color] duration-[6000ms] ease-in-out" },
        HOLD_OUT: { text: "Hold", time: 2, color: "text-amber-400", circle: "scale-100 bg-amber-500/20 border-amber-500/50" }
    };

    const PHASE_SEQUENCE = ['INHALE', 'HOLD_IN', 'EXHALE', 'HOLD_OUT'];

    const [phase, setPhase] = useState('PREPARE');
    const [timeLeft, setTimeLeft] = useState(PHASES.PREPARE.time);
    const [currentCycle, setCurrentCycle] = useState(0);
    const [isPaused, setIsPaused] = useState(false);
    const [sessionStartTime] = useState(Date.now());
    const [isMuted, setIsMuted] = useState(false);
    const audioCtxRef = useRef(null);

    // ========== TOUCH/MOUSE INTERACTION STATE ==========
    const [isPressed, setIsPressed] = useState(false);
    const [accuracy, setAccuracy] = useState({ inhale: 0, hold: 0, exhale: 0, total: 0 });
    
    // Accuracy tracking refs (to avoid stale closures in intervals)
    const statsRef = useRef({
        inhaleCorrect: 0, inhaleTotal: 0,
        holdCorrect: 0, holdTotal: 0,
        exhaleCorrect: 0, exhaleTotal: 0
    });
    const isPressedRef = useRef(false);

    const handleInteractionStart = (e) => {
        if (e) e.preventDefault();
        setIsPressed(true);
        isPressedRef.current = true;
    };

    const handleInteractionEnd = () => {
        setIsPressed(false);
        isPressedRef.current = false;
    };

    // Calming tone generator using Web Audio API
    const playTone = (frequency, duration, type = 'sine') => {
        if (isMuted) return;
        try {
            if (!audioCtxRef.current) {
                audioCtxRef.current = new (window.AudioContext || window.webkitAudioContext)();
            }
            const ctx = audioCtxRef.current;
            const osc = ctx.createOscillator();
            const gain = ctx.createGain();
            osc.type = type;
            osc.frequency.setValueAtTime(frequency, ctx.currentTime);
            gain.gain.setValueAtTime(0, ctx.currentTime);
            gain.gain.linearRampToValueAtTime(0.15, ctx.currentTime + 0.1); // Fade in
            gain.gain.linearRampToValueAtTime(0, ctx.currentTime + duration); // Fade out
            osc.connect(gain);
            gain.connect(ctx.destination);
            osc.start(ctx.currentTime);
            osc.stop(ctx.currentTime + duration);
        } catch (e) { /* Audio not supported */ }
    };

    // Play different tones for each phase
    const playPhaseSound = (phaseName) => {
        switch (phaseName) {
            case 'INHALE': playTone(396, 1.5, 'sine'); break;    // Ascending calm tone
            case 'HOLD_IN': playTone(528, 0.8, 'sine'); break;    // Gentle hum
            case 'EXHALE': playTone(285, 2.0, 'sine'); break;    // Descending soothing tone
            case 'HOLD_OUT': playTone(174, 0.6, 'sine'); break;   // Low soft tone
            default: break;
        }
    };

    // We need refs to keep values fresh in the timeout loops without triggering re-renders that cancel animations
    const phaseRef = useRef(phase);
    const timeRef = useRef(timeLeft);
    const cycleRef = useRef(currentCycle);
    const pausedRef = useRef(isPaused);

    useEffect(() => {
        phaseRef.current = phase;
        timeRef.current = timeLeft;
        cycleRef.current = currentCycle;
        pausedRef.current = isPaused;
    }, [phase, timeLeft, currentCycle, isPaused]);

    // ========== ACCURACY TRACKING TICK ==========
    useEffect(() => {
        if (isPaused) return;
        
        const trackingInterval = setInterval(() => {
            const currentPhase = phaseRef.current;
            if (currentPhase === 'PREPARE') return;

            const pressing = isPressedRef.current;
            const stats = statsRef.current;

            let isCorrect = false;
            if (currentPhase === 'INHALE' || currentPhase === 'HOLD_IN') {
                isCorrect = pressing; // Should be pressing
            } else if (currentPhase === 'EXHALE' || currentPhase === 'HOLD_OUT') {
                isCorrect = !pressing; // Should NOT be pressing
            }

            // Accumulate stats
            if (currentPhase === 'INHALE') {
                stats.inhaleTotal += 100;
                if (isCorrect) stats.inhaleCorrect += 100;
            } else if (currentPhase === 'HOLD_IN' || currentPhase === 'HOLD_OUT') {
                stats.holdTotal += 100;
                if (isCorrect) stats.holdCorrect += 100;
            } else if (currentPhase === 'EXHALE') {
                stats.exhaleTotal += 100;
                if (isCorrect) stats.exhaleCorrect += 100;
            }
        }, 100); // Check every 100ms

        return () => clearInterval(trackingInterval);
    }, [isPaused]);

    useEffect(() => {
        let timer;

        const tick = () => {
            if (pausedRef.current) {
                timer = setTimeout(tick, 1000);
                return;
            }

            if (timeRef.current > 1) {
                setTimeLeft(t => t - 1);
                timer = setTimeout(tick, 1000);
            } else {
                // Transition to next phase
                handleNextPhase();
            }
        };

        timer = setTimeout(tick, 1000);

        return () => clearTimeout(timer);
    }, [phase]); // Re-run effect when phase changes to reset the timer loop accurately

    const handleNextPhase = () => {
        if (phaseRef.current === 'PREPARE') {
            setCurrentCycle(1);
            setPhase('INHALE');
            setTimeLeft(PHASES.INHALE.time);
            playPhaseSound('INHALE');
            return;
        }

        const currentPhaseIndex = PHASE_SEQUENCE.indexOf(phaseRef.current);
        const nextPhaseIndex = (currentPhaseIndex + 1) % PHASE_SEQUENCE.length;
        const nextPhaseKey = PHASE_SEQUENCE[nextPhaseIndex];

        if (nextPhaseIndex === 0) {
            // Completed a full cycle
            if (cycleRef.current >= TOTAL_CYCLES) {
                finishSession();
                return;
            }
            setCurrentCycle(c => c + 1);
        }

        setPhase(nextPhaseKey);
        setTimeLeft(PHASES[nextPhaseKey].time);
        playPhaseSound(nextPhaseKey);
    };

    const [syncStatus, setSyncStatus] = useState(null);

    const finishSession = async () => {
        const durationSec = Math.floor((Date.now() - sessionStartTime) / 1000);
        const storedUser = JSON.parse(localStorage.getItem('user'));
        
        const stats = statsRef.current;
        // Calculate percentages with 5% human reaction buffer
        const inhaleAcc = stats.inhaleTotal > 0 ? Math.min(100, Math.round((stats.inhaleCorrect / stats.inhaleTotal) * 100) + 5) : 0;
        const holdAcc = stats.holdTotal > 0 ? Math.min(100, Math.round((stats.holdCorrect / stats.holdTotal) * 100) + 5) : 0;
        const exhaleAcc = stats.exhaleTotal > 0 ? Math.min(100, Math.round((stats.exhaleCorrect / stats.exhaleTotal) * 100) + 5) : 0;
        const overallAcc = Math.round((inhaleAcc + holdAcc + exhaleAcc) / 3);

        setSyncStatus('Syncing to cloud...');
        
        try {
            const response = await fetch(`${API_BASE}/api/sessions/`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'ngrok-skip-browser-warning': 'true'
                },
                body: JSON.stringify({
                    device_id: (storedUser && storedUser.device_id) || 'web-w0d1q3vc',
                    username: (storedUser && storedUser.username) || 'anonymous',
                    completed_cycles: cycleRef.current,
                    breath_count: cycleRef.current, 
                    total_cycles: TOTAL_CYCLES,
                    session_duration_sec: durationSec,
                    inhale_accuracy: inhaleAcc,
                    hold_accuracy: holdAcc,
                    exhale_accuracy: exhaleAcc,
                    overall_accuracy: overallAcc
                })
            });

            if (response.ok) {
                console.log("Session saved to cloud successfully");
                setSyncStatus('Cloud Sync: Success!');
            } else {
                console.error("Cloud sync failed:", response.status);
                setSyncStatus(`Cloud Sync Failed: ${response.status}`);
            }
        } catch (err) {
            console.error("Network error during cloud sync", err);
            setSyncStatus(`Network Error: ${err.message}`);
        }

        // Always navigate to summary after a short delay to show the sync status
        setTimeout(() => {
            navigate('/training/summary', { 
                state: { 
                    cycles: cycleRef.current, 
                    duration: durationSec,
                    inhale_accuracy: inhaleAcc,
                    hold_accuracy: holdAcc,
                    exhale_accuracy: exhaleAcc,
                    overall_accuracy: overallAcc
                } 
            });
        }, 1500);
    };

    const togglePause = () => {
        setIsPaused(!isPaused);
    };

    const currentPhaseConfig = PHASES[phase] || PHASES.PREPARE;

    return (
        <div 
            className="relative min-h-screen text-slate-100 font-sans flex flex-col items-center justify-center overflow-hidden select-none active:cursor-grabbing"
            onMouseDown={handleInteractionStart}
            onMouseUp={handleInteractionEnd}
            onMouseLeave={handleInteractionEnd}
            onTouchStart={handleInteractionStart}
            onTouchEnd={handleInteractionEnd}
        >
            <SparkleBackground />

            {/* Header Info */}
            <div className="absolute top-8 w-full max-w-4xl px-8 flex justify-between items-center z-10">
                <div className="flex flex-col">
                    <span className="text-slate-400 text-sm font-medium uppercase tracking-widest">Training Session</span>
                    <span className="text-white text-xl font-bold">
                        Cycle {currentCycle > 0 ? currentCycle : 0} <span className="text-slate-500">of {TOTAL_CYCLES}</span>
                    </span>
                </div>
                <button onClick={togglePause} className="w-12 h-12 rounded-full bg-white/10 hover:bg-white/20 border border-white/20 backdrop-blur-md flex items-center justify-center transition-all">
                    {isPaused ? (
                        <svg className="w-5 h-5 text-white" fill="currentColor" viewBox="0 0 24 24"><path d="M8 5v14l11-7z" /></svg>
                    ) : (
                        <svg className="w-5 h-5 text-white" fill="currentColor" viewBox="0 0 24 24"><path d="M6 19h4V5H6v14zm8-14v14h4V5h-4z" /></svg>
                    )}
                </button>
                <button onClick={() => setIsMuted(!isMuted)} className="w-12 h-12 rounded-full bg-white/10 hover:bg-white/20 border border-white/20 backdrop-blur-md flex items-center justify-center transition-all" title={isMuted ? 'Unmute' : 'Mute'}>
                    {isMuted ? (
                        <svg className="w-5 h-5 text-red-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M5.586 15H4a1 1 0 01-1-1v-4a1 1 0 011-1h1.586l4.707-4.707C10.923 3.663 12 4.109 12 5v14c0 .891-1.077 1.337-1.707.707L5.586 15z" /><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M17 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2" /></svg>
                    ) : (
                        <svg className="w-5 h-5 text-emerald-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M15.536 8.464a5 5 0 010 7.072M12 6.253v11.494m0 0A6.985 6.985 0 017.028 15H5a1 1 0 01-1-1v-4a1 1 0 011-1h2.028A6.985 6.985 0 0112 6.253z" /></svg>
                    )}
                </button>
            </div>

            {/* Main Breathing Circle */}
            <div className="relative w-full max-w-md aspect-square flex items-center justify-center z-10 my-10">

                {/* Base pulsating ring */}
                <div className="absolute inset-x-8 inset-y-8 rounded-full border border-white/5 bg-slate-900/40 backdrop-blur-sm"></div>

                {/* Animated Breathing Circle */}
                <div className={`absolute w-40 h-40 rounded-full border-4 shadow-[0_0_50px_currentColor] flex flex-col items-center justify-center ${currentPhaseConfig.color} ${currentPhaseConfig.circle} ${isPaused ? '!transition-none' : ''}`}>

                    <div className={`text-4xl font-bold tracking-wider mb-1 ${isPaused ? 'opacity-50' : 'opacity-100'}`}>
                        {timeLeft}
                    </div>

                </div>

                {/* Phase Text Floating Above */}
                <div className={`absolute -top-12 text-5xl font-black uppercase tracking-widest drop-shadow-2xl transition-colors duration-500 ${currentPhaseConfig.color}`}>
                    {currentPhaseConfig.text}
                </div>

                {isPaused && (
                    <div className="absolute text-xl font-bold text-white bg-slate-900/80 px-6 py-2 rounded-full backdrop-blur-md border border-white/20 z-20">
                        PAUSED
                    </div>
                )}

                {/* Touch Feedback Text */}
                {!isPaused && phase !== 'PREPARE' && (
                    <div className={`absolute -bottom-16 w-64 text-center text-lg font-bold py-2 px-4 rounded-full backdrop-blur-md border transition-all duration-300 ${
                        ((phase === 'INHALE' || phase === 'HOLD_IN') && isPressed) || 
                        ((phase === 'EXHALE' || phase === 'HOLD_OUT') && !isPressed)
                        ? "bg-emerald-500/20 text-emerald-400 border-emerald-500/30"
                        : "bg-rose-500/20 text-rose-400 border-rose-500/30 animate-pulse"
                    }`}>
                        {((phase === 'INHALE' || phase === 'HOLD_IN') && isPressed) || 
                         ((phase === 'EXHALE' || phase === 'HOLD_OUT') && !isPressed)
                          ? "✅ Correct — Keep going!"
                          : (phase === 'INHALE' || phase === 'HOLD_IN') 
                            ? "❌ Press the screen now!"
                            : "❌ Release the screen!"
                        }
                    </div>
                )}
                {/* Sync Status Message */}
                {syncStatus && (
                    <div className={`absolute -bottom-28 w-64 text-center text-sm font-medium py-1 px-4 rounded-full backdrop-blur-md border transition-all duration-300 ${
                        syncStatus.includes('Success') 
                        ? "bg-emerald-500/10 text-emerald-400 border-emerald-500/20" 
                        : syncStatus.includes('Syncing')
                        ? "bg-blue-500/10 text-blue-400 border-blue-500/20"
                        : "bg-rose-500/10 text-rose-400 border-rose-500/20"
                    }`}>
                        {syncStatus}
                    </div>
                )}
            </div>

            {/* Stop Button */}
            <div className="absolute bottom-12 z-10">
                <button onClick={finishSession} className="px-8 py-3 rounded-full bg-rose-500/20 hover:bg-rose-500/30 text-rose-400 font-bold border border-rose-500/30 transition-all flex items-center gap-2">
                    <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M21 12a9 9 0 11-18 0 9 9 0 0118 0zM9 10a1 1 0 011-1h4a1 1 0 011 1v4a1 1 0 01-1 1h-4a1 1 0 01-1-1v-4z" /></svg>
                    Stop Early
                </button>
            </div>

            {/* Bottom Progress Bar */}
            <div className="absolute bottom-0 w-full h-2 bg-slate-800 z-10">
                <div
                    className="h-full bg-gradient-to-r from-blue-500 via-purple-500 to-emerald-500 transition-all duration-1000 ease-linear"
                    style={{ width: `${(currentCycle / TOTAL_CYCLES) * 100}%` }}
                ></div>
            </div>
        </div>
    );
}
