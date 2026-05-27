import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaHeartbeat } from 'react-icons/fa';
import { authAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';

/**
 * Registration page — creates a new user account.
 */
const Register = () => {
  const [form, setForm] = useState({
    name: '', email: '', password: '', age: '', gender: 'MALE', role: 'USER'
  });
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await authAPI.register({ ...form, age: parseInt(form.age) });
      login(res.data);
      toast.success('Registration successful! Welcome to AROGYA 🌿');
      navigate('/dashboard');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Registration failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-card" style={{ maxWidth: 500 }}>
        <div className="text-center mb-4">
          <FaHeartbeat size={40} color="#6c63ff" />
          <h2 className="fw-bold mt-2" style={{ color: '#6c63ff' }}>Join AROGYA</h2>
          <p className="text-muted">Start your mental wellness journey</p>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="row g-3">
            <div className="col-12">
              <label className="form-label fw-semibold">Full Name</label>
              <input type="text" name="name" className="form-control"
                placeholder="Your full name" value={form.name} onChange={handleChange} required />
            </div>

            <div className="col-12">
              <label className="form-label fw-semibold">Email Address</label>
              <input type="email" name="email" className="form-control"
                placeholder="your@email.com" value={form.email} onChange={handleChange} required />
            </div>

            <div className="col-12">
              <label className="form-label fw-semibold">Password</label>
              <input type="password" name="password" className="form-control"
                placeholder="Min 6 characters" value={form.password} onChange={handleChange} required minLength={6} />
            </div>

            <div className="col-6">
              <label className="form-label fw-semibold">Age</label>
              <input type="number" name="age" className="form-control"
                placeholder="Age" value={form.age} onChange={handleChange} min={13} max={120} />
            </div>

            <div className="col-6">
              <label className="form-label fw-semibold">Gender</label>
              <select name="gender" className="form-select" value={form.gender} onChange={handleChange}>
                <option value="MALE">Male</option>
                <option value="FEMALE">Female</option>
                <option value="OTHER">Other</option>
              </select>
            </div>

            <div className="col-12">
              <label className="form-label fw-semibold">Register As</label>
              <select name="role" className="form-select" value={form.role} onChange={handleChange}>
                <option value="USER">User (Patient)</option>
                <option value="COUNSELOR">Counselor</option>
              </select>
            </div>
          </div>

          <button type="submit" className="btn btn-arogya w-100 py-2 mt-4" disabled={loading}>
            {loading ? <span className="spinner-border spinner-border-sm me-2" /> : null}
            {loading ? 'Creating Account...' : 'Create Account'}
          </button>
        </form>

        <hr />
        <p className="text-center text-muted mb-0">
          Already have an account?{' '}
          <Link to="/login" className="fw-semibold" style={{ color: '#6c63ff' }}>Sign In</Link>
        </p>
      </div>
    </div>
  );
};

export default Register;
