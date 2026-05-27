import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { moodAPI } from '../services/api';
import { toast } from 'react-toastify';
import { Line, Doughnut } from 'react-chartjs-2';
import {
  Chart as ChartJS, CategoryScale, LinearScale, PointElement,
  LineElement, ArcElement, Tooltip, Legend, Filler
} from 'chart.js';

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, ArcElement, Tooltip, Legend, Filler);

const MOODS = [
  { type: 'HAPPY', emoji: '😊', label: 'Happy', color: '#fdcb6e' },
  { type: 'CALM', emoji: '😌', label: 'Calm', color: '#55efc4' },
  { type: 'SAD', emoji: '😢', label: 'Sad', color: '#74b9ff' },
  { type: 'STRESSED', emoji: '😰', label: 'Stressed', color: '#a29bfe' },
  { type: 'ANGRY', emoji: '😠', label: 'Angry', color: '#e17055' },
];

/**
 * Mood Tracker page — log daily mood and view history/analytics.
 */
const MoodTracker = () => {
  const [form, setForm] = useState({ mood: '', note: '', stressLevel: 5, date: new Date().toISOString().split('T')[0] });
  const [history, setHistory] = useState([]);
  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading] = useState(false);
  const [tab, setTab] = useState('log');

  useEffect(() => {
    fetchHistory();
    fetchAnalytics();
  }, []);

  const fetchHistory = async () => {
    try {
      const res = await moodAPI.getHistory();
      setHistory(res.data);
    } catch { toast.error('Failed to load mood history'); }
  };

  const fetchAnalytics = async () => {
    try {
      const res = await moodAPI.getAnalytics();
      setAnalytics(res.data);
    } catch {}
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.mood) { toast.warning('Please select a mood'); return; }
    setLoading(true);
    try {
      await moodAPI.addMood(form);
      toast.success('Mood logged successfully! 🌟');
      setForm({ mood: '', note: '', stressLevel: 5, date: new Date().toISOString().split('T')[0] });
      fetchHistory();
      fetchAnalytics();
    } catch { toast.error('Failed to log mood'); }
    finally { setLoading(false); }
  };

  // Chart data for stress level over time
  const stressChartData = {
    labels: history.slice(0, 10).reverse().map(m => m.date),
    datasets: [{
      label: 'Stress Level',
      data: history.slice(0, 10).reverse().map(m => m.stressLevel),
      borderColor: '#6c63ff',
      backgroundColor: 'rgba(108, 99, 255, 0.1)',
      fill: true,
      tension: 0.4,
    }]
  };

  // Doughnut chart for mood distribution
  const moodColors = { HAPPY: '#fdcb6e', CALM: '#55efc4', SAD: '#74b9ff', STRESSED: '#a29bfe', ANGRY: '#e17055' };
  const moodDist = analytics?.moodDistribution || {};
  const doughnutData = {
    labels: Object.keys(moodDist),
    datasets: [{
      data: Object.values(moodDist),
      backgroundColor: Object.keys(moodDist).map(k => moodColors[k] || '#ccc'),
    }]
  };

  return (
    <Layout>
      <h4 className="fw-bold mb-4">Mood Tracker 😊</h4>

      {/* Analytics Summary */}
      {analytics && (
        <div className="row g-3 mb-4">
          <div className="col-md-4">
            <div className="stat-card">
              <div className="text-muted small">Avg Stress Level</div>
              <div className="fw-bold fs-3">{analytics.averageStressLevel}/10</div>
              <div className="text-muted small mt-1">{analytics.stressInterpretation}</div>
            </div>
          </div>
          <div className="col-md-4">
            <div className="stat-card" style={{ borderLeftColor: '#00b894' }}>
              <div className="text-muted small">Total Entries</div>
              <div className="fw-bold fs-3">{analytics.totalEntries}</div>
            </div>
          </div>
        </div>
      )}

      {/* Tabs */}
      <ul className="nav nav-tabs mb-4">
        {['log', 'history', 'analytics'].map(t => (
          <li key={t} className="nav-item">
            <button className={`nav-link ${tab === t ? 'active' : ''}`} onClick={() => setTab(t)}>
              {t.charAt(0).toUpperCase() + t.slice(1)}
            </button>
          </li>
        ))}
      </ul>

      {/* Log Mood */}
      {tab === 'log' && (
        <div className="arogya-card p-4" style={{ maxWidth: 600 }}>
          <h6 className="fw-semibold mb-3">How are you feeling today?</h6>
          <form onSubmit={handleSubmit}>
            {/* Mood Selector */}
            <div className="d-flex gap-3 flex-wrap mb-4">
              {MOODS.map(m => (
                <button key={m.type} type="button"
                  className={`mood-btn ${form.mood === m.type ? 'selected' : ''}`}
                  style={{ borderColor: form.mood === m.type ? m.color : 'transparent' }}
                  onClick={() => setForm({ ...form, mood: m.type })}>
                  <span style={{ fontSize: '2rem' }}>{m.emoji}</span>
                  <span style={{ fontSize: '0.65rem', color: m.color, fontWeight: 600 }}>{m.label}</span>
                </button>
              ))}
            </div>

            {/* Stress Level Slider */}
            <div className="mb-3">
              <label className="form-label fw-semibold">
                Stress Level: <span style={{ color: '#6c63ff' }}>{form.stressLevel}/10</span>
              </label>
              <input type="range" className="form-range" min="1" max="10"
                value={form.stressLevel}
                onChange={e => setForm({ ...form, stressLevel: parseInt(e.target.value) })} />
              <div className="d-flex justify-content-between text-muted small">
                <span>😌 Low</span><span>😰 High</span>
              </div>
            </div>

            {/* Note */}
            <div className="mb-3">
              <label className="form-label fw-semibold">Note (optional)</label>
              <textarea className="form-control" rows={3} placeholder="What's on your mind?"
                value={form.note} onChange={e => setForm({ ...form, note: e.target.value })} />
            </div>

            {/* Date */}
            <div className="mb-4">
              <label className="form-label fw-semibold">Date</label>
              <input type="date" className="form-control" value={form.date}
                onChange={e => setForm({ ...form, date: e.target.value })} />
            </div>

            <button type="submit" className="btn btn-arogya w-100" disabled={loading}>
              {loading ? <span className="spinner-border spinner-border-sm me-2" /> : null}
              Log My Mood
            </button>
          </form>
        </div>
      )}

      {/* History */}
      {tab === 'history' && (
        <div>
          {history.length === 0 ? (
            <div className="arogya-card p-4 text-center text-muted">No mood entries yet. Start tracking!</div>
          ) : (
            history.map(m => {
              const mood = MOODS.find(x => x.type === m.mood);
              return (
                <div key={m.id} className="arogya-card p-3 mb-3 d-flex align-items-center gap-3">
                  <span style={{ fontSize: '2rem' }}>{mood?.emoji}</span>
                  <div className="flex-grow-1">
                    <div className="fw-semibold">{m.mood} — Stress: {m.stressLevel}/10</div>
                    {m.note && <div className="text-muted small">{m.note}</div>}
                    <div className="text-muted small">{m.date}</div>
                  </div>
                  <span className="badge" style={{ background: mood?.color + '33', color: mood?.color }}>
                    {m.mood}
                  </span>
                </div>
              );
            })
          )}
        </div>
      )}

      {/* Analytics Charts */}
      {tab === 'analytics' && (
        <div className="row g-4">
          <div className="col-md-8">
            <div className="arogya-card p-4">
              <h6 className="fw-semibold mb-3">Stress Level Over Time</h6>
              {history.length > 0
                ? <Line data={stressChartData} options={{ responsive: true }} />
                : <p className="text-muted">Not enough data yet.</p>}
            </div>
          </div>
          <div className="col-md-4">
            <div className="arogya-card p-4">
              <h6 className="fw-semibold mb-3">Mood Distribution</h6>
              {Object.keys(moodDist).length > 0
                ? <Doughnut data={doughnutData} />
                : <p className="text-muted">Not enough data yet.</p>}
            </div>
          </div>
        </div>
      )}
    </Layout>
  );
};

export default MoodTracker;
