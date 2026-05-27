import React from 'react';

/**
 * Reusable empty state component shown when a list has no items.
 */
const EmptyState = ({ icon = '📭', title = 'Nothing here yet', subtitle, action }) => (
  <div className="arogya-card p-5 text-center">
    <div style={{ fontSize: '3rem' }}>{icon}</div>
    <h6 className="fw-semibold mt-3 mb-1">{title}</h6>
    {subtitle && <p className="text-muted small mb-3">{subtitle}</p>}
    {action}
  </div>
);

export default EmptyState;
