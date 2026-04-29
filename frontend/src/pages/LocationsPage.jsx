import { useEffect, useState, useMemo } from 'react';
import api from '../api/client';
import { API_ENDPOINTS, EMPTY_LOCATION, MESSAGES } from '../constants';

export default function LocationsPage() {
  const [locations, setLocations] = useState([]);
  const [editing, setEditing] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [sortKey, setSortKey] = useState('locationCode');
  const [sortDir, setSortDir] = useState('asc');

  const load = async () => {
    const { data } = await api.get(API_ENDPOINTS.LOCATIONS);
    setLocations(data);
  };

  useEffect(() => { load(); }, []);

  const handleSort = (key) => {
    if (sortKey === key) {
      setSortDir(sortDir === 'asc' ? 'desc' : 'asc');
    } else {
      setSortKey(key);
      setSortDir('asc');
    }
  };

  const sorted = useMemo(() => {
    return [...locations].sort((a, b) => {
      const aVal = a[sortKey];
      const bVal = b[sortKey];
      if (aVal == null && bVal == null) return 0;
      if (aVal == null) return 1;
      if (bVal == null) return -1;
      const cmp = typeof aVal === 'number' && typeof bVal === 'number'
        ? aVal - bVal
        : String(aVal).localeCompare(String(bVal));
      return sortDir === 'asc' ? cmp : -cmp;
    });
  }, [locations, sortKey, sortDir]);

  const sortIcon = (key) => (
    <span className="sort-indicator">{sortKey === key ? (sortDir === 'asc' ? '▲' : '▼') : '▲'}</span>
  );

  const thClass = (key) => `sortable${sortKey === key ? ' active' : ''}`;

  const openNew = () => { setEditing({ ...EMPTY_LOCATION }); setShowModal(true); };
  const openEdit = (l) => { setEditing({ ...l }); setShowModal(true); };
  const close = () => { setShowModal(false); setEditing(null); };

  const handleSave = async (e) => {
    e.preventDefault();
    if (!editing) return;
    if (editing.id) {
      await api.put(`${API_ENDPOINTS.LOCATIONS}/${editing.id}`, editing);
    } else {
      await api.post(API_ENDPOINTS.LOCATIONS, editing);
    }
    close();
    load();
  };

  const handleDelete = async (id) => {
    if (!confirm(MESSAGES.CONFIRM_DELETE_LOCATION)) return;
    await api.delete(`${API_ENDPOINTS.LOCATIONS}/${id}`);
    load();
  };

  return (
    <>
      <div className="page-header">
        <h2>Locations</h2>
        <button className="btn btn-primary" onClick={openNew}>+ Add Location</button>
      </div>

      <div className="card table-wrapper">
        <table>
          <thead>
            <tr>
              <th className={thClass('locationCode')} onClick={() => handleSort('locationCode')}>Code{sortIcon('locationCode')}</th>
              <th className={thClass('name')} onClick={() => handleSort('name')}>Name{sortIcon('name')}</th>
              <th className={thClass('city')} onClick={() => handleSort('city')}>City{sortIcon('city')}</th>
              <th className={thClass('country')} onClick={() => handleSort('country')}>Country{sortIcon('country')}</th>
              <th className={thClass('latitude')} onClick={() => handleSort('latitude')}>Lat{sortIcon('latitude')}</th>
              <th className={thClass('longitude')} onClick={() => handleSort('longitude')}>Lng{sortIcon('longitude')}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {sorted.map((l) => (
              <tr key={l.id}>
                <td>{l.locationCode}</td>
                <td>{l.name}</td>
                <td>{l.city}</td>
                <td>{l.country}</td>
                <td>{l.latitude ?? '-'}</td>
                <td>{l.longitude ?? '-'}</td>
                <td>
                  <button className="btn btn-secondary btn-sm" onClick={() => openEdit(l)}>Edit</button>{' '}
                  <button className="btn btn-danger btn-sm" onClick={() => handleDelete(l.id)}>Del</button>
                </td>
              </tr>
            ))}
            {locations.length === 0 && (
              <tr><td colSpan={7} style={{ textAlign: 'center', color: '#999' }}>No locations yet</td></tr>
            )}
          </tbody>
        </table>
      </div>

      {showModal && editing && (
        <div className="modal-overlay" onClick={close}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h2>{editing.id ? 'Edit Location' : 'New Location'}</h2>
            <form onSubmit={handleSave}>
              <div className="form-group">
                <label>Location Code</label>
                <input value={editing.locationCode}
                       onChange={(e) => setEditing({ ...editing, locationCode: e.target.value })} required />
              </div>
              <div className="form-group">
                <label>Name</label>
                <input value={editing.name}
                       onChange={(e) => setEditing({ ...editing, name: e.target.value })} required />
              </div>
              <div className="form-group">
                <label>City</label>
                <input value={editing.city}
                       onChange={(e) => setEditing({ ...editing, city: e.target.value })} required />
              </div>
              <div className="form-group">
                <label>Country</label>
                <input value={editing.country}
                       onChange={(e) => setEditing({ ...editing, country: e.target.value })} required />
              </div>
              <div className="form-group">
                <label>Latitude</label>
                <input type="number" step="any"
                       value={editing.latitude ?? ''}
                       onChange={(e) => setEditing({ ...editing, latitude: e.target.value ? +e.target.value : null })} />
              </div>
              <div className="form-group">
                <label>Longitude</label>
                <input type="number" step="any"
                       value={editing.longitude ?? ''}
                       onChange={(e) => setEditing({ ...editing, longitude: e.target.value ? +e.target.value : null })} />
              </div>
              <div className="modal-actions">
                <button type="button" className="btn btn-secondary" onClick={close}>Cancel</button>
                <button type="submit" className="btn btn-primary">Save</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </>
  );
}
