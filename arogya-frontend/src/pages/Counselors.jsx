import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { counselorAPI } from '../services/api';
import { useNavigate } from 'react-router-dom';
import { FaUserMd, FaStar, FaClock } from 'react-icons/fa';

/**
 * Counselors listing page — browse and filter counselors.
 */
const Counselors = () => {
  const [counselors, setCounselors] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    fetchCounselors();
  }, []);

  const fetchCounselors = async () => {
    try {
      const res = await counselorAPI.getAll();
      setCounselors(res.data);
    } catch {}
    finally { setLoading(false); }
  };

  const handleSearch = async () => {
    if (!search.trim()) { fetchCounselors(); return; }
    try {
      const res = await counselorAPI.search(search);
      setCounselors(res.data);
    } catch {}
  };

  if (loading) return <Layout><div className="d-flex justify-content-center py-5"><div className="spinner-border text-primary" /></div></Layout>;

  return (
    <Layout>
      <h4 className="fw-bold mb-4">Our Counselors 🩺</h4>

      {/* Search */}
      <div className="d-flex gap-2 mb-4" style={{ maxWidth: 500 }}>
        <input className="form-control" placeholder="Search by specialization..."
          value={search} onChange={e => setSearch(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && handleSearch()} />
        <button className="btn btn-arogya" onClick={handleSearch}>Search</button>
        {search && <button className="btn btn-outline-secondary" onClick={() => { setSearch(''); fetchCounselors(); }}>Clear</button>}
      </div>

      {counselors.length === 0 ? (
        <div className="arogya-card p-4 text-center text-muted">No counselors found.</div>
      ) : (
        <div className="row g-4">
          {counselors.map(c => (
            <div key={c.id} className="col-md-6 col-lg-4">
              <div className="arogya-card p-4 h-100">
                {/* Avatar */}
                <div className="d-flex align-items-center gap-3 mb-3">
                  <div className="rounded-circle d-flex align-items-center justify-content-center"
                       style={{ width: 56, height: 56, background: '#6c63ff22', color: '#6c63ff', fontSize: '1.5rem' }}>
                    <FaUserMd />
                  </div>
                  <div>
                    <h6 className="fw-bold mb-0">{c.name}</h6>
                    <small className="text-muted">{c.email}</small>
                  </div>
                </div>

                <div className="mb-2">
                  <span className="badge-arogya">{c.specialization}</span>
                </div>

                <div className="d-flex gap-3 text-muted small mb-3">
                  <span><FaStar className="me-1 text-warning" />{c.experience} years exp.</span>
                  {c.availability && <span><FaClock className="me-1" />{c.availability}</span>}
                </div>

                <button className="btn btn-arogya w-100 btn-sm"
                  onClick={() => navigate('/appointments')}>
                  Book Appointment
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </Layout>
  );
};

export default Counselors;
