import { useCallback, useEffect, useState } from 'react';
import { api, formatCurrency } from '../services/api';
import { EmptyState, ErrorBanner, LoadingBanner, SuccessBanner } from '../components/StatusBanner';
import { SupplierModal } from '../components/SupplierModal';

export function SuppliersOrdersPage() {
  const [suppliers, setSuppliers] = useState([]);
  const [suggestionsData, setSuggestionsData] = useState({ reorderCapacity: 0, suggestions: [] });
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [approvingId, setApprovingId] = useState(null);
  const [showSupplierModal, setShowSupplierModal] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [sups, suggs, ordHistory] = await Promise.all([
        api.getSuppliers(),
        api.getPurchaseOrderSuggestions(),
        api.getPurchaseOrders()
      ]);
      setSuppliers(sups);
      setSuggestionsData(suggs);
      setOrders(ordHistory);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  async function handleApproveOrder(s) {
    setApprovingId(s.productId);
    setError('');
    try {
      const created = await api.approvePurchaseOrder({
        productId: s.productId,
        supplierId: s.supplierId,
        quantity: s.suggestedQuantity
      });
      setSuccessMsg(
        `Orden #${created.id} aprobada para ${created.productName} (${created.quantity} uds · ${formatCurrency(created.totalCost)}). Compromisos de caja actualizados.`
      );
      await loadData();
    } catch (err) {
      setError(err.message);
    } finally {
      setApprovingId(null);
    }
  }

  async function handleSaveSupplier(payload) {
    const created = await api.createSupplier(payload);
    setSuccessMsg(`Proveedor "${created.name}" registrado correctamente.`);
    setShowSupplierModal(false);
    await loadData();
  }

  if (loading) return <LoadingBanner message="Cargando proveedores y sugerencias de compra..." />;

  return (
    <div>
      <header className="page-header">
        <div>
          <h1>Proveedores y Órdenes de Compra Sugeridas</h1>
          <p className="subtitle">
            Capacidad de reorden disponible: <strong>{formatCurrency(suggestionsData.reorderCapacity)}</strong>
          </p>
        </div>
        <button type="button" className="btn" onClick={() => setShowSupplierModal(true)}>
          + Nuevo Proveedor
        </button>
      </header>

      {successMsg && <SuccessBanner message={successMsg} onClose={() => setSuccessMsg('')} />}
      {error && <ErrorBanner message={error} onRetry={loadData} />}

      <section className="card" style={{ marginBottom: '24px' }}>
        <h2>Órdenes de Compra Sugeridas</h2>
        {suggestionsData.suggestions.length === 0 ? (
          <EmptyState message="No hay productos críticos con rotación saludable pendientes de reorden." />
        ) : (
          <div style={{ overflowX: 'auto' }}>
            <table>
              <thead>
                <tr>
                  <th>Producto</th>
                  <th>Proveedor (Entrega)</th>
                  <th className="num">Stock Act / Ideal</th>
                  <th className="num">Cant. Sugerida</th>
                  <th className="num">Costo Total</th>
                  <th>Viabilidad Caja</th>
                  <th>Acción</th>
                </tr>
              </thead>
              <tbody>
                {suggestionsData.suggestions.map((s) => (
                  <tr key={s.productId}>
                    <td>
                      <strong>{s.productName}</strong>
                      <div className="subtitle">{s.sku} · {s.reason}</div>
                    </td>
                    <td>{s.supplierName} ({s.supplierLeadTimeDays} d)</td>
                    <td className="num">{s.currentStock} / {s.idealStock}</td>
                    <td className="num"><strong>{s.suggestedQuantity}</strong></td>
                    <td className="num">{formatCurrency(s.estimatedCost)}</td>
                    <td>
                      <span className={`badge ${s.withinBudget ? 'badge-success' : 'badge-danger'}`}>
                        {s.withinBudget ? 'Dentro de capacidad' : 'Excede capacidad'}
                      </span>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn"
                        disabled={!s.withinBudget || approvingId === s.productId}
                        onClick={() => handleApproveOrder(s)}
                      >
                        {approvingId === s.productId ? 'Aprobando...' : 'Aprobar Orden'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <section className="card" style={{ marginBottom: '24px' }}>
        <h2>Directorio y Comparación de Proveedores</h2>
        <div style={{ overflowX: 'auto' }}>
          <table>
            <thead>
              <tr>
                <th>Proveedor</th>
                <th>Contacto</th>
                <th className="num">Entrega (días)</th>
                <th>Condición de Pago</th>
                <th className="num">Calificación</th>
                <th className="num">Productos</th>
              </tr>
            </thead>
            <tbody>
              {suppliers.map((sup) => (
                <tr key={sup.id}>
                  <td><strong>{sup.name}</strong></td>
                  <td>
                    {sup.contactEmail}
                    {sup.phone && <div className="subtitle">{sup.phone}</div>}
                  </td>
                  <td className="num">{sup.leadTimeDays} d</td>
                  <td>{sup.paymentTerms}</td>
                  <td className="num">{sup.rating.toFixed(1)} / 5.0</td>
                  <td className="num">{sup.productCount}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      <section className="card">
        <h2>Órdenes Aprobadas en el Cierre ({orders.length})</h2>
        {orders.length === 0 ? (
          <EmptyState message="Aún no se han aprobado órdenes de compra en este cierre." />
        ) : (
          <div style={{ overflowX: 'auto' }}>
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Producto</th>
                  <th>Proveedor</th>
                  <th className="num">Cantidad</th>
                  <th className="num">Total</th>
                  <th>Estado</th>
                </tr>
              </thead>
              <tbody>
                {orders.map((ord) => (
                  <tr key={ord.id}>
                    <td className="sku">#{ord.id}</td>
                    <td>{ord.productName} ({ord.sku})</td>
                    <td>{ord.supplierName}</td>
                    <td className="num">{ord.quantity}</td>
                    <td className="num">{formatCurrency(ord.totalCost)}</td>
                    <td><span className="badge badge-success">{ord.status}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {showSupplierModal && (
        <SupplierModal onClose={() => setShowSupplierModal(false)} onSave={handleSaveSupplier} />
      )}
    </div>
  );
}
