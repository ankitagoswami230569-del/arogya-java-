import React from 'react';

/**
 * Reusable stat card for dashboards.
 * Props: label, value, icon, color, subtitle
 */
const StatCard = ({ label, value, icon, color = '#6c63ff', subtitle }) => (
  <div className="stat-card" style={{ borderLeftColor: color }}>
    <div className="d-flex justify-content-between align-items-center">
      <div>
        <div className="text-muted small mb-1">{label}</div>
        <div className="fw-bold fs-3" style={{ color }}>{value ?? '—'}</div>
        {subtitle && <div className="text-muted small mt-1">{subtitle}</div>}
      </div>
      {icon && (
        <div style={{ color, fontSize: '1.8rem', opacity: 0.7 }}>
          {icon}
        </div>
      )}
    </div>
  </div>
);

export default StatCard;
