import React, { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import SparkleBackground from '../components/SparkleBackground';
import { API_BASE } from '../api';

export default function ProfileSettings() {
    const navigate = useNavigate();
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [message, setMessage] = useState('');
    const [formData, setFormData] = useState({
        // Basic Info
        name: '',
        age: '',
        gender: 'Male',
        height: '',
        weight: '',
        // Respiratory
        condition: '',
        smoking_status: 'Never Smoked',
        pack_years: 0,
        baseline_hold_time_sec: '',
        // Clinical Vitals
        spo2_level: '',
        respiratory_rate: '',
        dyspnea_score: 0,
        dyspnea_description: 'Not troubled with breathlessness except with strenuous exercise.',
        // Muscle Strength
        muscle_strength_level: 'Normal',
        mip_value: '',
        mep_value: ''
    });

    useEffect(() => {
        const storedUser = localStorage.getItem('user');
        if (!storedUser) {
            navigate('/login');
            return;
        }
        const parsedUser = JSON.parse(storedUser);

        // Fetch latest profile data from Django
        fetch(`${API_BASE}/api/user-count/`)
            .then(res => res.json())
            .then(data => {
                if (data && data.users) {
                    const latest = data.users.filter(u => u.username === parsedUser.username).pop();
                    if (latest) {
                        setFormData({
                            name: latest.name || '',
                            age: latest.age || '',
                            gender: latest.gender || 'Male',
                            height: latest.height || '',
                            weight: latest.weight || '',
                            condition: latest.condition || '',
                            smoking_status: latest.smoking_status || 'Never Smoked',
                            pack_years: latest.pack_years || 0,
                            baseline_hold_time_sec: latest.baseline_hold_time_sec || '',
                            spo2_level: latest.spo2_level || '',
                            respiratory_rate: latest.respiratory_rate || '',
                            dyspnea_score: latest.dyspnea_score || 0,
                            dyspnea_description: latest.dyspnea_description || '',
                            muscle_strength_level: latest.muscle_strength_level || 'Normal',
                            mip_value: latest.mip_value || '',
                            mep_value: latest.mep_value || ''
                        });
                    }
                }
                setLoading(false);
            })
            .catch(err => {
                console.error(err);
                setLoading(false);
            });
    }, [navigate]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({ ...prev, [name]: value }));
    };

    const handleSave = async (e) => {
        e.preventDefault();
        setSaving(true);
        setMessage('');

        const storedUser = JSON.parse(localStorage.getItem('user'));

        try {
            const response = await fetch(`${API_BASE}/api/users/`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'ngrok-skip-browser-warning': 'true' },
                body: JSON.stringify({
                    device_id: storedUser.device_id,
                    username: storedUser.username,
                    ...formData
                })
            });

            if (response.ok) {
                setMessage('Profile updated successfully!');
                setTimeout(() => setMessage(''), 3000);
            } else {
                setMessage('Error updating profile.');
            }
        } catch (err) {
            setMessage('Network error.');
        } finally {
            setSaving(false);
        }
    };

    if (loading) return null;

    return (
        <div className="relative min-h-screen text-slate-100 font-sans pb-20">
            <SparkleBackground />

            <nav className="fixed w-full z-50 top-0 bg-slate-900/80 backdrop-blur-md border-b border-white/10">
                <div className="max-w-5xl mx-auto px-4 sm:px-6 h-16 flex justify-between items-center">
                    <Link to="/dashboard" className="flex items-center gap-2 text-white/70 hover:text-white transition-colors">
                        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" /></svg>
                        Back to Dashboard
                    </Link>
                    <h2 className="text-xl font-bold text-white">Medical Profile</h2>
                    <div className="w-20"></div> {/* Spacer */}
                </div>
            </nav>

            <main className="pt-28 px-4 max-w-4xl mx-auto">
                <form onSubmit={handleSave} className="space-y-8">

                    {/* Section 1: Clinical Demographics */}
                    <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-2xl p-6 sm:p-8">
                        <div className="flex items-center gap-3 mb-6 border-b border-white/10 pb-4">
                            <div className="w-10 h-10 rounded-xl bg-teal-500/20 flex items-center justify-center text-teal-400">
                                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" /></svg>
                            </div>
                            <div>
                                <h3 className="text-xl font-bold text-white">Clinical Demographics</h3>
                                <p className="text-slate-400 text-sm">Personal details and physical measurements.</p>
                            </div>
                        </div>

                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
                            <div className="sm:col-span-2">
                                <label className="block text-sm font-medium text-slate-300 mb-2">Full Name</label>
                                <input type="text" name="name" value={formData.name} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all" />
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">Age (Years)</label>
                                <input type="number" name="age" value={formData.age} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all" />
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">Gender</label>
                                <select name="gender" value={formData.gender} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all">
                                    <option value="Male">Male</option>
                                    <option value="Female">Female</option>
                                    <option value="Other">Other</option>
                                </select>
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">Height (cm)</label>
                                <input type="number" step="0.1" name="height" value={formData.height} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all" />
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">Weight (kg)</label>
                                <input type="number" step="0.1" name="weight" value={formData.weight} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all" />
                            </div>
                        </div>
                    </div>

                    {/* Section 2: Respiratory Status */}
                    <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-2xl p-6 sm:p-8">
                        <div className="flex items-center gap-3 mb-6 border-b border-white/10 pb-4">
                            <div className="w-10 h-10 rounded-xl bg-blue-500/20 flex items-center justify-center text-blue-400">
                                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M19.428 15.428a2 2 0 00-1.022-.547l-2.387-.477a6 6 0 00-3.86.517l-.691.31a2 2 0 00-1.066 1.189 7.502 7.502 0 01-1.317 2.098c-.8.8-2.147.607-2.673-.404l-.193-.371a10 10 0 01-.32-3.645l.193-1.877c.18-1.74.344-3.486.504-5.232l.067-.738a2 2 0 00-.542-1.579l-.36-.36a5.001 5.001 0 011.082-7.583" /></svg>
                            </div>
                            <div>
                                <h3 className="text-xl font-bold text-white">Respiratory Status</h3>
                                <p className="text-slate-400 text-sm">Chronic conditions and baseline assessment.</p>
                            </div>
                        </div>

                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">Main Condition</label>
                                <select name="condition" value={formData.condition} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all">
                                    <option value="">Select Condition</option>
                                    <option value="COPD">COPD</option>
                                    <option value="Asthma">Asthma</option>
                                    <option value="Post-COVID">Post-COVID</option>
                                    <option value="Normal">Normal / Fitness</option>
                                </select>
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">Baseline Hold Time (s)</label>
                                <input type="number" name="baseline_hold_time_sec" value={formData.baseline_hold_time_sec} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all" placeholder="Baseline BH" />
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">Smoking Status</label>
                                <select name="smoking_status" value={formData.smoking_status} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all">
                                    <option value="Never Smoked">Never Smoked</option>
                                    <option value="Ex-Smoker">Ex-Smoker</option>
                                    <option value="Current Smoker">Current Smoker</option>
                                </select>
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">Pack Years</label>
                                <input type="number" step="0.1" name="pack_years" value={formData.pack_years} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all" />
                            </div>
                        </div>
                    </div>

                    {/* Section 3: Clinical Vitals & Strength */}
                    <div className="bg-white/5 border border-white/10 backdrop-blur-xl rounded-2xl p-6 sm:p-8">
                        <div className="flex items-center gap-3 mb-6 border-b border-white/10 pb-4">
                            <div className="w-10 h-10 rounded-xl bg-emerald-500/20 flex items-center justify-center text-emerald-400">
                                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" /></svg>
                            </div>
                            <div>
                                <h3 className="text-xl font-bold text-white">Clinical Vitals & Strength</h3>
                                <p className="text-slate-400 text-sm">Vital signs and muscle performance data.</p>
                            </div>
                        </div>

                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">SpO2 Level (%)</label>
                                <input type="number" name="spo2_level" value={formData.spo2_level} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all" placeholder="Oxygen Saturation" />
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">Respiratory Rate (bpm)</label>
                                <input type="number" name="respiratory_rate" value={formData.respiratory_rate} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all" placeholder="Breaths per min" />
                            </div>

                            <div className="sm:col-span-2 border-t border-white/5 pt-4">
                                <label className="block text-sm font-medium text-slate-300 mb-2">Muscle Strength Level</label>
                                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                                    {['Poor', 'Fair', 'Normal', 'Excellent'].map(level => (
                                        <button
                                            key={level}
                                            type="button"
                                            onClick={() => setFormData(prev => ({ ...prev, muscle_strength_level: level }))}
                                            className={`py-2.5 rounded-xl border transition-all ${formData.muscle_strength_level === level
                                                ? 'bg-emerald-500 border-emerald-500 text-white'
                                                : 'bg-white/5 border-white/10 text-white hover:bg-white/10'}`}
                                        >
                                            {level}
                                        </button>
                                    ))}
                                </div>
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">MIP Value (cmH2O)</label>
                                <input type="number" name="mip_value" value={formData.mip_value} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all" />
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-slate-300 mb-2">MEP Value (cmH2O)</label>
                                <input type="number" name="mep_value" value={formData.mep_value} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50 transition-all" />
                            </div>
                        </div>
                    </div>

                    <div className="flex flex-col items-center gap-4">
                        {message && (
                            <div className={`px-6 py-3 rounded-full text-sm font-medium animate-bounce ${message.includes('success') ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30' : 'bg-red-500/20 text-red-400 border border-red-500/30'}`}>
                                {message}
                            </div>
                        )}
                        <button
                            type="submit"
                            disabled={saving}
                            className="w-full sm:w-80 py-4 rounded-2xl bg-gradient-to-r from-teal-500 to-emerald-500 text-white font-bold text-lg hover:shadow-[0_0_30px_rgba(16,185,129,0.4)] hover:-translate-y-1 transition-all disabled:opacity-50 disabled:cursor-not-allowed"
                        >
                            {saving ? 'Syncing Records...' : 'Update Medical Record'}
                        </button>
                    </div>

                </form>
            </main>
        </div>
    );
}
