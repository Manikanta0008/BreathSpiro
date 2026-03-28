import React from 'react';
import { HashRouter, Routes, Route } from 'react-router-dom';
import Home from './pages/Home';
import Login from './pages/Login';
import Signup from './pages/Signup';
import ForgotPassword from './pages/ForgotPassword';
import Settings from './pages/Settings';
import Dashboard from './pages/Dashboard';
import BasicProfile from './pages/onboarding/BasicProfile';
import Diagnosis from './pages/onboarding/Diagnosis';
import SmokingHistory from './pages/onboarding/SmokingHistory';
import RespiratoryRate from './pages/onboarding/RespiratoryRate';
import SpO2 from './pages/onboarding/SpO2';
import DyspneaScore from './pages/onboarding/DyspneaScore';
import MuscleStrength from './pages/onboarding/MuscleStrength';
import BaselineAssessment from './pages/onboarding/BaselineAssessment';
import StartTraining from './pages/training/StartTraining';
import GuidedBreathing from './pages/training/GuidedBreathing';
import SessionSummary from './pages/training/SessionSummary';
import RecentSessions from './pages/analytics/RecentSessions';
import PerformanceAnalysis from './pages/analytics/PerformanceAnalysis';
import Progress from './pages/analytics/Progress';
import ExportReport from './pages/analytics/ExportReport';
import ProfileSettings from './pages/ProfileSettings';

function App() {
  return (
    <HashRouter>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />

        {/* Onboarding Flow */}
        <Route path="/basic-profile" element={<BasicProfile />} />
        <Route path="/diagnosis" element={<Diagnosis />} />
        <Route path="/smoking-history" element={<SmokingHistory />} />
        <Route path="/respiratory-rate" element={<RespiratoryRate />} />
        <Route path="/spo2" element={<SpO2 />} />
        <Route path="/dyspnea-score" element={<DyspneaScore />} />
        <Route path="/muscle-strength" element={<MuscleStrength />} />
        <Route path="/baseline-hold" element={<BaselineAssessment />} />

        {/* Training Flow */}
        <Route path="/training/start" element={<StartTraining />} />
        <Route path="/training/active" element={<GuidedBreathing />} />
        <Route path="/training/summary" element={<SessionSummary />} />

        {/* Analytics & Settings */}
        <Route path="/analytics/history" element={<RecentSessions />} />
        <Route path="/analytics/performance" element={<PerformanceAnalysis />} />
        <Route path="/analytics/progress" element={<Progress />} />
        <Route path="/analytics/export" element={<ExportReport />} />
        <Route path="/settings" element={<Settings />} />
        <Route path="/profile-settings" element={<ProfileSettings />} />

        {/* Protected Dashboard */}
        <Route path="/dashboard" element={<Dashboard />} />
      </Routes>
    </HashRouter>
  );
}

export default App;
