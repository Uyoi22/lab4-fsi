import { useState } from 'react';

const CATEGORIES = [
  'Portátiles',
  'Computadores',
  'Servidores y UPS',
  'Componentes',
  'Software',
  'Accesorios'
];

export function ProductModal({ initialProduct, suppliers, onClose, onSave }) {
  const isEditing = Boolean(initialProduct);
  const [form, setForm] = useState({
    sku: initialProduct?.sku ?? '',
    name: initialProduct?.name ?? '',
    brand: initialProduct?.brand ?? '',
    category: initialProduct?.category ?? CATEGORIES[0],
    subcategory: initialProduct?.subcategory ?? '',
    unitCost: initialProduct?.unitCost ?? '',
    salePrice: initialProduct?.salePrice ?? '',
    currentStock: initialProduct?.currentStock ?? '',
    minStock: initialProduct?.minStock ?? '',
    idealStock: initialProduct?.idealStock ?? '',
    daysInInventory: initialProduct?.daysInInventory ?? 0,
    supplierId: initialProduct?.supplierId ?? (suppliers[0]?.id ?? '')
  });

  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  function validate() {
    const next = {};
    if (!form.sku.trim()) next.sku = 'El SKU es obligatorio';
    if (!form.name.trim()) next.name = 'El nombre es obligatorio';
    if (!form.brand.trim()) next.brand = 'La marca es obligatoria';
    if (form.unitCost === '' || Number(form.unitCost) < 0) next.unitCost = 'Costo debe ser >= 0';
    if (form.salePrice === '' || Number(form.salePrice) < 0) next.salePrice = 'Precio debe ser >= 0';
    if (form.currentStock === '' || Number(form.currentStock) < 0) next.currentStock = 'Stock actual >= 0';
    if (form.minStock === '' || Number(form.minStock) < 0) next.minStock = 'Stock mínimo >= 0';
    if (form.idealStock === '' || Number(form.idealStock) < Number(form.minStock || 0)) {
      next.idealStock = 'Stock ideal debe ser >= stock mínimo';
    }
    if (form.daysInInventory === '' || Number(form.daysInInventory) < 0) {
      next.daysInInventory = 'Días debe ser >= 0';
    }
    if (!form.supplierId) next.supplierId = 'Selecciona un proveedor';
    return next;
  }

  async function handleSubmit(e) {
    e.preventDefault();
    const clientErrors = validate();
    if (Object.keys(clientErrors).length > 0) {
      setErrors(clientErrors);
      return;
    }

    setErrors({});
    setServerError('');
    setSubmitting(true);
    try {
      await onSave({
        ...form,
        unitCost: Number(form.unitCost),
        salePrice: Number(form.salePrice),
        currentStock: Number(form.currentStock),
        minStock: Number(form.minStock),
        idealStock: Number(form.idealStock),
        daysInInventory: Number(form.daysInInventory),
        supplierId: Number(form.supplierId)
      });
    } catch (err) {
      setServerError(err.message);
      if (err.fieldErrors) setErrors(err.fieldErrors);
    } finally {
      setSubmitting(false);
    }
  }

  function updateField(field, value) {
    setForm((prev) => ({ ...prev, [field]: value }));
  }

  return (
    <div className="modal-backdrop">
      <div className="modal" role="dialog" aria-modal="true">
        <h2>{isEditing ? 'Editar Producto' : 'Nuevo Producto Tecnológico'}</h2>
        {serverError && <div className="banner banner-error">{serverError}</div>}
        <form onSubmit={handleSubmit} noValidate>
          <div className="form-grid">
            <div className="form-field">
              <label htmlFor="sku">SKU *</label>
              <input id="sku" className="input" value={form.sku} onChange={(e) => updateField('sku', e.target.value)} />
              {errors.sku && <span className="field-error">{errors.sku}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="brand">Marca *</label>
              <input id="brand" className="input" value={form.brand} onChange={(e) => updateField('brand', e.target.value)} />
              {errors.brand && <span className="field-error">{errors.brand}</span>}
            </div>
            <div className="form-field full">
              <label htmlFor="name">Nombre del Producto *</label>
              <input id="name" className="input" value={form.name} onChange={(e) => updateField('name', e.target.value)} />
              {errors.name && <span className="field-error">{errors.name}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="category">Categoría *</label>
              <select id="category" className="select" value={form.category} onChange={(e) => updateField('category', e.target.value)}>
                {CATEGORIES.map((cat) => (
                  <option key={cat} value={cat}>{cat}</option>
                ))}
              </select>
            </div>
            <div className="form-field">
              <label htmlFor="supplierId">Proveedor *</label>
              <select id="supplierId" className="select" value={form.supplierId} onChange={(e) => updateField('supplierId', e.target.value)}>
                <option value="">Seleccione...</option>
                {suppliers.map((s) => (
                  <option key={s.id} value={s.id}>{s.name}</option>
                ))}
              </select>
              {errors.supplierId && <span className="field-error">{errors.supplierId}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="unitCost">Costo Unitario ($) *</label>
              <input id="unitCost" type="number" step="0.01" className="input" value={form.unitCost} onChange={(e) => updateField('unitCost', e.target.value)} />
              {errors.unitCost && <span className="field-error">{errors.unitCost}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="salePrice">Precio Venta ($) *</label>
              <input id="salePrice" type="number" step="0.01" className="input" value={form.salePrice} onChange={(e) => updateField('salePrice', e.target.value)} />
              {errors.salePrice && <span className="field-error">{errors.salePrice}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="currentStock">Stock Actual *</label>
              <input id="currentStock" type="number" className="input" value={form.currentStock} onChange={(e) => updateField('currentStock', e.target.value)} />
              {errors.currentStock && <span className="field-error">{errors.currentStock}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="minStock">Stock Mínimo *</label>
              <input id="minStock" type="number" className="input" value={form.minStock} onChange={(e) => updateField('minStock', e.target.value)} />
              {errors.minStock && <span className="field-error">{errors.minStock}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="idealStock">Stock Ideal *</label>
              <input id="idealStock" type="number" className="input" value={form.idealStock} onChange={(e) => updateField('idealStock', e.target.value)} />
              {errors.idealStock && <span className="field-error">{errors.idealStock}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="daysInInventory">Días en Inventario *</label>
              <input id="daysInInventory" type="number" className="input" value={form.daysInInventory} onChange={(e) => updateField('daysInInventory', e.target.value)} />
              {errors.daysInInventory && <span className="field-error">{errors.daysInInventory}</span>}
            </div>
          </div>

          <div className="modal-actions">
            <button type="button" className="btn-secondary" onClick={onClose} disabled={submitting}>
              Cancelar
            </button>
            <button type="submit" className="btn" disabled={submitting}>
              {submitting ? 'Guardando...' : 'Guardar Producto'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
