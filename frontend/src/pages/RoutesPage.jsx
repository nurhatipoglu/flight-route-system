import { useEffect, useState } from 'react';
import api from '../api/client';
import { API_ENDPOINTS, MESSAGES } from '../constants';
import RouteDetailPanel from '../components/RouteDetailPanel';

export default function RoutesPage() {
  const [locations, setLocations] = useState([]);
  const [originId, setOriginId] = useState('');
  const [destinationId, setDestinationId] = useState('');
  const [date, setDate] = useState('');
  const [routes, setRoutes] = useState([]);
  const [selected, setSelected] = useState(null);
  const [searched, setSearched] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    let cancelled = false;
    api.get(API_ENDPOINTS.LOCATIONS)
      .then(({ data }) => { if (!cancelled) setLocations(data); })
      .catch(() => { if (!cancelled) setLocations([]); });
    return () => { cancelled = true; };
  }, []);

  const search = async () => {
    if (!originId || !destinationId || !date) {
      setError(MESSAGES.SELECT_ALL_FIELDS);
      return;
    }
    if (originId === destinationId) {
      setError(MESSAGES.SAME_ORIGIN_DEST);
      return;
    }
    setError('');
    setLoading(true);
    try {
      const { data } = await api.get(API_ENDPOINTS.ROUTES, {
        params: { originId, destinationId, date },
      });
      setRoutes(data);
      setSelected(null);
      setSearched(true);
    } catch (e) {
      setError(MESSAGES.ROUTE_FETCH_ERROR);
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const legSummary = (route) =>
    route.legs.map((l) => (
      <span key={l.order} style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
        {l.order > 1 && <span className="leg-arrow">&rarr;</span>}
        <span className={`leg-badge ${l.transportationType}`}>
          {l.transportationType}: {l.originLocation.locationCode} &rarr; {l.destinationLocation.locationCode}
        </span>
      </span>
    ));

  return (
    <>
      <div className="page-header">
        <h2>Route Search</h2>
      </div>

      <div className="card" style={{ marginBottom: 20 }}>
        <div className="search-bar">
          <div className="form-group">
            <label htmlFor="origin-select">Origin</label>
            <select
              id="origin-select"
              value={originId}
              onChange={(e) => setOriginId(e.target.value)}
            >
              <option value="">Select origin</option>
              {locations.map((l) => (
                <option key={l.id} value={String(l.id)}>{l.name} ({l.locationCode})</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label htmlFor="dest-select">Destination</label>
            <select
              id="dest-select"
              value={destinationId}
              onChange={(e) => setDestinationId(e.target.value)}
            >
              <option value="">Select destination</option>
              {locations.map((l) => (
                <option key={l.id} value={String(l.id)}>{l.name} ({l.locationCode})</option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label htmlFor="date-input">Date</label>
            <input
              id="date-input"
              type="date"
              value={date}
              onChange={(e) => setDate(e.target.value)}
            />
          </div>
          <button className="btn btn-primary" onClick={search} disabled={loading}>
            {loading ? 'Searching…' : 'Search'}
          </button>
        </div>
        {error && (
          <p style={{ color: '#dc2626', fontSize: 13, marginTop: 8 }}>{error}</p>
        )}
      </div>

      {searched && !loading && (
        <div className="route-list">
          {routes.length === 0 ? (
            <div className="card" style={{ textAlign: 'center', color: '#999' }}>
              No routes found for the selected criteria.
            </div>
          ) : (
            <>
              <p style={{ fontSize: 13, color: '#6b7280', marginBottom: 8 }}>
                {routes.length} route{routes.length > 1 ? 's' : ''} found. Click a route for details.
              </p>
              {routes.map((r, i) => (
                <div
                  key={i}
                  role="button"
                  tabIndex={0}
                  className={`route-item ${selected === r ? 'selected' : ''}`}
                  onClick={() => setSelected(r)}
                  onKeyDown={(e) => e.key === 'Enter' && setSelected(r)}
                >
                  {legSummary(r)}
                </div>
              ))}
            </>
          )}
        </div>
      )}

      {selected && (
        <RouteDetailPanel route={selected} onClose={() => setSelected(null)} />
      )}
    </>
  );
}
