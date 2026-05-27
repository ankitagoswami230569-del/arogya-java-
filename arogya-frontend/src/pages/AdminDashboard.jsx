import React, { useEffect, useState } from 'react';
import { adminAPI, wellnessAPI } from '../services/api';
import { toast } from 'react-toastify';
import {
  FaUsers, FaUserMd, FaCalendarAlt, FaFlag,
  FaChartBar, FaClipboardList, FaLeaf, FaPlus, FaTrash
} from 'react-icons/fa';
import { Bar, Doughnut } from 'react-chartjs-2';
import {
  Chart as ChartJS, CategoryScale, LinearScale,
  BarElement, ArcElement, Tooltip, Legend
} from 'chart.js';

ChartJS.register(CategoryScale, LinearScale, BarElement, ArcElement, Tooltip, Legend);

/**
 * Admin Dashboard — statistics, user management, post moderation, wellness management.
 */
const AdminDashboard = () => {
  const [stats, setStats]               = useState(null);
  const [users, setUsers]               = useState([]);
  const [reportedPosts, setReportedPosts] = useState([]);
  const [wellnessItems, setWellnessItems] = useState([]);
  const [loading, setLoading]           = useState(true);
  const [activeTab, setActiveTab]       = useState('overview');

  // Wellness form state
  const [wellnessForm, setWellnessForm] = useState({
    title: '', description: '', category: 'MEDITATION'
  });
  const [wellnessLoading, setWellnessLoading] = useState(false);

  useEffect(() => { fetchData(); }, []);

  const fetchData = async () => {
    try {
      const [statsRes, usersRes, postsRes, wellnessRes] = await Promise.all([
        adminAPI.getStats(),
        adminAPI.getAllUsers(),
        adminAPI.getReportedPosts(),
        wellnessAPI.getAll(),
      ]);
      setStats(statsRes.data);
      setUsers(usersRes.data);
      setReportedPosts(postsRes.data);
      setWellnessItems(wellnessRes.data);
    } catch (err) {
      toast.error('Failed to load admin data');
    } finally {
      setLoading(false);
    }
  };

  const handleDeletePost = async (id) => {
    if (!window.confirm('Permanently delete this post?')) return;
    try {
      await adminAPI.deletePost(id);
      toast.success('Post deleted');
      setReportedPosts(prev => prev.filter(p => p.id !== id));
    } catch { toast.error('Failed to delete post'); }
  };

  const handleDeleteUser = async (id) => {
    if (!window.confirm('Delete this user? This cannot be undone.')) return;
    try {
      await adminAPI.deleteUser(id);
      toast.success('User deleted');
      setUsers(prev => prev.filter(u => u.id !== id));
    } catch { toast.error('Failed to delete user'); }
  };

  const handleAddWellness = async (e) => {
    e.preventDefault();
    setWellnessLoading(true);
    try {
      const res = await wellnessAPI.add(wellnessForm);
      toast.success('Wellness content added!');
      setWellnessItems(prev => [res.data, ...prev]);
      setWellnessForm({ title: '', description: '', category: 'MEDITATION' });
    } catch { toast.error('Failed to add wellness content'); }
    finally { setWellnessLoading(false); }
  };

  const handleDeleteWellness = async (id) => {
    if (!window.confirm('Delete this wellness item?')) return;
    try {
      await wellnessAPI.delete(id);
      toast.success('Wellness content deleted');
      setWellnessItems(prev => prev.filter(w => w.id !== id));
    } catch { toast.error('Failed to delete'); }
  };

  if (loading) return (
    <div className="d-flex justify-content-center py-5">
      <div className="spinner-border text-primary" />
    </div>
  );

  // ─── Stat cards config ─────────────────────────────────────────────────────
  const statCards = [
    { label: 'Total Users',      value: stats?.totalUsers,         icon: <FaUsers />,       color: '#6c63ff' },
    { label: 'Counselors',       value: stats?.totalCounselors,    icon: <FaUserMd />,      color: '#00b894' },
    { label: 'Appointments',     value: stats?.totalAppointments,  icon: <FaCalendarAlt />, color: '#74b9ff' },
    { label: 'Pending',          value: stats?.pendingAppointments,icon: <FaChartBar />,    color: '#fdcb6e' },
    { label: 'Assessments',      value: stats?.totalAssessments,   icon: <FaClipboardList />,color: '#a29bfe' },
    { label: 'Reported Posts',   value: stats?.reportedPosts,      icon: <FaFlag />,        color: '#e17055' },
  ];

  // ─── Chart data ────────────────────────────────────────────────────────────
  const appointmentChartData = {
    labels: ['Pending', 'Approved', 'Total'],
    datasets: [{
      label: 'Appointments',
      data: [stats?.pendingAppointments, stats?.approvedAppointments, stats?.totalAppointments],
      backgroundColor: ['#fdcb6e', '#00b894', '#6c63ff'],
      borderRadius: 6,
    }]
  };

  const userRoleData = {
    labels: ['Regular Users', 'Counselors'],
    datasets: [{
      data: [
        Math.max(0, (stats?.totalUsers || 0) - (stats?.totalCounselors || 0)),
        stats?.totalCounselors || 0
      ],
      backgroundColor: ['#6c63ff', '#00b894'],
    }]
  };

  const TABS = ['overview', 'users', 'reported', 'wellness'];

  return (
    <div>
      <h4 className="fw-bold mb-4">Admin Dashboard 🛡️</h4>

      {/* ── Stat Cards ─────────────────────────────────────────────────────── */}
      <div className="row g-3 mb-4">
        {statCards.map((s, i) => (
          <div key={i} className="col-6 col-md-4 col-xl-2">
            <div className="stat-card" style={{ borderLeftColor: s.color }}>
              <div className="d-flex justify-content-between align-items-center">
                <div>
                  <div className="text-muted small">{s.label}</div>
                  <div className="fw-bold fs-4">{s.value ?? 0}</div>
                </div>
                <div style={{ color: s.color, fontSize: '1.5rem' }}>{s.icon}</div>
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* ── Tabs ───────────────────────────────────────────────────────────── */}
      <ul className="nav nav-tabs mb-4">
        {TABS.map(tab => (
          <li key={tab} className="nav-item">
            <button
              className={`nav-link ${activeTab === tab ? 'active' : ''}`}
              onClick={() => setActiveTab(tab)}>
              {tab === 'overview'  && <FaChartBar className="me-1" />}
              {tab === 'users'     && <FaUsers className="me-1" />}
              {tab === 'reported'  && <FaFlag className="me-1" />}
              {tab === 'wellness'  && <FaLeaf className="me-1" />}
              {tab.charAt(0).toUpperCase() + tab.slice(1)}
              {tab === 'reported' && reportedPosts.length > 0 && (
                <span className="badge bg-danger ms-1">{reportedPosts.length}</span>
              )}
            </button>
          </li>
        ))}
      </ul>

      {/* ── Overview Charts ─────────────────────────────────────────────────── */}
      {activeTab === 'overview' && (
        <div className="row g-4">
          <div className="col-lg-8">
            <div className="arogya-card p-4">
              <h6 className="fw-semibold mb-3">Appointment Statistics</h6>
              <Bar data={appointmentChartData}
                   options={{ responsive: true, plugins: { legend: { display: false } } }} />
            </div>
          </div>
          <div className="col-lg-4">
            <div className="arogya-card p-4">
              <h6 className="fw-semibold mb-3">User Distribution</h6>
              <Doughnut data={userRoleData}
                        options={{ responsive: true, plugins: { legend: { position: 'bottom' } } }} />
            </div>
          </div>
          {/* Quick summary */}
          <div className="col-12">
            <div className="arogya-card p-4">
              <h6 className="fw-semibold mb-3">System Summary</h6>
              <div className="row g-3 text-center">
                {[
                  { label: 'Total Posts',    value: stats?.totalPosts },
                  { label: 'Reported Posts', value: stats?.reportedPosts },
                  { label: 'Assessments',    value: stats?.totalAssessments },
                  { label: 'Approved Appts', value: stats?.approvedAppointments },
                ].map((item, i) => (
                  <div key={i} className="col-6 col-md-3">
                    <div className="p-3 rounded" style={{ background: '#f8f9ff' }}>
                      <div className="fw-bold fs-3 text-primary">{item.value ?? 0}</div>
                      <div className="text-muted small">{item.label}</div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ── Users Table ─────────────────────────────────────────────────────── */}
      {activeTab === 'users' && (
        <div className="arogya-card p-4">
          <h6 className="fw-semibold mb-3">All Users ({users.length})</h6>
          <div className="table-responsive">
            <table className="table table-hover align-middle mb-0">
              <thead className="table-light">
                <tr>
                  <th>#</th><th>Name</th><th>Email</th>
                  <th>Role</th><th>Joined</th><th>Action</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u, i) => (
                  <tr key={u.id}>
                    <td className="text-muted small">{i + 1}</td>
                    <td className="fw-semibold">{u.name}</td>
                    <td className="text-muted">{u.email}</td>
                    <td>
                      <span className="badge-arogya"
                            style={{ background: u.role === 'ADMIN' ? '#e17055' : u.role === 'COUNSELOR' ? '#00b894' : '#6c63ff' }}>
                        {u.role}
                      </span>
                    </td>
                    <td className="text-muted small">
                      {u.createdAt ? new Date(u.createdAt).toLocaleDateString() : '—'}
                    </td>
                    <td>
                      <button className="btn btn-sm btn-outline-danger"
                              onClick={() => handleDeleteUser(u.id)}>
                        <FaTrash />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ── Reported Posts ───────────────────────────────────────────────────── */}
      {activeTab === 'reported' && (
        <div>
          {reportedPosts.length === 0 ? (
            <div className="arogya-card p-5 text-center text-muted">
              <FaFlag size={32} className="mb-2 opacity-25" />
              <p className="mb-0">No reported posts. Community is clean! ✅</p>
            </div>
          ) : (
            reportedPosts.map(post => (
              <div key={post.id} className="arogya-card p-4 mb-3">
                <div className="d-flex justify-content-between align-items-start mb-2">
                  <h6 className="fw-semibold mb-0">{post.title}</h6>
                  <span className="badge bg-danger">
                    <FaFlag className="me-1" />{post.reportsCount} reports
                  </span>
                </div>
                <p className="text-muted small mb-3">
                  {post.content?.substring(0, 200)}{post.content?.length > 200 ? '...' : ''}
                </p>
                <div className="d-flex gap-2 align-items-center">
                  <small className="text-muted">By: {post.authorName}</small>
                  <small className="text-muted">·</small>
                  <small className="text-muted">
                    {post.createdAt ? new Date(post.createdAt).toLocaleDateString() : ''}
                  </small>
                  <button className="btn btn-sm btn-danger ms-auto"
                          onClick={() => handleDeletePost(post.id)}>
                    <FaTrash className="me-1" /> Remove Post
                  </button>
                </div>
              </div>
            ))
          )}
        </div>
      )}

      {/* ── Wellness Management ──────────────────────────────────────────────── */}
      {activeTab === 'wellness' && (
        <div className="row g-4">
          {/* Add form */}
          <div className="col-lg-5">
            <div className="arogya-card p-4">
              <h6 className="fw-semibold mb-3"><FaPlus className="me-2" />Add Wellness Content</h6>
              <form onSubmit={handleAddWellness}>
                <div className="mb-3">
                  <label className="form-label fw-semibold">Category</label>
                  <select className="form-select" value={wellnessForm.category}
                          onChange={e => setWellnessForm({ ...wellnessForm, category: e.target.value })}>
                    {['MEDITATION', 'BREATHING', 'MOTIVATION', 'SLEEP'].map(c => (
                      <option key={c} value={c}>{c}</option>
                    ))}
                  </select>
                </div>
                <div className="mb-3">
                  <label className="form-label fw-semibold">Title</label>
                  <input className="form-control" required
                         placeholder="e.g. 5-Minute Body Scan"
                         value={wellnessForm.title}
                         onChange={e => setWellnessForm({ ...wellnessForm, title: e.target.value })} />
                </div>
                <div className="mb-4">
                  <label className="form-label fw-semibold">Description</label>
                  <textarea className="form-control" rows={4} required
                            placeholder="Describe the technique or tip..."
                            value={wellnessForm.description}
                            onChange={e => setWellnessForm({ ...wellnessForm, description: e.target.value })} />
                </div>
                <button type="submit" className="btn btn-arogya w-100" disabled={wellnessLoading}>
                  {wellnessLoading
                    ? <span className="spinner-border spinner-border-sm me-2" />
                    : <FaPlus className="me-2" />}
                  Add Content
                </button>
              </form>
            </div>
          </div>

          {/* Existing items */}
          <div className="col-lg-7">
            <div className="arogya-card p-4">
              <h6 className="fw-semibold mb-3">
                <FaLeaf className="me-2" />Existing Content ({wellnessItems.length})
              </h6>
              <div style={{ maxHeight: 520, overflowY: 'auto' }}>
                {wellnessItems.length === 0 ? (
                  <p className="text-muted text-center py-4">No wellness content yet.</p>
                ) : (
                  wellnessItems.map(item => (
                    <div key={item.id}
                         className="d-flex justify-content-between align-items-start p-3 mb-2 rounded"
                         style={{ background: '#f8f9ff', border: '1px solid #e8e8f0' }}>
                      <div className="flex-grow-1 me-3">
                        <div className="d-flex align-items-center gap-2 mb-1">
                          <span className="badge-arogya" style={{ fontSize: '0.65rem' }}>
                            {item.category}
                          </span>
                          <span className="fw-semibold small">{item.title}</span>
                        </div>
                        <p className="text-muted mb-0" style={{ fontSize: '0.8rem', lineHeight: 1.5 }}>
                          {item.description?.substring(0, 100)}
                          {item.description?.length > 100 ? '...' : ''}
                        </p>
                      </div>
                      <button className="btn btn-sm btn-outline-danger flex-shrink-0"
                              onClick={() => handleDeleteWellness(item.id)}>
                        <FaTrash />
                      </button>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default AdminDashboard;
