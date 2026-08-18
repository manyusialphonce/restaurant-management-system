import React from 'react';

const STATUS_COLORS = {
  PENDING: 'badge-warning',
  PREPARING: 'badge-info',
  READY: 'badge-info',
  SERVED: 'badge-success',
  PAID: 'badge-success',
  CANCELLED: 'badge-danger',
  CONFIRMED: 'badge-success',
  COMPLETED: 'badge-success',
  AVAILABLE: 'badge-success',
  OCCUPIED: 'badge-warning',
  RESERVED: 'badge-info',
};

export default function StatusBadge({ status }) {
  const cls = STATUS_COLORS[status] || 'badge-muted';
  return <span className={`badge ${cls}`}>{status}</span>;
}
