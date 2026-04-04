import React from 'react';
import { Link } from 'react-router-dom';
import SparkleBackground from '../components/SparkleBackground';

function Home() {
    return (
        <div className="relative min-h-screen text-slate-100 font-sans selection:bg-teal-500/30">

            {/* Animated BG */}
            <SparkleBackground />

            {/* Navigation */}
            <nav className="fixed w-full z-50 top-0 transition-all duration-300 bg-slate-900/50 backdrop-blur-md border-b border-white/10">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                    <div className="flex justify-between items-center h-20">
                        <Link to="/" className="flex items-center gap-2">
                            <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-teal-400 to-emerald-500 flex items-center justify-center">
                                <svg className="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                    <path d="M7 12c0-3.5 1.5-6 5-6s5 2.5 5 6v3c0 1.5-1.5 3-4 3l-1-2c-1-2-1-3-1-5M7 12v3c0 1.5 1.5 3 4 3l1-2" />
                                    <path d="M12 6V3" />
                                </svg>
                            </div>
                            <span className="text-xl font-bold tracking-tight text-white drop-shadow-sm">BreathSpiro</span>
                        </Link>

                        <div className="hidden md:flex items-center space-x-8">
                            <a href="#features" className="text-sm font-medium text-slate-300 hover:text-white transition-colors">Features</a>
                            <a href="#how" className="text-sm font-medium text-slate-300 hover:text-white transition-colors">How It Works</a>
                            <a href="#about" className="text-sm font-medium text-slate-300 hover:text-white transition-colors">About</a>
                        </div>

                        <div className="flex items-center gap-4">
                            <Link to="/login" className="text-sm font-medium text-slate-200 hover:text-white transition-colors hidden sm:block">
                                Log in
                            </Link>
                            <Link to="/signup" className="px-5 py-2.5 rounded-full bg-white text-slate-900 text-sm font-semibold hover:bg-slate-100 transition-all duration-300 shadow-[0_0_20px_rgba(255,255,255,0.1)] hover:shadow-[0_0_25px_rgba(255,255,255,0.2)] hover:-translate-y-0.5">
                                Download App
                            </Link>
                        </div>
                    </div>
                </div>
            </nav>

            {/* Hero Section */}
            <main className="relative pt-32 pb-16 sm:pt-40 sm:pb-24 lg:pb-32 overflow-hidden">
                <div className="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">

                    <div className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-white/5 border border-white/10 backdrop-blur-sm mb-8 animate-fade-in-up">
                        <span className="flex h-2 w-2 rounded-full bg-emerald-400 animate-pulse"></span>
                        <span className="text-xs font-medium text-slate-300 tracking-wide uppercase">Now Available on Android</span>
                    </div>

                    <h1 className="text-5xl sm:text-6xl lg:text-7xl font-extrabold tracking-tight text-white mb-8 drop-shadow-xl">
                        <span className="block mb-2">Breathe Better.</span>
                        <span className="block text-transparent bg-clip-text bg-gradient-to-r from-teal-400 via-emerald-400 to-sky-400">
                            Live Healthier.
                        </span>
                    </h1>

                    <p className="mt-4 max-w-2xl mx-auto text-lg sm:text-xl text-slate-300 leading-relaxed font-light mb-10">
                        A comprehensive pulmonary health platform designed to help you track respiratory training, strengthen lung capacity, and monitor daily progress with clinical precision.
                    </p>

                    <div className="flex flex-col sm:flex-row gap-4 justify-center items-center">
                        <Link to="/signup" className="w-full sm:w-auto px-8 py-4 rounded-full bg-gradient-to-r from-teal-500 to-emerald-500 text-white text-base font-semibold hover:from-teal-400 hover:to-emerald-400 transition-all duration-300 shadow-[0_0_30px_rgba(16,185,129,0.3)] hover:shadow-[0_0_40px_rgba(16,185,129,0.5)] hover:-translate-y-1">
                            Start Evaluation
                        </Link>
                        <a href="#features" className="w-full sm:w-auto px-8 py-4 rounded-full bg-white/5 border border-white/10 text-white text-base font-semibold hover:bg-white/10 backdrop-blur-sm transition-all duration-300">
                            Explore the Platform
                        </a>
                    </div>

                </div>

                {/* Feature Grid */}
                <div id="features" className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-32 relative z-10">
                    <div className="text-center mb-16">
                        <h2 className="text-3xl font-bold text-white mb-4">Structured Respiratory Focus</h2>
                        <p className="text-slate-400 max-w-2xl mx-auto">Every feature is built on clear, explainable logic to give you unparalleled control over your pulmonary health profile.</p>
                    </div>

                    <div className="grid md:grid-cols-3 gap-6">

                        <div className="p-8 rounded-3xl bg-white/5 border border-white/10 backdrop-blur-md hover:bg-white/10 transition-colors group">
                            <div className="w-12 h-12 rounded-xl bg-teal-500/20 flex items-center justify-center mb-6 group-hover:scale-110 transition-transform">
                                <svg className="w-6 h-6 text-teal-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M13 10V3L4 14h7v7l9-11h-7z" /></svg>
                            </div>
                            <h3 className="text-xl font-semibold text-white mb-3">Targeted Training</h3>
                            <p className="text-slate-400 leading-relaxed text-sm">Customized spirometer training cycles with real-time visual feedback to actively improve lung volume and strength.</p>
                        </div>

                        <div className="p-8 rounded-3xl bg-white/5 border border-white/10 backdrop-blur-md hover:bg-white/10 transition-colors group">
                            <div className="w-12 h-12 rounded-xl bg-blue-500/20 flex items-center justify-center mb-6 group-hover:scale-110 transition-transform">
                                <svg className="w-6 h-6 text-blue-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" /></svg>
                            </div>
                            <h3 className="text-xl font-semibold text-white mb-3">Explainable Metrics</h3>
                            <p className="text-slate-400 leading-relaxed text-sm">Transparent scoring across Dyspnea limits, Borg scales, and muscle strength assessments with clinical breakdowns.</p>
                        </div>

                        <div className="p-8 rounded-3xl bg-white/5 border border-white/10 backdrop-blur-md hover:bg-white/10 transition-colors group">
                            <div className="w-12 h-12 rounded-xl bg-purple-500/20 flex items-center justify-center mb-6 group-hover:scale-110 transition-transform">
                                <svg className="w-6 h-6 text-purple-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" /></svg>
                            </div>
                            <h3 className="text-xl font-semibold text-white mb-3">Secure Synchronization</h3>
                            <p className="text-slate-400 leading-relaxed text-sm">Your robust profile securely synchronizes physiological history using structured Django infrastructure.</p>
                        </div>

                    </div>
                </div>

                {/* How It Works Section */}
                <div id="how" className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-32 relative z-10">
                    <div className="text-center mb-16">
                        <h2 className="text-3xl font-bold text-white mb-4">How It Works</h2>
                        <p className="text-slate-400 max-w-2xl mx-auto">Getting started with BreathSpiro is simple. Follow our clinical onboarding, start tracking daily, and see your lung capacity improve.</p>
                    </div>

                    <div className="grid md:grid-cols-3 gap-8 text-center">
                        <div>
                            <div className="text-5xl font-black text-teal-500/20 mb-4">01</div>
                            <h3 className="text-xl font-bold text-white mb-2">Complete Profile</h3>
                            <p className="text-slate-400 text-sm">Fill out the clinical 8-step medical questionnaire to establish your baseline health.</p>
                        </div>
                        <div>
                            <div className="text-5xl font-black text-blue-500/20 mb-4">02</div>
                            <h3 className="text-xl font-bold text-white mb-2">Daily Training</h3>
                            <p className="text-slate-400 text-sm">Follow the guided 10-cycle breathing engine to exercise your respiratory system.</p>
                        </div>
                        <div>
                            <div className="text-5xl font-black text-purple-500/20 mb-4">03</div>
                            <h3 className="text-xl font-bold text-white mb-2">Track Progress</h3>
                            <p className="text-slate-400 text-sm">Review your advanced analytics and performance metrics over time on your dashboard.</p>
                        </div>
                    </div>
                </div>

                {/* About Section */}
                <div id="about" className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-32 mb-20 relative z-10">
                    <div className="bg-gradient-to-br from-teal-900/30 to-slate-900/50 border border-white/10 rounded-3xl p-10 sm:p-16 text-center backdrop-blur-md">
                        <h2 className="text-3xl font-bold text-white mb-6">About BreathSpiro</h2>
                        <p className="text-slate-300 max-w-3xl mx-auto leading-relaxed text-lg mb-8">
                            BreathSpiro is a medical-grade pulmonary evaluation and training platform. We bridge the gap between clinical assessments and at-home respiratory therapy. Inspired by traditional spirometry, we bring advanced rhythmic training to your fingertips.
                        </p>
                        <Link to="/signup" className="inline-flex items-center gap-2 px-8 py-4 rounded-full bg-white text-slate-900 font-bold hover:bg-slate-200 transition-colors">
                            Get Started Now
                            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M17 8l4 4m0 0l-4 4m4-4H3" /></svg>
                        </Link>
                    </div>
                </div>

            </main>

        </div>
    );
}

export default Home;
