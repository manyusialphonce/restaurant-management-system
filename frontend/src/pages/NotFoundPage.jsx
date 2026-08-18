import React from 'react';
import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <div className="page center-page">
      <h1>404</h1>
      <p className="muted">The page you're looking for doesn't exist.</p>
      <Link className="btn btn-primary" to="/">Go Home</Link>
    </div>
  );
}
