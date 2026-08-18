import React, { useEffect, useMemo, useState } from 'react';
import { getMenuItems } from '../api/menuItemApi';
import { getCategories } from '../api/categoryApi';
import { createOrder } from '../api/orderApi';
import { useAuth } from '../context/AuthContext';
import MenuItemCard from '../components/MenuItemCard';
import Loader from '../components/Loader';
import ErrorMessage from '../components/ErrorMessage';

export default function MenuPage() {
  const { isCustomer } = useAuth();
  const [items, setItems] = useState([]);
  const [categories, setCategories] = useState([]);
  const [activeCategory, setActiveCategory] = useState('ALL');
  const [cart, setCart] = useState({}); // { menuItemId: { item, quantity } }
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [placingOrder, setPlacingOrder] = useState(false);
  const [orderMessage, setOrderMessage] = useState('');

  useEffect(() => {
    async function load() {
      try {
        const [itemsRes, categoriesRes] = await Promise.all([
          getMenuItems(true),
          getCategories(),
        ]);
        setItems(itemsRes.data);
        setCategories(categoriesRes.data);
      } catch (err) {
        setError('Could not load the menu. Please try again later.');
      } finally {
        setLoading(false);
      }
    }
    load();
  }, []);

  const filteredItems = useMemo(() => {
    if (activeCategory === 'ALL') return items;
    return items.filter((item) => item.category?.id === activeCategory);
  }, [items, activeCategory]);

  const addToCart = (item) => {
    setCart((prev) => {
      const existing = prev[item.id];
      return {
        ...prev,
        [item.id]: { item, quantity: existing ? existing.quantity + 1 : 1 },
      };
    });
  };

  const removeFromCart = (itemId) => {
    setCart((prev) => {
      const copy = { ...prev };
      delete copy[itemId];
      return copy;
    });
  };

  const cartEntries = Object.values(cart);
  const cartTotal = cartEntries.reduce((sum, { item, quantity }) => sum + item.price * quantity, 0);

  const handlePlaceOrder = async () => {
    setOrderMessage('');
    setPlacingOrder(true);
    try {
      await createOrder({
        items: cartEntries.map(({ item, quantity }) => ({ menuItemId: item.id, quantity })),
      });
      setCart({});
      setOrderMessage('Order placed successfully! Track it on the Orders page.');
    } catch (err) {
      setOrderMessage(err.response?.data?.message || 'Could not place order.');
    } finally {
      setPlacingOrder(false);
    }
  };

  if (loading) return <Loader label="Loading menu..." />;

  return (
    <div className="page">
      <h1>Our Menu</h1>
      <ErrorMessage message={error} />

      <div className="category-filters">
        <button
          className={`chip ${activeCategory === 'ALL' ? 'chip-active' : ''}`}
          onClick={() => setActiveCategory('ALL')}
        >
          All
        </button>
        {categories.map((cat) => (
          <button
            key={cat.id}
            className={`chip ${activeCategory === cat.id ? 'chip-active' : ''}`}
            onClick={() => setActiveCategory(cat.id)}
          >
            {cat.name}
          </button>
        ))}
      </div>

      <div className="menu-layout">
        <div className="menu-grid">
          {filteredItems.map((item) => (
            <MenuItemCard key={item.id} item={item} onAdd={isCustomer ? addToCart : undefined} />
          ))}
          {filteredItems.length === 0 && <p className="muted">No items in this category yet.</p>}
        </div>

        {isCustomer && (
          <aside className="cart-panel">
            <h3>Your Order</h3>
            {cartEntries.length === 0 && <p className="muted small">No items added yet.</p>}
            {cartEntries.map(({ item, quantity }) => (
              <div key={item.id} className="cart-row">
                <span>{item.name} × {quantity}</span>
                <span>TZS {(item.price * quantity).toLocaleString()}</span>
                <button className="link-danger" onClick={() => removeFromCart(item.id)}>Remove</button>
              </div>
            ))}
            {cartEntries.length > 0 && (
              <>
                <div className="cart-total">
                  <strong>Total</strong>
                  <strong>TZS {cartTotal.toLocaleString()}</strong>
                </div>
                <button className="btn btn-primary btn-block" onClick={handlePlaceOrder} disabled={placingOrder}>
                  {placingOrder ? 'Placing order...' : 'Place Order'}
                </button>
              </>
            )}
            {orderMessage && <p className="muted small">{orderMessage}</p>}
          </aside>
        )}
      </div>
    </div>
  );
}
