import React from 'react';
import { Link } from 'react-router-dom';
import { FaHeartbeat, FaHome } from 'react-icons/fa';

/**
 * 404 Not Found page.
 */
const NotFound = () => (
  <div style={{
    minHeight: '100vh',
    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    display: 'flex', alignItems: 'center', justifyContent: 'center',
  }}>
    <div className="text-center text-white p-4">
      <FaHeartbeat size={60} className="mb-3 opacity-75" />
      <h1 className="display-1 fw-bold">404</h1>
      <h4 className="fw-semibold mb-2">Page Not Found</h4>
      <p className="opacity-75 mb-4">
        The page you're looking for doesn't exist or has been moved.
      </p>
      <Link to="/dashboard" className="btn btn-light btn-lg d-inline-flex align-items-center gap-2">
        <FaHome /> Back to Dashboard
      </Link>
    </div>
  </div>
);

export default NotFound;
