import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import SparkleBackground from '../../components/SparkleBackground';
import { API_BASE } from '../../api';

export default function ExportReport() {
    const navigate = useNavigate();
    const [sessions, setSessions] = useState([]);
    const [userProfile, setUserProfile] = useState(null);
    const [isGenerating, setIsGenerating] = useState(false);

    useEffect(() => {
        const storedUser = localStorage.getItem('user');
        if (!storedUser) return navigate('/login');
        const parsedUser = JSON.parse(storedUser);
        setUserProfile(parsedUser);

        fetch(`${API_BASE}/api/sessions/`)
            .then(res => res.json())
            .then(data => {
                if (data && data.sessions) {
                    const userSessions = data.sessions
                        .filter(s => s.username === parsedUser.username)
                        .sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
                    setSessions(userSessions);
                }
            })
            .catch(err => console.error(err));
    }, [navigate]);

    const generatePDF = () => {
        setIsGenerating(true);

        // Build a printable HTML document
        const totalSessions = sessions.length;
        const totalDuration = sessions.reduce((acc, s) => acc + s.duration_sec, 0);
        const avgScore = totalSessions > 0
            ? Math.round(sessions.reduce((acc, s) => acc + (s.total_cycles > 0 ? (s.completed_cycles / s.total_cycles) * 100 : 0), 0) / totalSessions)
            : 0;
        const totalCyclesCompleted = sessions.reduce((acc, s) => acc + s.completed_cycles, 0);

        const sessionsHTML = sessions.slice(0, 50).map((s, i) => {
            const date = new Date(s.timestamp).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
            const score = s.total_cycles > 0 ? Math.round((s.completed_cycles / s.total_cycles) * 100) : 0;
            const durMin = Math.floor(s.duration_sec / 60);
            const durSec = s.duration_sec % 60;
            return `<tr style="border-bottom:1px solid #e2e8f0;">
                <td style="padding:10px 12px;color:#64748b;">${i + 1}</td>
                <td style="padding:10px 12px;">${date}</td>
                <td style="padding:10px 12px;">${s.completed_cycles}/${s.total_cycles}</td>
                <td style="padding:10px 12px;">${durMin}m ${durSec}s</td>
                <td style="padding:10px 12px;font-weight:700;color:${score >= 80 ? '#10b981' : score >= 50 ? '#f59e0b' : '#ef4444'}">${score}%</td>
            </tr>`;
        }).join('');

        const htmlContent = `
        <!DOCTYPE html>
        <html>
        <head>
            <title>BreathSpiro Training Report</title>
            <style>
                @import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&display=swap');
                * { margin: 0; padding: 0; box-sizing: border-box; }
                body { font-family: 'Inter', sans-serif; background: #fff; color: #1e293b; padding: 40px; }
                .header { text-align: center; margin-bottom: 40px; border-bottom: 3px solid #10b981; padding-bottom: 20px; }
                .header h1 { font-size: 28px; color: #0f172a; margin-bottom: 4px; }
                .header p { color: #64748b; font-size: 14px; }
                .patient-info { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 12px; padding: 20px; margin-bottom: 30px; display: flex; justify-content: space-between; }
                .patient-info div { }
                .patient-info .label { color: #94a3b8; font-size: 12px; text-transform: uppercase; letter-spacing: 1px; margin-bottom: 4px; }
                .patient-info .value { font-size: 18px; font-weight: 700; color: #0f172a; }
                .stats-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 30px; }
                .stat-card { background: #f0fdf4; border: 1px solid #bbf7d0; border-radius: 12px; padding: 20px; text-align: center; }
                .stat-card .number { font-size: 28px; font-weight: 800; color: #059669; }
                .stat-card .label { color: #64748b; font-size: 12px; margin-top: 4px; }
                table { width: 100%; border-collapse: collapse; margin-top: 10px; }
                th { background: #f1f5f9; padding: 12px; text-align: left; font-size: 13px; color: #475569; text-transform: uppercase; letter-spacing: 0.5px; }
                td { font-size: 14px; color: #334155; }
                .footer { text-align: center; margin-top: 40px; padding-top: 20px; border-top: 2px solid #e2e8f0; color: #94a3b8; font-size: 12px; }
                @media print { body { padding: 20px; } }
            </style>
        </head>
        <body>
            <div class="header">
                <h1>🫁 BreathSpiro Training Report</h1>
                <p>Respiratory Muscle Training Progress Report</p>
            </div>

            <div class="patient-info">
                <div>
                    <div class="label">Patient Name</div>
                    <div class="value">${userProfile?.name || userProfile?.username || 'N/A'}</div>
                </div>
                <div>
                    <div class="label">Username</div>
                    <div class="value">${userProfile?.username || 'N/A'}</div>
                </div>
                <div>
                    <div class="label">Report Date</div>
                    <div class="value">${new Date().toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })}</div>
                </div>
            </div>

            <div class="stats-grid">
                <div class="stat-card">
                    <div class="number">${totalSessions}</div>
                    <div class="label">Total Sessions</div>
                </div>
                <div class="stat-card">
                    <div class="number">${Math.floor(totalDuration / 60)}</div>
                    <div class="label">Total Minutes</div>
                </div>
                <div class="stat-card">
                    <div class="number">${totalCyclesCompleted}</div>
                    <div class="label">Cycles Completed</div>
                </div>
                <div class="stat-card">
                    <div class="number">${avgScore}%</div>
                    <div class="label">Avg Completion</div>
                </div>
            </div>

            <h2 style="font-size:18px;margin-bottom:12px;color:#0f172a;">Session History</h2>
            <table>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Date</th>
                        <th>Cycles</th>
                        <th>Duration</th>
                        <th>Score</th>
                    </tr>
                </thead>
                <tbody>
                    ${sessionsHTML || '<tr><td colspan="5" style="padding:20px;text-align:center;color:#94a3b8;">No sessions recorded yet</td></tr>'}
                </tbody>
            </table>

            <div class="footer">
                <p>Generated by BreathSpiro Platform • ${new Date().toLocaleString('en-IN')}</p>
                <p style="margin-top:4px;">This report is for medical reference only. Consult your healthcare provider for interpretation.</p>
            </div>
        </body>
        </html>`;

        // Open in a new window and trigger print (save as PDF)
        const printWindow = window.open('', '_blank');
        printWindow.document.write(htmlContent);
        printWindow.document.close();
        printWindow.focus();
        setTimeout(() => {
            printWindow.print();
            setIsGenerating(false);
        }, 500);
    };

    return (
        <div className="relative min-h-screen text-slate-100 font-sans pb-12">
            <SparkleBackground />
            <div className="pt-24 px-4 sm:px-6 lg:px-8 max-w-3xl mx-auto relative z-10">
                <div className="flex justify-between items-center mb-10">
                    <div>
                        <h1 className="text-3xl font-bold text-white mb-2">Export Report</h1>
                        <p className="text-slate-400 text-sm">Download your training data as a PDF to share with your doctor.</p>
                    </div>
                    <button onClick={() => navigate('/dashboard')} className="px-5 py-2.5 rounded-xl bg-white/10 hover:bg-white/20 text-white text-sm font-medium transition-colors border border-white/20">
                        Back
                    </button>
                </div>

                {/* Preview Card */}
                <div className="bg-slate-900/40 border border-white/5 rounded-3xl p-8 backdrop-blur-md mb-8">
                    <div className="flex items-center gap-4 mb-6">
                        <div className="w-14 h-14 rounded-2xl bg-gradient-to-br from-emerald-400 to-teal-500 flex items-center justify-center text-2xl">📄</div>
                        <div>
                            <h2 className="text-xl font-bold text-white">Training Progress Report</h2>
                            <p className="text-slate-400 text-sm">Complete summary of your respiratory training</p>
                        </div>
                    </div>

                    <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 mb-8">
                        <div className="bg-white/5 rounded-xl p-4 text-center">
                            <div className="text-2xl font-black text-white">{sessions.length}</div>
                            <div className="text-xs text-slate-400 mt-1">Sessions</div>
                        </div>
                        <div className="bg-white/5 rounded-xl p-4 text-center">
                            <div className="text-2xl font-black text-white">{Math.floor(sessions.reduce((a, s) => a + s.duration_sec, 0) / 60)}</div>
                            <div className="text-xs text-slate-400 mt-1">Total Min</div>
                        </div>
                        <div className="bg-white/5 rounded-xl p-4 text-center">
                            <div className="text-2xl font-black text-white">{sessions.reduce((a, s) => a + s.completed_cycles, 0)}</div>
                            <div className="text-xs text-slate-400 mt-1">Cycles</div>
                        </div>
                        <div className="bg-white/5 rounded-xl p-4 text-center">
                            <div className="text-2xl font-black text-emerald-400">
                                {sessions.length > 0
                                    ? Math.round(sessions.reduce((a, s) => a + (s.total_cycles > 0 ? (s.completed_cycles / s.total_cycles) * 100 : 0), 0) / sessions.length)
                                    : 0}%
                            </div>
                            <div className="text-xs text-slate-400 mt-1">Avg Score</div>
                        </div>
                    </div>

                    <button
                        onClick={generatePDF}
                        disabled={isGenerating}
                        className="w-full py-4 rounded-xl font-bold bg-gradient-to-r from-emerald-500 to-teal-500 text-white hover:shadow-[0_0_25px_rgba(16,185,129,0.4)] hover:-translate-y-1 transition-all disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-3 text-lg"
                    >
                        {isGenerating ? (
                            <>
                                <svg className="w-5 h-5 animate-spin" fill="none" viewBox="0 0 24 24"><circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle><path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
                                Generating...
                            </>
                        ) : (
                            <>
                                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" /></svg>
                                Download PDF Report
                            </>
                        )}
                    </button>
                </div>

                <p className="text-center text-slate-500 text-sm">
                    💡 Tip: The PDF will open in a new tab. Use your browser's "Save as PDF" option in the print dialog.
                </p>
            </div>
        </div>
    );
}
