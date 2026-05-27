import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { wellnessAPI } from '../services/api';
import { FaLeaf, FaWind, FaBolt, FaMoon } from 'react-icons/fa';

const CATEGORIES = [
  { key: 'ALL', label: 'All', icon: <FaLeaf />, color: '#00b894' },
  { key: 'MEDITATION', label: 'Meditation', icon: <FaLeaf />, color: '#6c63ff' },
  { key: 'BREATHING', label: 'Breathing', icon: <FaWind />, color: '#74b9ff' },
  { key: 'MOTIVATION', label: 'Motivation', icon: <FaBolt />, color: '#fdcb6e' },
  { key: 'SLEEP', label: 'Sleep', icon: <FaMoon />, color: '#a29bfe' },
];

/**
 * Wellness page — meditation, breathing, motivation, and sleep tips.
 */
const Wellness = () => {
  const [content, setContent] = useState([]);
  const [filtered, setFiltered] = useState([]);
  const [activeCategory, setActiveCategory] = useState('ALL');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAll();
  }, []);

  const fetchAll = async () => {
    try {
      const res = await wellnessAPI.getAll();
      setContent(res.data);
      setFiltered(res.data);
    } catch {}
    finally { setLoading(false); }
  };

  const handleFilter = async (cat) => {
    setActiveCategory(cat);
    if (cat === 'ALL') {
      setFiltered(content);
    } else {
      try {
        const res = await wellnessAPI.getByCategory(cat);
        setFiltered(res.data);
      } catch {}
    }
  };

  const getCategoryStyle = (cat) => {
    const found = CATEGORIES.find(c => c.key === cat);
    return found ? { color: found.color, background: found.color + '22' } : {};
  };

  if (loading) return <Layout><div className="d-flex justify-content-center py-5"><div className="spinner-border text-primary" /></div></Layout>;

  return (
    <Layout>
      <h4 className="fw-bold mb-2">Wellness Center 🌿</h4>
      <p className="text-muted mb-4">Explore techniques for a healthier mind and body.</p>

      {/* Category Filter */}
      <div className="d-flex gap-2 flex-wrap mb-4">
        {CATEGORIES.map(cat => (
          <button key={cat.key}
            className={`btn btn-sm d-flex align-items-center gap-1 ${activeCategory === cat.key ? 'btn-arogya' : 'btn-outline-secondary'}`}
            onClick={() => handleFilter(cat.key)}>
            {cat.icon} {cat.label}
          </button>
        ))}
      </div>

      {/* Content Cards */}
      {filtered.length === 0 ? (
        <div className="arogya-card p-4 text-center text-muted">No content available.</div>
      ) : (
        <div className="row g-4">
          {filtered.map(item => {
            const catStyle = getCategoryStyle(item.category);
            const catInfo = CATEGORIES.find(c => c.key === item.category);
            return (
              <div key={item.id} className="col-md-6">
                <div className="arogya-card p-4 h-100">
                  <div className="d-flex align-items-center gap-2 mb-3">
                    <div className="rounded-circle d-flex align-items-center justify-content-center"
                         style={{ width: 40, height: 40, ...catStyle }}>
                      {catInfo?.icon}
                    </div>
                    <span className="badge" style={catStyle}>{item.category}</span>
                  </div>
                  <h6 className="fw-bold mb-2">{item.title}</h6>
                  <p className="text-muted mb-0" style={{ lineHeight: 1.7 }}>{item.description}</p>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </Layout>
  );
};

export default Wellness;
