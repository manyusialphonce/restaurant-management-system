import React from 'react';

/** Reusable card for displaying a single menu item, optionally with admin actions or an "Add to order" action. */
export default function MenuItemCard({ item, onAdd, onEdit, onDelete }) {
  return (
    <div className={`menu-card ${!item.available ? 'menu-card-unavailable' : ''}`}>
      {item.imageUrl && <img src={item.imageUrl} alt={item.name} className="menu-card-image" />}
      <div className="menu-card-body">
        <div className="menu-card-header">
          <h3>{item.name}</h3>
          <span className="price">TZS {Number(item.price).toLocaleString()}</span>
        </div>
        <p className="category-tag">{item.category?.name}</p>
        <p className="description">{item.description}</p>
        {!item.available && <span className="badge badge-muted">Unavailable</span>}

        <div className="menu-card-actions">
          {onAdd && (
            <button className="btn btn-primary btn-sm" disabled={!item.available} onClick={() => onAdd(item)}>
              Add to Order
            </button>
          )}
          {onEdit && (
            <button className="btn btn-ghost btn-sm" onClick={() => onEdit(item)}>Edit</button>
          )}
          {onDelete && (
            <button className="btn btn-danger btn-sm" onClick={() => onDelete(item)}>Delete</button>
          )}
        </div>
      </div>
    </div>
  );
}
