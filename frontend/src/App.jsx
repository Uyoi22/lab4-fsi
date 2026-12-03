import { useState } from 'react';
import { Layout } from './components/Layout';
import { DashboardPage } from './pages/DashboardPage';
import { InventoryPage } from './pages/InventoryPage';
import { SuppliersOrdersPage } from './pages/SuppliersOrdersPage';

export default function App() {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [inventoryFilter, setInventoryFilter] = useState({ criticalOnly: false, staleOnly: false });

  function handleOpenInventoryFilter(filter) {
    setInventoryFilter(filter);
    setActiveTab('inventory');
  }

  function handleNavigate(tab) {
    if (tab === 'inventory') {
      setInventoryFilter({ criticalOnly: false, staleOnly: false });
    }
    setActiveTab(tab);
  }

  return (
    <Layout activeTab={activeTab} onNavigate={handleNavigate}>
      {activeTab === 'dashboard' && (
        <DashboardPage
          onOpenInventoryFilter={handleOpenInventoryFilter}
          onOpenSuppliers={() => setActiveTab('suppliers')}
        />
      )}
      {activeTab === 'inventory' && <InventoryPage initialFilter={inventoryFilter} />}
      {activeTab === 'suppliers' && <SuppliersOrdersPage />}
    </Layout>
  );
}
