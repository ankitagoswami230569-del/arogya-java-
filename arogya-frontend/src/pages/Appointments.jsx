import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { appointmentAPI, counselorAPI } from '../services/api';
import { toast } from 'react-toastify';
import { FaCalendarPlus, FaVideo } from 'react-icons/fa';

/**
 * Appointments page — book and view appointments.
 */
const Appointments = () => {
  const [appointments, setAppointments] = useState([]);
  const [counselors, setCounselors] = useState([]);
  const [form, setForm] = useState({ counselorId: '', appointmentDate: '' });
  const [loading, setLoading] = useState(false);
  const [tab, setTab] = useState('book');

  useEffect(() => {
    fetchAppointments();
    fetchCounselors();
  }, []);

  const fetchAppointments = async () => {
    try {
      const res = await appointmentAPI.getMyAppointments();
      setAppointments(res.data);
    } catch {}
  };

  const fetchCounselors = async () => {
    try {
      const res = await counselorAPI.getAll();
      setCounselors(res.data);
    } catch {}
  };

  const handleBook = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await appointmentAPI.book({
        counselorId: parseInt(form.counselorId),
        appointmentDate: form.appointmentDate,
      });
      toast.success('Appointment booked! Awaiting counselor approval.');
      setForm({ counselorId: '', appointmentDate: '' });
      fetchAppointments();
      setTab('my');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Booking failed');
    } finally { setLoading(false); }
  };

  const statusBadge = (status) => {
    const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', COMPLETED: 'secondary' };
    return <span className={`badge bg-${map[status]}`}>{status}</span>;
  };

  return (
    <Layout>
      <h4 className="fw-bold mb-4">Appointments 📅</h4>

      <ul className="nav nav-tabs mb-4">
        <li className="nav-item">
          <button className={`nav-link ${tab === 'book' ? 'active' : ''}`} onClick={() => setTab('book')}>
            Book Appointment
          </button>
        </li>
        <li className="nav-item">
          <button className={`nav-link ${tab === 'my' ? 'active' : ''}`} onClick={() => setTab('my')}>
            My Appointments ({appointments.length})
          </button>
        </li>
      </ul>

      {/* Book Appointment */}
      {tab === 'book' && (
        <div className="arogya-card p-4" style={{ maxWidth: 600 }}>
          <h6 className="fw-semibold mb-3"><FaCalendarPlus className="me-2" />Book a Session</h6>
          <form onSubmit={handleBook}>
            <div className="mb-3">
              <label className="form-label fw-semibold">Select Counselor</label>
              <select className="form-select" value={form.counselorId}
                onChange={e => setForm({ ...form, counselorId: e.target.value })} required>
                <option value="">-- Choose a Counselor --</option>
                {counselors.map(c => (
                  <option key={c.id} value={c.id}>
                    {c.name} — {c.specialization} ({c.experience} yrs)
                  </option>
                ))}
              </select>
            </div>

            <div className="mb-4">
              <label className="form-label fw-semibold">Preferred Date & Time</label>
              <input type="datetime-local" className="form-control"
                value={form.appointmentDate}
                onChange={e => setForm({ ...form, appointmentDate: e.target.value })} required />
            </div>

            <button type="submit" className="btn btn-arogya w-100" disabled={loading}>
              {loading ? <span className="spinner-border spinner-border-sm me-2" /> : null}
              Book Appointment
            </button>
          </form>
        </div>
      )}

      {/* My Appointments */}
      {tab === 'my' && (
        <div>
          {appointments.length === 0 ? (
            <div className="arogya-card p-4 text-center text-muted">No appointments yet.</div>
          ) : (
            appointments.map(a => (
              <div key={a.id} className="arogya-card p-4 mb-3">
                <div className="d-flex justify-content-between align-items-start">
                  <div>
                    <h6 className="fw-semibold">Dr. {a.counselorName}</h6>
                    <p className="text-muted small mb-1">{a.specialization}</p>
                    <p className="mb-1"><strong>Date:</strong> {new Date(a.appointmentDate).toLocaleString()}</p>
                    {a.remarks && <p className="mb-1 text-muted small"><strong>Remarks:</strong> {a.remarks}</p>}
                  </div>
                  {statusBadge(a.status)}
                </div>
                {a.meetingLink && a.status === 'APPROVED' && (
                  <a href={a.meetingLink} target="_blank" rel="noreferrer"
                     className="btn btn-success btn-sm mt-2">
                    <FaVideo className="me-1" /> Join Meeting
                  </a>
                )}
              </div>
            ))
          )}
        </div>
      )}
    </Layout>
  );
};

export default Appointments;
