import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function BasicProfile() {
    const navigate = useNavigate();
    const [formData, setFormData] = useState({
        age: '',
        gender: 'Male',
        height: '',
        weight: ''
    });

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handleNext = async (e) => {
        e.preventDefault();

        const storedUser = JSON.parse(localStorage.getItem('user'));
        if (!storedUser) return navigate('/login');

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
                navigate('/diagnosis');
            }
        } catch (err) {
            console.error(err);
        }
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans flex items-center justify-center px-4 py-12">
            <SparkleBackground />

            <div className="w-full max-w-md bg-white/5 border border-white/10 backdrop-blur-xl rounded-3xl p-8 shadow-2xl">
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-teal-500/20 mb-4">
                        <span className="text-teal-400 font-bold text-xl">1</span>
                    </div>
                    <h2 className="text-3xl font-bold text-white mb-2">Basic Profile</h2>
                    <p className="text-slate-400 text-sm">Let's start with your physical measurements.</p>
                </div>

                <form onSubmit={handleNext} className="space-y-4">
                    <div className="grid grid-cols-2 gap-4">
                        <div>
                            <label className="block text-sm font-medium text-slate-300 mb-1.5">Age</label>
                            <input type="number" name="age" required value={formData.age} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50" placeholder="Years" />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-slate-300 mb-1.5">Gender</label>
                            <select name="gender" value={formData.gender} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50">
                                <option value="Male">Male</option>
                                <option value="Female">Female</option>
                                <option value="Other">Other</option>
                            </select>
                        </div>
                    </div>

                    <div className="grid grid-cols-2 gap-4">
                        <div>
                            <label className="block text-sm font-medium text-slate-300 mb-1.5">Height (cm)</label>
                            <input type="number" step="0.1" name="height" required value={formData.height} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50" placeholder="170.0" />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-slate-300 mb-1.5">Weight (kg)</label>
                            <input type="number" step="0.1" name="weight" required value={formData.weight} onChange={handleChange} className="w-full bg-slate-900/50 border border-white/10 rounded-xl px-4 py-3 text-white focus:ring-2 focus:ring-teal-500/50" placeholder="70.5" />
                        </div>
                    </div>

                    <button type="submit" className="w-full py-3.5 mt-6 rounded-xl bg-gradient-to-r from-teal-500 to-emerald-500 text-white font-semibold hover:-translate-y-0.5 transition-all shadow-lg">
                        Save & Continue
                    </button>
                </form>

                {/* Progress Bar */}
                <div className="mt-8 h-1.5 w-full bg-slate-800 rounded-full overflow-hidden">
                    <div className="h-full bg-teal-500 w-[14%] rounded-full"></div>
                </div>
            </div>
        </div>
    );
}
