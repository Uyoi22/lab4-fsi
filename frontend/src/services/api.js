const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      headers: {
        'Content-Type': 'application/json',
        ...(options.headers || {})
      },
      ...options
    });
  } catch {
    throw new Error('No se pudo conectar con el servidor backend (http://localhost:8080). Verifica que esté ejecutándose.');
  }

  if (!response.ok) {
    let errorMessage = `Error ${response.status}`;
    let fieldErrors = {};
    try {
      const data = await response.json();
      errorMessage = data.message || errorMessage;
      fieldErrors = data.fieldErrors || {};
    } catch {
      // ignore non-json error body
    }
    const err = new Error(errorMessage);
    err.fieldErrors = fieldErrors;
    err.status = response.status;
    throw err;
  }

  return response.json();
}

export const api = {
  getDashboardSummary: () => request('/dashboard/summary'),

  getProducts: ({ search = '', category = '', criticalOnly = false, staleOnly = false } = {}) => {
    const params = new URLSearchParams();
    if (search.trim()) params.set('search', search.trim());
    if (category) params.set('category', category);
    if (criticalOnly) params.set('criticalOnly', 'true');
    if (staleOnly) params.set('staleOnly', 'true');
    const query = params.toString();
    return request(`/products${query ? `?${query}` : ''}`);
  },

  createProduct: (payload) =>
    request('/products', { method: 'POST', body: JSON.stringify(payload) }),

  updateProduct: (id, payload) =>
    request(`/products/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),

  getSuppliers: () => request('/suppliers'),

  createSupplier: (payload) =>
    request('/suppliers', { method: 'POST', body: JSON.stringify(payload) }),

  getPurchaseOrderSuggestions: () => request('/purchase-orders/suggestions'),

  getPurchaseOrders: () => request('/purchase-orders'),

  approvePurchaseOrder: (payload) =>
    request('/purchase-orders', { method: 'POST', body: JSON.stringify(payload) })
};

export function formatCurrency(value) {
  const numeric = Number(value ?? 0);
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
    minimumFractionDigits: 2
  }).format(numeric);
}
