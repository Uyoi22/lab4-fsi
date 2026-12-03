export function Layout({ activeTab, onNavigate, children }) {
  const navItems = [
    { id: 'dashboard', label: 'Tablero de Cierre' },
    { id: 'inventory', label: 'Inventario y Catálogo' },
    { id: 'suppliers', label: 'Proveedores y Órdenes' }
  ];

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">TechStock Pro</div>
        {navItems.map((item) => (
          <button
            key={item.id}
            type="button"
            className={`nav-btn ${activeTab === item.id ? 'active' : ''}`}
            onClick={() => onNavigate(item.id)}
          >
            {item.label}
          </button>
        ))}
      </aside>
      <main className="main-content">{children}</main>
    </div>
  );
}
