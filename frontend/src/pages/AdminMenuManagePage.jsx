import React, { useEffect, useState } from 'react';
import { getCategories, createCategory, deleteCategory } from '../api/categoryApi';
import { getMenuItems, createMenuItem, updateMenuItem, deleteMenuItem } from '../api/menuItemApi';
import { uploadImage } from '../api/uploadApi';
import Loader from '../components/Loader';
import ErrorMessage from '../components/ErrorMessage';

const EMPTY_ITEM_FORM = {
  name: '', description: '', price: '', imageUrl: '', available: true, categoryId: '',
};

export default function AdminMenuManagePage() {
  const [categories, setCategories] = useState([]);
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [newCategoryName, setNewCategoryName] = useState('');
  const [newCategoryDesc, setNewCategoryDesc] = useState('');

  const [itemForm, setItemForm] = useState(EMPTY_ITEM_FORM);
  const [editingItemId, setEditingItemId] = useState(null);

  // Image can come from a typed URL or an uploaded file - "imageSource" tracks which the admin picked.
  const [imageSource, setImageSource] = useState('url'); // 'url' | 'upload'
  const [imageFile, setImageFile] = useState(null);
  const [imagePreview, setImagePreview] = useState('');
  const [uploading, setUploading] = useState(false);

  const loadAll = async () => {
    try {
      const [catRes, itemRes] = await Promise.all([getCategories(), getMenuItems(false)]);
      setCategories(catRes.data);
      setItems(itemRes.data);
    } catch (err) {
      setError('Could not load menu management data.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleAddCategory = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await createCategory({ name: newCategoryName, description: newCategoryDesc });
      setNewCategoryName('');
      setNewCategoryDesc('');
      await loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not create category.');
    }
  };

  const handleDeleteCategory = async (id) => {
    if (!window.confirm('Delete this category? Menu items using it must be removed first.')) return;
    try {
      await deleteCategory(id);
      await loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not delete category.');
    }
  };

  const handleItemFormChange = (e) => {
    const { name, value, type, checked } = e.target;
    setItemForm({ ...itemForm, [name]: type === 'checkbox' ? checked : value });
  };

  const handleFileChange = (e) => {
    const file = e.target.files?.[0] || null;
    setImageFile(file);
    setImagePreview(file ? URL.createObjectURL(file) : '');
  };

  const resetItemForm = () => {
    setItemForm(EMPTY_ITEM_FORM);
    setEditingItemId(null);
    setImageSource('url');
    setImageFile(null);
    setImagePreview('');
  };

  const handleItemSubmit = async (e) => {
    e.preventDefault();
    setError('');

    let imageUrl = itemForm.imageUrl;

    // If the admin chose "Upload image" and picked a file, upload it first
    // and use the URL the backend returns instead of the typed one.
    if (imageSource === 'upload' && imageFile) {
      setUploading(true);
      try {
        const res = await uploadImage(imageFile);
        imageUrl = res.data.url;
      } catch (err) {
        setError(err.response?.data?.message || 'Could not upload the image.');
        setUploading(false);
        return;
      }
      setUploading(false);
    }

    const payload = {
      name: itemForm.name,
      description: itemForm.description,
      price: Number(itemForm.price),
      imageUrl,
      available: itemForm.available,
      categoryId: Number(itemForm.categoryId),
    };

    try {
      if (editingItemId) {
        await updateMenuItem(editingItemId, payload);
      } else {
        await createMenuItem(payload);
      }
      resetItemForm();
      await loadAll();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not save menu item.');
    }
  };

  const handleEditItem = (item) => {
    setItemForm({
      name: item.name,
      description: item.description || '',
      price: item.price,
      imageUrl: item.imageUrl || '',
      available: item.available,
      categoryId: item.category.id,
    });
    setEditingItemId(item.id);
    setImageSource('url');
    setImageFile(null);
    setImagePreview(item.imageUrl || '');
  };

  const handleDeleteItem = async (id) => {
    if (!window.confirm('Delete this menu item?')) return;
    await deleteMenuItem(id);
    await loadAll();
  };

  if (loading) return <Loader label="Loading menu management..." />;

  return (
    <div className="page">
      <h1>Manage Menu</h1>
      <ErrorMessage message={error} />

      <section className="admin-section">
        <h2>Categories</h2>
        <form className="inline-form" onSubmit={handleAddCategory}>
          <div className="form-row">
            <div>
              <label>Name</label>
              <input value={newCategoryName} onChange={(e) => setNewCategoryName(e.target.value)} required />
            </div>
            <div>
              <label>Description</label>
              <input value={newCategoryDesc} onChange={(e) => setNewCategoryDesc(e.target.value)} />
            </div>
          </div>
          <button className="btn btn-primary" type="submit">Add Category</button>
        </form>

        <ul className="pill-list">
          {categories.map((cat) => (
            <li key={cat.id} className="pill">
              {cat.name}
              <button className="link-danger" onClick={() => handleDeleteCategory(cat.id)}>×</button>
            </li>
          ))}
        </ul>
      </section>

      <section className="admin-section">
        <h2>Menu Items</h2>
        <form className="inline-form" onSubmit={handleItemSubmit}>
          <h3>{editingItemId ? `Edit Item #${editingItemId}` : 'Add a new item'}</h3>
          <div className="form-row">
            <div>
              <label>Name</label>
              <input name="name" value={itemForm.name} onChange={handleItemFormChange} required />
            </div>
            <div>
              <label>Price (TZS)</label>
              <input type="number" name="price" min="0" step="0.01" value={itemForm.price} onChange={handleItemFormChange} required />
            </div>
            <div>
              <label>Category</label>
              <select name="categoryId" value={itemForm.categoryId} onChange={handleItemFormChange} required>
                <option value="">Select category</option>
                {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </div>
          </div>
          <label>Description</label>
          <input name="description" value={itemForm.description} onChange={handleItemFormChange} />

          <label>Image</label>
          <div className="image-source-toggle">
            <button
              type="button"
              className={`chip ${imageSource === 'url' ? 'chip-active' : ''}`}
              onClick={() => setImageSource('url')}
            >
              Use a URL
            </button>
            <button
              type="button"
              className={`chip ${imageSource === 'upload' ? 'chip-active' : ''}`}
              onClick={() => setImageSource('upload')}
            >
              Upload a picture
            </button>
          </div>

          {imageSource === 'url' ? (
            <input
              name="imageUrl"
              placeholder="https://..."
              value={itemForm.imageUrl}
              onChange={(e) => { handleItemFormChange(e); setImagePreview(e.target.value); }}
            />
          ) : (
            <input type="file" accept="image/png,image/jpeg,image/webp,image/gif" onChange={handleFileChange} />
          )}

          {imagePreview && (
            <img src={imagePreview} alt="Preview" className="image-preview" />
          )}

          <label className="checkbox-label">
            <input type="checkbox" name="available" checked={itemForm.available} onChange={handleItemFormChange} />
            Available
          </label>
          <div>
            <button className="btn btn-primary" type="submit" disabled={uploading}>
              {uploading ? 'Uploading image...' : editingItemId ? 'Save Changes' : 'Add Item'}
            </button>
            {editingItemId && <button type="button" className="btn btn-ghost" onClick={resetItemForm}>Cancel</button>}
          </div>
        </form>

        <table className="data-table">
          <thead>
            <tr>
              <th>#</th><th>Name</th><th>Category</th><th>Price</th><th>Available</th><th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {items.map((item) => (
              <tr key={item.id}>
                <td>{item.id}</td>
                <td>{item.name}</td>
                <td>{item.category?.name}</td>
                <td>TZS {Number(item.price).toLocaleString()}</td>
                <td>{item.available ? 'Yes' : 'No'}</td>
                <td>
                  <button className="link" onClick={() => handleEditItem(item)}>Edit</button>
                  <button className="link-danger" onClick={() => handleDeleteItem(item.id)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </div>
  );
}
