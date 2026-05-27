import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaHeartbeat, FaEnvelope } from 'react-icons/fa';
import { authAPI } from '../services/api';

const ForgotPassword = () => {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [sent, setSent] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await authAPI.forgotPassword({ email });
      setSent(true);
      toast.success('Temporary password sent to your email!');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Email not found');
    } finally { setLoading(false); }
  };

  return (
    <div className="auth-container">
      <div className="auth-card">
        <div className="text-center mb-4">
          <FaHeartbeat size={40} color="#6c63ff" />
          <h2 className="fw-bold mt-2" style={{ color: '#6c63ff' }}>AROGYA</h2>
        </div>

        {sent ? (
          <div className="text-center">
            <div className="text-success fs-1 mb-3">✅</div>
            <h5 className="fw-semibold">Check Your Email</h5>
            <p className="text-muted">A temporary password has been sent to <strong>{email}</strong></p>
            <Link to="/login" className="btn btn-arogya mt-2">Back to Login</Link>
          </div>
        ) : (
          <>
            <h5 className="fw-semibold mb-1">Forgot Password?</h5>
            <p className="text-muted mb-4">Enter your email and we'll send a temporary password.</p>
            <form onSubmit={handleSubmit}>
              <div className="mb-4">
                <label className="form-label fw-semibold">Email Address</label>
                <div className="input-group">
                  <span className="input-group-text"><FaEnvelope color="#6c63ff" /></span>
                  <input type="email" className="form-control" placeholder="your@email.com"
                    value={email} onChange={e => setEmail(e.target.value)} required />
                </div>
              </div>
              <button type="submit" className="btn btn-arogya w-100" disabled={loading}>
                {loading ? <span className="spinner-border spinner-border-sm me-2" /> : null}
                Send Reset Email
              </button>
            </form>
            <div className="text-center mt-3">
              <Link to="/login" className="text-muted small">Back to Login</Link>
            </div>
          </>
        )}
      </div>
    </div>
  );
};

export default ForgotPassword;
