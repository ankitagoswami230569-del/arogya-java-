import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaHeartbeat, FaEnvelope, FaLock, FaEye, FaEyeSlash } from 'react-icons/fa';
import { authAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';

/**
 * Login page — authenticates user and stores JWT token.
 */
const Login = () => {
  const [form, setForm] = useState({ email: '', password: '' });
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await authAPI.login(form);
      login(res.data);
      toast.success(`Welcome back, ${res.data.name}!`);
      navigate('/dashboard');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Invalid email or password');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-card">
        {/* Logo */}
        <div className="text-center mb-4">
          <FaHeartbeat size={48} color="#6c63ff" />
          <h2 className="fw-bold mt-2" style={{ color: '#6c63ff' }}>AROGYA</h2>
          <p className="text-muted">Mental Health Support System</p>
        </div>

        <h5 className="fw-semibold mb-4">Sign In to Your Account</h5>

        <form onSubmit={handleSubmit}>
          {/* Email */}
          <div className="mb-3">
            <label className="form-label fw-semibold">Email Address</label>
            <div className="input-group">
              <span className="input-group-text"><FaEnvelope color="#6c63ff" /></span>
              <input
                type="email" name="email" className="form-control"
                placeholder="your@email.com" value={form.email}
                onChange={handleChange} required
              />
            </div>
          </div>

          {/* Password */}
          <div className="mb-4">
            <label className="form-label fw-semibold">Password</label>
            <div className="input-group">
              <span className="input-group-text"><FaLock color="#6c63ff" /></span>
              <input
                type={showPassword ? 'text' : 'password'} name="password"
                className="form-control" placeholder="••••••••"
                value={form.password} onChange={handleChange} required
              />
              <button type="button" className="input-group-text bg-white border-start-0"
                onClick={() => setShowPassword(!showPassword)}>
                {showPassword ? <FaEyeSlash /> : <FaEye />}
              </button>
            </div>
          </div>

          <button type="submit" className="btn btn-arogya w-100 py-2" disabled={loading}>
            {loading ? <span className="spinner-border spinner-border-sm me-2" /> : null}
            {loading ? 'Signing In...' : 'Sign In'}
          </button>
        </form>

        <div className="text-center mt-3">
          <Link to="/forgot-password" className="text-muted small">Forgot Password?</Link>
        </div>

        <hr />
        <p className="text-center text-muted mb-0">
          Don't have an account?{' '}
          <Link to="/register" className="fw-semibold" style={{ color: '#6c63ff' }}>Register</Link>
        </p>
      </div>
    </div>
  );
};

export default Login;
