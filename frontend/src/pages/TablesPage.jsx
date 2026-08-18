import React, { useEffect, useState } from 'react';
import { getTables, createTable, updateTable, deleteTable } from '../api/tableApi';
import { useAuth } from '../context/AuthContext';
import Loader from '../components/Loader';
import ErrorMessage from '../components/ErrorMessage';
import StatusBadge from '../components/StatusBadge';

const STATUS_OPTIONS = ['AVAILABLE', 'OCCUPIED', 'RESERVED'];
const EMPTY_FORM = { tableNumber: '', capacity: '', status: 'AVAILABLE' };

export default function TablesPage() {
  const { isAdmin } = useAuth();
  const [tables, setTables] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);

  const loadTables = async () => {
    try {
      const res = await getTables();
      setTables(res.data);
    } catch (err) {
      setError('Could not load tables.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadTables();
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const resetForm = () => {
    setForm(EMPTY_FORM);
    setEditingId(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    const payload = {
      tableNumber: Number(form.tableNumber),
      capacity: Number(form.capacity),
      status: form.status,
    };
    try {
      if (editingId) {
        await updateTable(editingId, payload);
      } else {
        await createTable(payload);
      }
      resetForm();
      await loadTables();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not save table.');
    }
  };

  const handleEdit = (table) => {
    setForm({ tableNumber: table.tableNumber, capacity: table.capacity, status: table.status });
    setEditingId(table.id);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this table?')) return;
    await deleteTable(id);
    await loadTables();
  };

  if (loading) return <Loader label="Loading tables..." />;

  return (
    <div className="page">
      <h1>Tables</h1>
      <ErrorMessage message={error} />

      <form className="inline-form" onSubmit={handleSubmit}>
        <h3>{editingId ? `Edit Table #${editingId}` : 'Add a new table'}</h3>
        <div className="form-row">
          <div>
            <label>Table number</label>
            <input type="number" name="tableNumber" min="1" value={form.tableNumber} onChange={handleChange} required />
          </div>
          <div>
            <label>Capacity</label>
            <input type="number" name="capacity" min="1" value={form.capacity} onChange={handleChange} required />
          </div>
          <div>
            <label>Status</label>
            <select name="status" value={form.status} onChange={handleChange}>
              {STATUS_OPTIONS.map((s) => <option key={s} value={s}>{s}</option>)}
            </select>
          </div>
        </div>
        <button className="btn btn-primary" type="submit">{editingId ? 'Save Changes' : 'Add Table'}</button>
        {editingId && <button type="button" className="btn btn-ghost" onClick={resetForm}>Cancel</button>}
      </form>

      <table className="data-table">
        <thead>
          <tr>
            <th>#</th>
            <th>Table Number</th>
            <th>Capacity</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {tables.map((t) => (
            <tr key={t.id}>
              <td>{t.id}</td>
              <td>{t.tableNumber}</td>
              <td>{t.capacity}</td>
              <td><StatusBadge status={t.status} /></td>
              <td>
                <button className="link" onClick={() => handleEdit(t)}>Edit</button>
                {isAdmin && <button className="link-danger" onClick={() => handleDelete(t.id)}>Delete</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
