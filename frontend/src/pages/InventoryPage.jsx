import { useCallback, useEffect, useState } from 'react';
import { api, formatCurrency } from '../services/api';
import { EmptyState, ErrorBanner, LoadingBanner, SuccessBanner } from '../components/StatusBanner';
import { ProductModal } from '../components/ProductModal';

const CATEGORIES = [
  'Portátiles',
  'Computadores',
  'Servidores y UPS',
  'Componentes',
  'Software',
  'Accesorios'
];

export function InventoryPage({ initialFilter }) {
  const [products, setProducts] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('');
  const [criticalOnly, setCriticalOnly] = useState(Boolean(initialFilter?.criticalOnly));
  const [staleOnly, setStaleOnly] = useState(Boolean(initialFilter?.staleOnly));
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [modalProduct, setModalProduct] = useState(null);
  const [showModal, setShowModal] = useState(false);

  const loadProducts = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [prods, sups] = await Promise.all([
        api.getProducts({ search, category, criticalOnly, staleOnly }),
        api.getSuppliers()
      ]);
      setProducts(prods);
      setSuppliers(sups);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [search, category, criticalOnly, staleOnly]);

  useEffect(() => {
    loadProducts();
  }, [loadProducts]);

  async function handleSaveProduct(payload) {
    if (modalProduct) {
      await api.updateProduct(modalProduct.id, payload);
      setSuccessMsg(`Producto ${payload.sku} actualizado correctamente.`);
    } else {
      await api.createProduct(payload);
      setSuccessMsg(`Producto ${payload.sku} registrado correctamente.`);
    }
    setShowModal(false);
    setModalProduct(null);
    await loadProducts();
  }

  function clearFilters() {
    setSearch('');
    setCategory('');
    setCriticalOnly(false);
    setStaleOnly(false);
  }

  return (
    <div>
      <header className="page-header">
        <div>
          <h1>Inventario y Catálogo Tecnológico</h1>
          <p className="subtitle">Control de existencias, stock crítico y rotación (&gt; 90 días)</p>
        </div>
        <button
          type="button"
          className="btn"
          onClick={() => {
            setModalProduct(null);
            setShowModal(true);
          }}
        >
          + Nuevo Producto
        </button>
      </header>

      {successMsg && <SuccessBanner message={successMsg} onClose={() => setSuccessMsg('')} />}
      {error && <ErrorBanner message={error} onRetry={loadProducts} />}

      <div className="toolbar">
        <input
          type="text"
          className="input"
          style={{ flex: 1, minWidth: '210px' }}
          placeholder="Buscar por SKU, nombre o marca..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <select className="select" value={category} onChange={(e) => setCategory(e.target.value)}>
          <option value="">Todas las categorías</option>
          {CATEGORIES.map((cat) => (
            <option key={cat} value={cat}>{cat}</option>
          ))}
        </select>
        <button
          type="button"
          className={`chip ${criticalOnly ? 'active-danger' : ''}`}
          onClick={() => setCriticalOnly((prev) => !prev)}
        >
          Solo Críticos
        </button>
        <button
          type="button"
          className={`chip ${staleOnly ? 'active-warn' : ''}`}
          onClick={() => setStaleOnly((prev) => !prev)}
        >
          &gt; 90 días
        </button>
      </div>

      {loading ? (
        <LoadingBanner message="Consultando inventario..." />
      ) : (
        <div className="table-wrapper">
          {products.length === 0 ? (
            <EmptyState
              message="No se encontraron productos con los filtros seleccionados."
              actionLabel="Limpiar filtros"
              onAction={clearFilters}
            />
          ) : (
            <table>
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Producto</th>
                  <th>Categoría</th>
                  <th className="num">Costo</th>
                  <th className="num">Stock (Act / Mín / Ideal)</th>
                  <th className="num">Días</th>
                  <th>Proveedor</th>
                  <th>Estado</th>
                  <th>Acción</th>
                </tr>
              </thead>
              <tbody>
                {products.map((p) => (
                  <tr key={p.id}>
                    <td className="sku">{p.sku}</td>
                    <td>
                      <strong>{p.name}</strong>
                      <div className="subtitle">{p.brand}</div>
                    </td>
                    <td>{p.category}</td>
                    <td className="num">{formatCurrency(p.unitCost)}</td>
                    <td className="num">
                      <strong>{p.currentStock}</strong> / {p.minStock} / {p.idealStock}
                    </td>
                    <td className="num">{p.daysInInventory} d</td>
                    <td>{p.supplierName}</td>
                    <td>
                      {p.critical && <span className="badge badge-danger">Crítico</span>}{' '}
                      {p.stale && <span className="badge badge-warning">&gt;90 días</span>}
                      {!p.critical && !p.stale && <span className="badge badge-success">Saludable</span>}
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn-secondary"
                        onClick={() => {
                          setModalProduct(p);
                          setShowModal(true);
                        }}
                      >
                        Editar
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}

      {showModal && (
        <ProductModal
          initialProduct={modalProduct}
          suppliers={suppliers}
          onClose={() => {
            setShowModal(false);
            setModalProduct(null);
          }}
          onSave={handleSaveProduct}
        />
      )}
    </div>
  );
}
