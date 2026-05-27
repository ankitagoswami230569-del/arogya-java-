import React, { useState } from 'react';
import Layout from '../components/Layout';
import { useAuth } from '../context/AuthContext';
import { authAPI } from '../services/api';
import { toast } from 'react-toastify';
import { FaUser, FaEnvelope, FaLock, FaEdit } from 'react-icons/fa';
import { getInitials } from '../utils/helpers';

/**
 * User Profile page — view account info and change password.
 */
const Profile = () => {
  const { user } = useAuth();
  const [tab, setTab] = useState('info');
  const [pwForm, setPwForm] = useState({ email: user?.email || '', password: '' });
  const [loading, setLoading] = useState(false);

  const handlePasswordChange = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      // Uses forgot-password flow to reset via email
      await authAPI.forgotPassword({ email: pwForm.email });
      toast.success('A temporary password has been sent to your email.');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to send reset email');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Layout>
      <h4 className="fw-bold mb-4">My Profile</h4>

      <div className="row g-4">
        {/* Avatar Card */}
        <div className="col-md-4">
          <div className="arogya-card p-4 text-center">
            <div className="rounded-circle d-inline-flex align-items-center justify-content-center mb-3"
                 style={{ width: 96, height: 96, background: '#6c63ff22', color: '#6c63ff', fontSize: '2.5rem', fontWeight: 700 }}>
              {getInitials(user?.name)}
            </div>
            <h5 className="fw-bold mb-1">{user?.name}</h5>
            <p className="text-muted mb-2">{user?.email}</p>
            <span className="badge-arogya">{user?.role}</span>
          </div>
        </div>

        {/* Details / Password */}
        <div className="col-md-8">
          <div className="arogya-card p-4">
            <ul className="nav nav-tabs mb-4">
              <li className="nav-item">
                <button className={`nav-link ${tab === 'info' ? 'active' : ''}`} onClick={() => setTab('info')}>
                  <FaUser className="me-1" /> Account Info
                </button>
              </li>
              <li className="nav-item">
                <button className={`nav-link ${tab === 'password' ? 'active' : ''}`} onClick={() => setTab('password')}>
                  <FaLock className="me-1" /> Change Password
                </button>
              </li>
            </ul>

            {tab === 'info' && (
              <div>
                <div className="row g-3">
                  {[
                    { label: 'Full Name',  value: user?.name,  icon: <FaUser /> },
                    { label: 'Email',      value: user?.email, icon: <FaEnvelope /> },
                    { label: 'Role',       value: user?.role,  icon: <FaEdit /> },
                    { label: 'User ID',    value: `#${user?.id}`, icon: null },
                  ].map((item, i) => (
                    <div key={i} className="col-md-6">
                      <label className="form-label text-muted small fw-semibold">{item.label}</label>
                      <div className="form-control bg-light d-flex align-items-center gap-2">
                        {item.icon && <span className="text-primary">{item.icon}</span>}
                        {item.value}
                      </div>
                    </div>
                  ))}
                </div>
                <div className="mt-4 p-3 rounded" style={{ background: '#6c63ff11', border: '1px solid #6c63ff33' }}>
                  <p className="mb-0 text-muted small">
                    💡 To update your profile details, please contact the AROGYA support team.
                  </p>
                </div>
              </div>
            )}

            {tab === 'password' && (
              <form onSubmit={handlePasswordChange} style={{ maxWidth: 400 }}>
                <p className="text-muted mb-4">
                  We'll send a temporary password to your registered email address.
                </p>
                <div className="mb-3">
                  <label className="form-label fw-semibold">Registered Email</label>
                  <input type="email" className="form-control" value={pwForm.email} readOnly
                    style={{ background: '#f8f9ff' }} />
                </div>
                <button type="submit" className="btn btn-arogya" disabled={loading}>
                  {loading ? <span className="spinner-border spinner-border-sm me-2" /> : <FaLock className="me-2" />}
                  Send Reset Email
                </button>
              </form>
            )}
          </div>
        </div>
      </div>
    </Layout>
  );
};

export default Profile;
