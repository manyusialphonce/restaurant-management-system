import React, { useEffect, useState } from 'react';
import { getOrders, updateOrderStatus, deleteOrder } from '../api/orderApi';
import { useAuth } from '../context/AuthContext';
import Loader from '../components/Loader';
import ErrorMessage from '../components/ErrorMessage';
import StatusBadge from '../components/StatusBadge';

const STATUS_OPTIONS = ['PENDING', 'PREPARING', 'READY', 'SERVED', 'PAID', 'CANCELLED'];

export default function OrdersPage() {
  const { isStaffOrAdmin } = useAuth();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadOrders = async () => {
    try {
      const res = await getOrders();
      setOrders(res.data);
    } catch (err) {
      setError('Could not load orders.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadOrders();
  }, []);

  const handleStatusChange = async (id, status) => {
    await updateOrderStatus(id, status);
    await loadOrders();
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this order?')) return;
    await deleteOrder(id);
    await loadOrders();
  };

  if (loading) return <Loader label="Loading orders..." />;

  return (
    <div className="page">
      <h1>Orders</h1>
      <ErrorMessage message={error} />

      {orders.length === 0 && <p className="muted">No orders yet. Head to the Menu page to place one!</p>}

      <div className="order-list">
        {orders.map((order) => (
          <div key={order.id} className="order-card">
            <div className="order-card-header">
              <div>
                <strong>Order #{order.id}</strong>
                {isStaffOrAdmin && <span className="muted"> · {order.customer.fullName}</span>}
                {order.table && <span className="muted"> · Table {order.table.tableNumber}</span>}
              </div>
              <StatusBadge status={order.status} />
            </div>

            <ul className="order-items-list">
              {order.items.map((item) => (
                <li key={item.id}>
                  {item.menuItem.name} × {item.quantity}
                  <span> — TZS {Number(item.subtotal).toLocaleString()}</span>
                </li>
              ))}
            </ul>

            <div className="order-card-footer">
              <strong>Total: TZS {Number(order.totalAmount).toLocaleString()}</strong>
              {isStaffOrAdmin && (
                <div>
                  <select value={order.status} onChange={(e) => handleStatusChange(order.id, e.target.value)}>
                    {STATUS_OPTIONS.map((s) => <option key={s} value={s}>{s}</option>)}
                  </select>
                  <button className="link-danger" onClick={() => handleDelete(order.id)}>Delete</button>
                </div>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
