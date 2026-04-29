import { useEffect, useMemo } from 'react';
import { MapContainer, TileLayer, Polyline, Marker, Popup, useMap } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';

import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png';
import markerIcon from 'leaflet/dist/images/marker-icon.png';
import markerShadow from 'leaflet/dist/images/marker-shadow.png';

delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow,
});

const typeColors = {
  FLIGHT: '#1d4ed8',
  BUS: '#059669',
  SUBWAY: '#7c3aed',
  UBER: '#d97706',
};

function FitBounds({ positions }) {
  const map = useMap();
  useEffect(() => {
    if (positions.length >= 2) {
      map.fitBounds(positions, { padding: [40, 40] });
    } else if (positions.length === 1) {
      map.setView(positions[0], 10);
    }
  }, [map, positions]);
  return null;
}

export default function RouteMap({ route }) {
  const points = useMemo(() => {
    const pts = [];
    for (const leg of route.legs) {
      const ol = leg.originLocation;
      const dl = leg.destinationLocation;
      if (ol.latitude != null && ol.longitude != null) {
        if (!pts.find((p) => p.code === ol.locationCode)) {
          pts.push({ lat: ol.latitude, lng: ol.longitude, name: ol.name, code: ol.locationCode });
        }
      }
      if (dl.latitude != null && dl.longitude != null) {
        if (!pts.find((p) => p.code === dl.locationCode)) {
          pts.push({ lat: dl.latitude, lng: dl.longitude, name: dl.name, code: dl.locationCode });
        }
      }
    }
    return pts;
  }, [route]);

  if (points.length === 0) {
    return <p style={{ color: '#999', fontSize: 13, marginTop: 16 }}>No coordinates available for map display.</p>;
  }

  const positions = points.map((p) => [p.lat, p.lng]);

  const lines = route.legs
    .map((leg) => {
      const o = leg.originLocation;
      const d = leg.destinationLocation;
      if (o.latitude != null && o.longitude != null && d.latitude != null && d.longitude != null) {
        return {
          positions: [[o.latitude, o.longitude], [d.latitude, d.longitude]],
          color: typeColors[leg.transportationType] || '#333',
        };
      }
      return null;
    })
    .filter(Boolean);

  return (
    <div className="route-map">
      <MapContainer
        center={positions[0]}
        zoom={5}
        style={{ height: '100%', width: '100%' }}
        scrollWheelZoom={false}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <FitBounds positions={positions} />
        {points.map((p) => (
          <Marker key={p.code} position={[p.lat, p.lng]}>
            <Popup>{p.name} ({p.code})</Popup>
          </Marker>
        ))}
        {lines.map((l, i) => (
          <Polyline key={i} positions={l.positions} pathOptions={{ color: l.color, weight: 3 }} />
        ))}
      </MapContainer>
    </div>
  );
}
