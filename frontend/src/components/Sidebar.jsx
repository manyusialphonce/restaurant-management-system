import React from 'react';
import { NavLink } from 'react-router-dom';
import {
  Home, UtensilsCrossed, CalendarCheck, ClipboardList, LayoutGrid, Settings, X,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Sidebar({ open, onClose }) {
  const { isAuthenticated, isStaffOrAdmin, isAdmin } = useAuth();

  const linkClass = ({ isActive }) => `sidebar-link ${isActive ? 'sidebar-link-active' : ''}`;

  return (
    <>
      {open && <div className="sidebar-backdrop" onClick={onClose} />}
      <aside className={`sidebar ${open ? 'sidebar-open' : ''}`}>
        <div className="sidebar-header">
          <span>Navigation</span>
          <button className="sidebar-close" onClick={onClose} aria-label="Close menu">
            <X size={18} />
          </button>
        </div>

        <nav className="sidebar-nav">
          <NavLink to="/" end className={linkClass} onClick={onClose}>
            <Home size={18} /> Home
          </NavLink>
          <NavLink to="/menu" className={linkClass} onClick={onClose}>
            <UtensilsCrossed size={18} /> Menu
          </NavLink>

          {isAuthenticated && (
            <>
              <NavLink to="/reservations" className={linkClass} onClick={onClose}>
                <CalendarCheck size={18} /> Reservations
              </NavLink>
              <NavLink to="/orders" className={linkClass} onClick={onClose}>
                <ClipboardList size={18} /> Orders
              </NavLink>
            </>
          )}

          {isStaffOrAdmin && (
            <NavLink to="/tables" className={linkClass} onClick={onClose}>
              <LayoutGrid size={18} /> Tables
            </NavLink>
          )}

          {isAdmin && (
            <NavLink to="/admin/menu" className={linkClass} onClick={onClose}>
              <Settings size={18} /> Manage Menu
            </NavLink>
          )}
        </nav>
      </aside>
    </>
  );
}
