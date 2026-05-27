import React from 'react';

/**
 * Full-page loading overlay with spinner.
 */
const LoadingSpinner = ({ message = 'Loading...' }) => (
  <div className="spinner-overlay">
    <div className="text-center">
      <div className="spinner-border text-primary mb-3" style={{ width: '3rem', height: '3rem' }} role="status">
        <span className="visually-hidden">Loading...</span>
      </div>
      <div className="text-muted fw-semibold">{message}</div>
    </div>
  </div>
);

export default LoadingSpinner;
