import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { ToastContainer } from 'react-toastify';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './routes/ProtectedRoute';

// Pages
import Login from './pages/Login';
import Register from './pages/Register';
import ForgotPassword from './pages/ForgotPassword';
import Dashboard from './pages/Dashboard';
import MoodTracker from './pages/MoodTracker';
import Assessment from './pages/Assessment';
import Appointments from './pages/Appointments';
import Counselors from './pages/Counselors';
import Community from './pages/Community';
import Wellness from './pages/Wellness';
import Profile from './pages/Profile';
import Chatbot from './pages/Chatbot';
import NotFound from './pages/NotFound';

/**
 * AROGYA App — main router configuration.
 * Protected routes require authentication.
 * Role-based routes restrict access by user role.
 */
function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          {/* Public Routes */}
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/forgot-password" element={<ForgotPassword />} />

          {/* Protected Routes — require authentication */}
          <Route path="/dashboard" element={
            <ProtectedRoute><Dashboard /></ProtectedRoute>
          } />
          <Route path="/mood" element={
            <ProtectedRoute allowedRoles={['USER', 'COUNSELOR']}><MoodTracker /></ProtectedRoute>
          } />
          <Route path="/assessment" element={
            <ProtectedRoute allowedRoles={['USER', 'COUNSELOR']}><Assessment /></ProtectedRoute>
          } />
          <Route path="/appointments" element={
            <ProtectedRoute><Appointments /></ProtectedRoute>
          } />
          <Route path="/counselors" element={
            <ProtectedRoute><Counselors /></ProtectedRoute>
          } />
          <Route path="/community" element={
            <ProtectedRoute><Community /></ProtectedRoute>
          } />
          <Route path="/wellness" element={
            <ProtectedRoute><Wellness /></ProtectedRoute>
          } />

          {/* Profile */}
          <Route path="/profile" element={
            <ProtectedRoute><Profile /></ProtectedRoute>
          } />

          {/* AI Chatbot */}
          <Route path="/chatbot" element={
            <ProtectedRoute><Chatbot /></ProtectedRoute>
          } />

          {/* Admin Route */}
          <Route path="/admin" element={
            <ProtectedRoute allowedRoles={['ADMIN']}><Dashboard /></ProtectedRoute>
          } />

          {/* Default redirect */}
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </Router>

      {/* Toast notifications */}
      <ToastContainer
        position="top-right"
        autoClose={3000}
        hideProgressBar={false}
        newestOnTop
        closeOnClick
        pauseOnHover
        theme="light"
      />
    </AuthProvider>
  );
}

export default App;
