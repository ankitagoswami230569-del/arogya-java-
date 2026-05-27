/**
 * Shared utility/helper functions for the AROGYA frontend.
 */

// ─── Format a date string to a readable format ────────────────────────────
export const formatDate = (dateStr) => {
  if (!dateStr) return '—';
  return new Date(dateStr).toLocaleDateString('en-IN', {
    year: 'numeric', month: 'short', day: 'numeric',
  });
};

// ─── Format a datetime string ─────────────────────────────────────────────
export const formatDateTime = (dateStr) => {
  if (!dateStr) return '—';
  return new Date(dateStr).toLocaleString('en-IN', {
    year: 'numeric', month: 'short', day: 'numeric',
    hour: '2-digit', minute: '2-digit',
  });
};

// ─── Mood emoji map ───────────────────────────────────────────────────────
export const MOOD_EMOJI = {
  HAPPY:    { emoji: '😊', color: '#fdcb6e', label: 'Happy'    },
  CALM:     { emoji: '😌', color: '#55efc4', label: 'Calm'     },
  SAD:      { emoji: '😢', color: '#74b9ff', label: 'Sad'      },
  STRESSED: { emoji: '😰', color: '#a29bfe', label: 'Stressed' },
  ANGRY:    { emoji: '😠', color: '#e17055', label: 'Angry'    },
};

// ─── Assessment result color ──────────────────────────────────────────────
export const resultColor = (result) => {
  if (result === 'Normal')      return '#00b894';
  if (result === 'Mild Stress') return '#fdcb6e';
  return '#e17055'; // High Stress
};

// ─── Appointment status badge color ──────────────────────────────────────
export const statusColor = (status) => {
  const map = {
    PENDING:   'warning',
    APPROVED:  'success',
    REJECTED:  'danger',
    COMPLETED: 'secondary',
  };
  return map[status] || 'secondary';
};

// ─── Truncate long text ───────────────────────────────────────────────────
export const truncate = (text, maxLength = 120) => {
  if (!text) return '';
  return text.length > maxLength ? text.substring(0, maxLength) + '...' : text;
};

// ─── Get user initials for avatar ─────────────────────────────────────────
export const getInitials = (name) => {
  if (!name) return '?';
  return name.split(' ').map(n => n[0]).join('').toUpperCase().substring(0, 2);
};
