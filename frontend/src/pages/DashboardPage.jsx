import { useEffect, useState } from 'react';
import { api, formatCurrency } from '../services/api';
import { ErrorBanner, LoadingBanner } from '../components/StatusBanner';

export function DashboardPage({ onOpenInventoryFilter, onOpenSuppliers }) {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  async function loadSummary() {
    setLoading(true);
    setError('');
    try {
      const data = await api.getDashboardSummary();
      setSummary(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadSummary();
  }, []);

  if (loading) return <LoadingBanner message="Cargando tablero de cierre mensual..." />;
  if (error) return <ErrorBanner message={error} onRetry={loadSummary} />;
  if (!summary) return null;

  const hasCapacity = Number(summary.reorderCapacity) > 0;

  return (
    <div>
      <header className="page-header">
        <div>
          <h1>Tablero de Cierre Mensual y Salud Financiera</h1>
          <p className="subtitle">
            Periodo de cierre: <strong>{summary.period}</strong> · {summary.totalProducts} productos activos en catálogo
          </p>
        </div>
        <span className={`badge ${hasCapacity ? 'badge-success' : 'badge-danger'}`}>
          {hasCapacity ? 'Capacidad de Reorden Positiva' : 'Capacidad de Reorden Agotada'}
        </span>
      </header>

      <section className="kpi-grid">
        <div className="card">
          <div className="kpi-label">Ingresos del Mes</div>
          <div className="kpi-value">{formatCurrency(summary.monthlyRevenue)}</div>
          <div className="kpi-note">Ventas consolidadas del periodo</div>
        </div>
        <div className="card">
          <div className="kpi-label">Compromisos de Pago</div>
          <div className="kpi-value">{formatCurrency(summary.paymentCommitments)}</div>
          <div className="kpi-note">Facturas y órdenes aprobadas</div>
        </div>
        <div className="card">
          <div className="kpi-label">Capacidad de Reorden</div>
          <div className="kpi-value" style={{ color: hasCapacity ? 'var(--color-success)' : 'var(--color-danger)' }}>
            {formatCurrency(summary.reorderCapacity)}
          </div>
          <div className="kpi-note">Flujo disponible para nuevos pedidos</div>
        </div>
        <div className="card">
          <div className="kpi-label">Capital Inmovilizado</div>
          <div className="kpi-value">{formatCurrency(summary.immobilizedCapital)}</div>
          <div className="kpi-note">Valor total en bodega (costo)</div>
        </div>
      </section>

      <section className="two-col">
        <div className="card">
          <h2>Alertas de Inventario para Cierre</h2>
          <div className="alert-row">
            <div>
              <strong>Productos en Stock Crítico</strong>
              <div className="subtitle">Stock actual menor o igual al mínimo</div>
            </div>
            <button
              type="button"
              className="chip active-danger"
              onClick={() => onOpenInventoryFilter({ criticalOnly: true, staleOnly: false })}
            >
              {summary.criticalCount} críticos · Ver
            </button>
          </div>
          <div className="alert-row">
            <div>
              <strong>Baja Rotación (&gt; 90 días)</strong>
              <div className="subtitle">Capital estancado: {formatCurrency(summary.staleCapital)}</div>
            </div>
            <button
              type="button"
              className="chip active-warn"
              onClick={() => onOpenInventoryFilter({ criticalOnly: false, staleOnly: true })}
            >
              {summary.staleCount} productos · Ver
            </button>
          </div>
          <div className="alert-row">
            <div>
              <strong>Órdenes de Compra Sugeridas</strong>
              <div className="subtitle">Basadas en déficit de stock y rotación saludable</div>
            </div>
            <button type="button" className="btn" onClick={onOpenSuppliers}>
              Revisar Órdenes
            </button>
          </div>
        </div>

        <div className="card">
          <h2>Capital Inmovilizado por Categoría</h2>
          <div style={{ overflowX: 'auto' }}>
            <table>
              <thead>
                <tr>
                  <th>Categoría</th>
                  <th className="num">Productos</th>
                  <th className="num">Unidades</th>
                  <th className="num">Valor Costo</th>
                </tr>
              </thead>
              <tbody>
                {summary.categoryBreakdown.map((row) => (
                  <tr key={row.category}>
                    <td>{row.category}</td>
                    <td className="num">{row.productCount}</td>
                    <td className="num">{row.totalUnits}</td>
                    <td className="num">{formatCurrency(row.totalCostValue)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </section>
    </div>
  );
}
