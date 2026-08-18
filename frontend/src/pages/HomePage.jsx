import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function HomePage() {
  const { isAuthenticated, user } = useAuth();

  return (
    <div className="hero">
      <div className="hero-content">
        <h1>Welcome{isAuthenticated ? `, ${user.fullName}` : ''} 👋</h1>
        <p className="muted">
          Browse our menu, reserve a table, and track your orders — all in one place.
        </p>
        <div className="hero-actions">
          <Link className="btn btn-primary" to="/menu">Browse Menu</Link>
          {isAuthenticated ? (
            <Link className="btn btn-ghost" to="/reservations">My Reservations</Link>
          ) : (
            <Link className="btn btn-ghost" to="/register">Create an Account</Link>
          )}
        </div>
      </div>
    </div>
  );
}
