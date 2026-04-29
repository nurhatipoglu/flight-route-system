import RouteMap from './RouteMap';

const typeColors = {
  FLIGHT: '#1d4ed8',
  BUS: '#059669',
  SUBWAY: '#7c3aed',
  UBER: '#d97706',
};

export default function RouteDetailPanel({ route, onClose }) {
  return (
    <div className="detail-panel">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h3>Route Details</h3>
        <button className="btn btn-secondary btn-sm" onClick={onClose}>Close</button>
      </div>

      {route.legs.map((leg, i) => (
        <div className="segment-card" key={i}>
          <div className="type" style={{ color: typeColors[leg.transportationType] || '#333' }}>
            {leg.order}. {leg.transportationType}
          </div>
          <div className="locations">
            <strong>{leg.originLocation.name}</strong> ({leg.originLocation.locationCode})
            <span style={{ margin: '0 8px', color: '#999' }}>&rarr;</span>
            <strong>{leg.destinationLocation.name}</strong> ({leg.destinationLocation.locationCode})
          </div>
        </div>
      ))}

      <RouteMap route={route} />
    </div>
  );
}
