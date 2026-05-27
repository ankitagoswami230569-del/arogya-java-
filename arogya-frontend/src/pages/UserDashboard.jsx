import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { moodAPI, assessmentAPI, appointmentAPI } from '../services/api';
import { FaSmile, FaClipboardList, FaCalendarAlt, FaLeaf, FaComments } from 'react-icons/fa';

/**
 * User Dashboard — shows quick stats and navigation cards.
 */
const UserDashboard = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState({ moods: 0, assessments: 0, appointments: 0 });
  const [recentMood, setRecentMood] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [moodRes, assessRes, apptRes] = await Promise.all([
          moodAPI.getHistory(),
          assessmentAPI.getHistory(),
          appointmentAPI.getMyAppointments(),
        ]);
        setStats({
          moods: moodRes.data.length,
          assessments: assessRes.data.length,
          appointments: apptRes.data.length,
        });
        if (moodRes.data.length > 0) setRecentMood(moodRes.data[0]);
      } catch (err) {
        console.error('Dashboard fetch error:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  const moodEmoji = { HAPPY: '😊', SAD: '😢', STRESSED: '😰', ANGRY: '😠', CALM: '😌' };

  const quickLinks = [
    { to: '/mood', icon: <FaSmile size={28} />, label: 'Track Mood', color: '#a29bfe', count: stats.moods },
    { to: '/assessment', icon: <FaClipboardList size={28} />, label: 'Assessment', color: '#74b9ff', count: stats.assessments },
    { to: '/appointments', icon: <FaCalendarAlt size={28} />, label: 'Appointments', color: '#55efc4', count: stats.appointments },
    { to: '/wellness', icon: <FaLeaf size={28} />, label: 'Wellness', color: '#fdcb6e', count: null },
    { to: '/community', icon: <FaComments size={28} />, label: 'Community', color: '#fd79a8', count: null },
  ];

  if (loading) return (
    <div className="d-flex justify-content-center py-5">
      <div className="spinner-border text-primary" />
    </div>
  );

  return (
    <div>
      {/* Welcome Banner */}
      <div className="arogya-card p-4 mb-4"
           style={{ background: 'linear-gradient(135deg, #6c63ff, #a29bfe)', color: 'white' }}>
        <h3 className="fw-bold mb-1">Hello, {user?.name}! 👋</h3>
        <p className="mb-0 opacity-75">How are you feeling today? Your mental health matters.</p>
        {recentMood && (
          <div className="mt-2 d-flex align-items-center gap-2">
            <span>Last mood: {moodEmoji[recentMood.mood]} {recentMood.mood}</span>
            <span className="badge bg-white text-primary">Stress: {recentMood.stressLevel}/10</span>
          </div>
        )}
      </div>

      {/* Quick Action Cards */}
      <div className="row g-3">
        {quickLinks.map((item, i) => (
          <div key={i} className="col-6 col-md-4 col-lg-2-4">
            <Link to={item.to} className="text-decoration-none">
              <div className="arogya-card p-3 text-center h-100">
                <div className="rounded-circle d-inline-flex align-items-center justify-content-center mb-2"
                     style={{ width: 56, height: 56, background: item.color + '22', color: item.color }}>
                  {item.icon}
                </div>
                <div className="fw-semibold">{item.label}</div>
                {item.count !== null && (
                  <div className="text-muted small">{item.count} entries</div>
                )}
              </div>
            </Link>
          </div>
        ))}
      </div>

      {/* Motivational Quote */}
      <div className="arogya-card p-4 mt-4 text-center">
        <p className="fst-italic text-muted mb-1">
          "You don't have to be positive all the time. It's perfectly okay to feel sad, angry, annoyed,
          frustrated, scared, or anxious. Having feelings doesn't make you a negative person."
        </p>
        <small className="text-muted fw-semibold">— Lori Deschene</small>
      </div>
    </div>
  );
};

export default UserDashboard;
