import { useEffect, useState, useMemo } from 'react';
import api from '../api/client';
import { API_ENDPOINTS, TRANSPORTATION_TYPES, OPERATING_DAYS, EMPTY_TRANSPORTATION, MESSAGES } from '../constants';

export default function TransportationsPage() {
  const [items, setItems] = useState([]);
  const [locations, setLocations] = useState([]);
  const [editing, setEditing] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [sortKey, setSortKey] = useState('transportationType');
  const [sortDir, setSortDir] = useState('asc');

  const load = async () => {
    const [t, l] = await Promise.all([
      api.get(API_ENDPOINTS.TRANSPORTATIONS),
      api.get(API_ENDPOINTS.LOCATIONS),
    ]);
    setItems(t.data);
    setLocations(l.data);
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

  const getSortValue = (t, key) => {
    switch (key) {
      case 'transportationType': return t.transportationType;
      case 'origin': return `${t.originLocationName ?? ''} (${t.originLocationCode ?? ''})`;
      case 'destination': return `${t.destinationLocationName ?? ''} (${t.destinationLocationCode ?? ''})`;
      case 'operatingDays': return t.operatingDays.length;
      default: return '';
    }
  };

  const sorted = useMemo(() => {
    return [...items].sort((a, b) => {
      const aVal = getSortValue(a, sortKey);
      const bVal = getSortValue(b, sortKey);
      const cmp = typeof aVal === 'number' && typeof bVal === 'number'
        ? aVal - bVal
        : String(aVal).localeCompare(String(bVal));
      return sortDir === 'asc' ? cmp : -cmp;
    });
  }, [items, sortKey, sortDir]);

  const sortIcon = (key) => (
    <span className="sort-indicator">{sortKey === key ? (sortDir === 'asc' ? '▲' : '▼') : '▲'}</span>
  );

  const thClass = (key) => `sortable${sortKey === key ? ' active' : ''}`;

  const openNew = () => { setEditing({ ...EMPTY_TRANSPORTATION }); setShowModal(true); };
  const openEdit = (t) => { setEditing({ ...t, operatingDays: [...t.operatingDays] }); setShowModal(true); };
  const close = () => { setShowModal(false); setEditing(null); };

  const toggleDay = (day) => {
    if (!editing) return;
    const days = editing.operatingDays.includes(day)
      ? editing.operatingDays.filter((d) => d !== day)
      : [...editing.operatingDays, day].sort();
    setEditing({ ...editing, operatingDays: days });
  };

  const handleSave = async (e) => {
    e.preventDefault();
    if (!editing) return;
    if (editing.id) {
      await api.put(`${API_ENDPOINTS.TRANSPORTATIONS}/${editing.id}`, editing);
    } else {
      await api.post(API_ENDPOINTS.TRANSPORTATIONS, editing);
    }
    close();
    load();
  };

  const handleDelete = async (id) => {
    if (!confirm(MESSAGES.CONFIRM_DELETE_TRANSPORTATION)) return;
    await api.delete(`${API_ENDPOINTS.TRANSPORTATIONS}/${id}`);
    load();
  };

  const dayNames = (days) =>
    days.map((d) => OPERATING_DAYS.find((x) => x.value === d)?.label).join(', ');

  return (
    <>
      <div className="page-header">
        <h2>Transportations</h2>
        <button className="btn btn-primary" onClick={openNew}>+ Add Transportation</button>
      </div>

      <div className="card table-wrapper">
        <table>
          <thead>
            <tr>
              <th className={thClass('transportationType')} onClick={() => handleSort('transportationType')}>Type{sortIcon('transportationType')}</th>
              <th className={thClass('origin')} onClick={() => handleSort('origin')}>Origin{sortIcon('origin')}</th>
              <th className={thClass('destination')} onClick={() => handleSort('destination')}>Destination{sortIcon('destination')}</th>
              <th className={thClass('operatingDays')} onClick={() => handleSort('operatingDays')}>Operating Days{sortIcon('operatingDays')}</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {sorted.map((t) => (
              <tr key={t.id}>
                <td><span className={`leg-badge ${t.transportationType}`}>{t.transportationType}</span></td>
                <td>{t.originLocationName} ({t.originLocationCode})</td>
                <td>{t.destinationLocationName} ({t.destinationLocationCode})</td>
                <td>{dayNames(t.operatingDays)}</td>
                <td>
                  <button className="btn btn-secondary btn-sm" onClick={() => openEdit(t)}>Edit</button>{' '}
                  <button className="btn btn-danger btn-sm" onClick={() => handleDelete(t.id)}>Del</button>
                </td>
              </tr>
            ))}
            {items.length === 0 && (
              <tr><td colSpan={5} style={{ textAlign: 'center', color: '#999' }}>No transportations yet</td></tr>
            )}
          </tbody>
        </table>
      </div>

      {showModal && editing && (
        <div className="modal-overlay" onClick={close}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h2>{editing.id ? 'Edit Transportation' : 'New Transportation'}</h2>
            <form onSubmit={handleSave}>
              <div className="form-group">
                <label>Type</label>
                <select value={editing.transportationType}
                        onChange={(e) => setEditing({ ...editing, transportationType: e.target.value })}>
                  {TRANSPORTATION_TYPES.map((t) => <option key={t} value={t}>{t}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label>Origin</label>
                <select value={editing.originLocationId || ''}
                        onChange={(e) => setEditing({ ...editing, originLocationId: +e.target.value })}>
                  <option value="">Select origin</option>
                  {locations.map((l) => (
                    <option key={l.id} value={l.id}>{l.name} ({l.locationCode})</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label>Destination</label>
                <select value={editing.destinationLocationId || ''}
                        onChange={(e) => setEditing({ ...editing, destinationLocationId: +e.target.value })}>
                  <option value="">Select destination</option>
                  {locations.map((l) => (
                    <option key={l.id} value={l.id}>{l.name} ({l.locationCode})</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label>Operating Days</label>
                <div className="days-group">
                  {OPERATING_DAYS.map((d) => (
                    <label key={d.value} className="day-checkbox">
                      <input type="checkbox" checked={editing.operatingDays.includes(d.value)}
                             onChange={() => toggleDay(d.value)} />
                      {d.label}
                    </label>
                  ))}
                </div>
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
