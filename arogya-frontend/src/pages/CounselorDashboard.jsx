import React, { useEffect, useState } from 'react';
import { appointmentAPI } from '../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../context/AuthContext';
import { FaCalendarAlt, FaCheck, FaTimes } from 'react-icons/fa';

/**
 * Counselor Dashboard — manage appointments.
 */
const CounselorDashboard = () => {
  const { user } = useAuth();
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [approveData, setApproveData] = useState({ meetingLink: '', remarks: '' });
  const [selectedId, setSelectedId] = useState(null);

  useEffect(() => {
    fetchAppointments();
  }, []);

  const fetchAppointments = async () => {
    try {
      const res = await appointmentAPI.getCounselorAppointments();
      setAppointments(res.data);
    } catch { toast.error('Failed to load appointments'); }
    finally { setLoading(false); }
  };

  const handleApprove = async (id) => {
    try {
      await appointmentAPI.approve(id, approveData);
      toast.success('Appointment approved!');
      setSelectedId(null);
      fetchAppointments();
    } catch { toast.error('Failed to approve'); }
  };

  const handleReject = async (id) => {
    const remarks = prompt('Reason for rejection (optional):');
    try {
      await appointmentAPI.reject(id, remarks);
      toast.success('Appointment rejected');
      fetchAppointments();
    } catch { toast.error('Failed to reject'); }
  };

  const statusBadge = (status) => {
    const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', COMPLETED: 'secondary' };
    return <span className={`badge bg-${map[status]}`}>{status}</span>;
  };

  if (loading) return <div className="d-flex justify-content-center py-5"><div className="spinner-border text-primary" /></div>;

  const pending = appointments.filter(a => a.status === 'PENDING');
  const others = appointments.filter(a => a.status !== 'PENDING');

  return (
    <div>
      <div className="arogya-card p-4 mb-4" style={{ background: 'linear-gradient(135deg, #00b894, #00cec9)', color: 'white' }}>
        <h3 className="fw-bold">Welcome, Dr. {user?.name}! 🩺</h3>
        <p className="mb-0 opacity-75">You have {pending.length} pending appointment(s) to review.</p>
      </div>

      {/* Pending Appointments */}
      <h5 className="fw-semibold mb-3"><FaCalendarAlt className="me-2" />Pending Appointments</h5>
      {pending.length === 0 ? (
        <div className="arogya-card p-4 text-center text-muted mb-4">No pending appointments.</div>
      ) : (
        pending.map(appt => (
          <div key={appt.id} className="arogya-card p-4 mb-3">
            <div className="d-flex justify-content-between align-items-start">
              <div>
                <h6 className="fw-semibold">{appt.userName}</h6>
                <p className="text-muted small mb-1">{appt.userEmail}</p>
                <p className="mb-0"><strong>Date:</strong> {new Date(appt.appointmentDate).toLocaleString()}</p>
              </div>
              {statusBadge(appt.status)}
            </div>

            {selectedId === appt.id ? (
              <div className="mt-3 p-3 bg-light rounded">
                <input className="form-control mb-2" placeholder="Meeting Link (Zoom/Google Meet)"
                  value={approveData.meetingLink}
                  onChange={e => setApproveData({ ...approveData, meetingLink: e.target.value })} />
                <input className="form-control mb-2" placeholder="Remarks (optional)"
                  value={approveData.remarks}
                  onChange={e => setApproveData({ ...approveData, remarks: e.target.value })} />
                <div className="d-flex gap-2">
                  <button className="btn btn-success btn-sm" onClick={() => handleApprove(appt.id)}>
                    <FaCheck className="me-1" /> Confirm Approve
                  </button>
                  <button className="btn btn-outline-secondary btn-sm" onClick={() => setSelectedId(null)}>Cancel</button>
                </div>
              </div>
            ) : (
              <div className="d-flex gap-2 mt-3">
                <button className="btn btn-success btn-sm" onClick={() => setSelectedId(appt.id)}>
                  <FaCheck className="me-1" /> Approve
                </button>
                <button className="btn btn-danger btn-sm" onClick={() => handleReject(appt.id)}>
                  <FaTimes className="me-1" /> Reject
                </button>
              </div>
            )}
          </div>
        ))
      )}

      {/* All Appointments */}
      <h5 className="fw-semibold mb-3 mt-4">All Appointments</h5>
      <div className="arogya-card p-0 overflow-hidden">
        <table className="table table-hover mb-0">
          <thead className="table-light">
            <tr><th>Patient</th><th>Date</th><th>Status</th><th>Meeting Link</th></tr>
          </thead>
          <tbody>
            {appointments.map(a => (
              <tr key={a.id}>
                <td>{a.userName}</td>
                <td>{new Date(a.appointmentDate).toLocaleString()}</td>
                <td>{statusBadge(a.status)}</td>
                <td>{a.meetingLink ? <a href={a.meetingLink} target="_blank" rel="noreferrer">Join</a> : '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default CounselorDashboard;
