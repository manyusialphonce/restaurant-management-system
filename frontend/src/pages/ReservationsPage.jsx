import React, { useEffect, useState } from 'react';
import { getReservations, createReservation, updateReservationStatus, deleteReservation } from '../api/reservationApi';
import { getTables } from '../api/tableApi';
import { useAuth } from '../context/AuthContext';
import Loader from '../components/Loader';
import ErrorMessage from '../components/ErrorMessage';
import StatusBadge from '../components/StatusBadge';

const STATUS_OPTIONS = ['PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED'];

export default function ReservationsPage() {
  const { isStaffOrAdmin, isCustomer } = useAuth();
  const [reservations, setReservations] = useState([]);
  const [tables, setTables] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [form, setForm] = useState({ tableId: '', reservationTime: '', numberOfGuests: 2, notes: '' });
  const [submitting, setSubmitting] = useState(false);

  const loadReservations = async () => {
    try {
      const res = await getReservations();
      setReservations(res.data);
    } catch (err) {
      setError('Could not load reservations.');
    }
  };

  useEffect(() => {
    async function load() {
      setLoading(true);
      try {
        await loadReservations();
        if (isCustomer) {
          const tablesRes = await getTables();
          setTables(tablesRes.data.filter((t) => t.status === 'AVAILABLE'));
        }
      } finally {
        setLoading(false);
      }
    }
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await createReservation({
        tableId: Number(form.tableId),
        reservationTime: new Date(form.reservationTime).toISOString(),
        numberOfGuests: Number(form.numberOfGuests),
        notes: form.notes,
      });
      setForm({ tableId: '', reservationTime: '', numberOfGuests: 2, notes: '' });
      await loadReservations();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not create reservation.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleStatusChange = async (id, status) => {
    await updateReservationStatus(id, status);
    await loadReservations();
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this reservation?')) return;
    await deleteReservation(id);
    await loadReservations();
  };

  if (loading) return <Loader label="Loading reservations..." />;

  return (
    <div className="page">
      <h1>Reservations</h1>
      <ErrorMessage message={error} />

      {isCustomer && (
        <form className="inline-form" onSubmit={handleSubmit}>
          <h3>Book a table</h3>
          <div className="form-row">
            <div>
              <label>Table</label>
              <select name="tableId" value={form.tableId} onChange={handleChange} required>
                <option value="">Select a table</option>
                {tables.map((t) => (
                  <option key={t.id} value={t.id}>
                    Table {t.tableNumber} (seats {t.capacity})
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label>Date &amp; time</label>
              <input type="datetime-local" name="reservationTime" value={form.reservationTime} onChange={handleChange} required />
            </div>
            <div>
              <label>Guests</label>
              <input type="number" name="numberOfGuests" min="1" value={form.numberOfGuests} onChange={handleChange} required />
            </div>
          </div>
          <label>Notes (optional)</label>
          <input name="notes" value={form.notes} onChange={handleChange} />
          <button className="btn btn-primary" type="submit" disabled={submitting}>
            {submitting ? 'Booking...' : 'Book Table'}
          </button>
        </form>
      )}

      <table className="data-table">
        <thead>
          <tr>
            <th>#</th>
            {isStaffOrAdmin && <th>Customer</th>}
            <th>Table</th>
            <th>Date &amp; Time</th>
            <th>Guests</th>
            <th>Status</th>
            <th>Notes</th>
            {isStaffOrAdmin && <th>Actions</th>}
          </tr>
        </thead>
        <tbody>
          {reservations.map((r) => (
            <tr key={r.id}>
              <td>{r.id}</td>
              {isStaffOrAdmin && <td>{r.customer.fullName}</td>}
              <td>Table {r.table.tableNumber}</td>
              <td>{new Date(r.reservationTime).toLocaleString()}</td>
              <td>{r.numberOfGuests}</td>
              <td><StatusBadge status={r.status} /></td>
              <td>{r.notes}</td>
              {isStaffOrAdmin && (
                <td>
                  <select value={r.status} onChange={(e) => handleStatusChange(r.id, e.target.value)}>
                    {STATUS_OPTIONS.map((s) => <option key={s} value={s}>{s}</option>)}
                  </select>
                  <button className="link-danger" onClick={() => handleDelete(r.id)}>Delete</button>
                </td>
              )}
            </tr>
          ))}
          {reservations.length === 0 && (
            <tr><td colSpan={8} className="muted">No reservations yet.</td></tr>
          )}
        </tbody>
      </table>
    </div>
  );
}
