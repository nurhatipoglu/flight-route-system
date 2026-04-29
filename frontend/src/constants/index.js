export const API_ENDPOINTS = {
  AUTH_LOGIN: '/api/auth/login',
  LOCATIONS: '/api/locations',
  TRANSPORTATIONS: '/api/transportations',
  ROUTES: '/api/routes',
};

export const ROUTE_PATHS = {
  LOGIN: '/login',
  ROUTES: '/routes',
  LOCATIONS: '/locations',
  TRANSPORTATIONS: '/transportations',
};

export const STORAGE_KEYS = {
  TOKEN: 'token',
  USER: 'user',
};

export const ROLES = {
  ADMIN: 'ROLE_ADMIN',
};

export const TRANSPORTATION_TYPES = ['FLIGHT', 'BUS', 'SUBWAY', 'UBER'];

export const OPERATING_DAYS = [
  { value: 1, label: 'Mon' },
  { value: 2, label: 'Tue' },
  { value: 3, label: 'Wed' },
  { value: 4, label: 'Thu' },
  { value: 5, label: 'Fri' },
  { value: 6, label: 'Sat' },
  { value: 7, label: 'Sun' },
];

export const EMPTY_LOCATION = {
  id: null, name: '', country: '', city: '', locationCode: '',
  latitude: null, longitude: null,
};

export const EMPTY_TRANSPORTATION = {
  id: null, originLocationId: 0, destinationLocationId: 0,
  transportationType: 'FLIGHT', operatingDays: [],
};

export const MESSAGES = {
  SELECT_ALL_FIELDS: 'Please select origin, destination and date.',
  SAME_ORIGIN_DEST: 'Origin and destination must be different.',
  ROUTE_FETCH_ERROR: 'Failed to fetch routes. Please try again.',
  INVALID_CREDENTIALS: 'Invalid username or password',
  CONFIRM_DELETE_LOCATION: 'Delete this location?',
  CONFIRM_DELETE_TRANSPORTATION: 'Delete this transportation?',
};
