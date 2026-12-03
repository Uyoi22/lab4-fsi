import { useState } from 'react';

export function SupplierModal({ onClose, onSave }) {
  const [form, setForm] = useState({
    name: '',
    contactEmail: '',
    phone: '',
    leadTimeDays: 3,
    paymentTerms: 'Crédito 30 días',
    rating: 4.5
  });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  function validate() {
    const next = {};
    if (!form.name.trim()) next.name = 'El nombre es obligatorio';
    if (!form.contactEmail.trim() || !form.contactEmail.includes('@')) next.contactEmail = 'Correo válido obligatorio';
    if (!form.leadTimeDays || Number(form.leadTimeDays) < 1) next.leadTimeDays = 'Entrega >= 1 día';
    if (!form.paymentTerms.trim()) next.paymentTerms = 'Condición de pago obligatoria';
    if (Number(form.rating) < 1 || Number(form.rating) > 5) next.rating = 'Calificación entre 1.0 y 5.0';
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
        leadTimeDays: Number(form.leadTimeDays),
        rating: Number(form.rating)
      });
    } catch (err) {
      setServerError(err.message);
      if (err.fieldErrors) setErrors(err.fieldErrors);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="modal-backdrop">
      <div className="modal" role="dialog" aria-modal="true">
        <h2>Registrar Nuevo Proveedor</h2>
        {serverError && <div className="banner banner-error">{serverError}</div>}
        <form onSubmit={handleSubmit} noValidate>
          <div className="form-grid">
            <div className="form-field full">
              <label htmlFor="sup-name">Nombre del Proveedor *</label>
              <input id="sup-name" className="input" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
              {errors.name && <span className="field-error">{errors.name}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="sup-email">Correo de Contacto *</label>
              <input id="sup-email" type="email" className="input" value={form.contactEmail} onChange={(e) => setForm({ ...form, contactEmail: e.target.value })} />
              {errors.contactEmail && <span className="field-error">{errors.contactEmail}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="sup-phone">Teléfono</label>
              <input id="sup-phone" className="input" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
            </div>
            <div className="form-field">
              <label htmlFor="sup-lead">Tiempo de Entrega (días) *</label>
              <input id="sup-lead" type="number" className="input" value={form.leadTimeDays} onChange={(e) => setForm({ ...form, leadTimeDays: e.target.value })} />
              {errors.leadTimeDays && <span className="field-error">{errors.leadTimeDays}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="sup-rating">Calificación (1-5) *</label>
              <input id="sup-rating" type="number" step="0.1" className="input" value={form.rating} onChange={(e) => setForm({ ...form, rating: e.target.value })} />
              {errors.rating && <span className="field-error">{errors.rating}</span>}
            </div>
            <div className="form-field full">
              <label htmlFor="sup-terms">Condiciones de Pago *</label>
              <input id="sup-terms" className="input" value={form.paymentTerms} onChange={(e) => setForm({ ...form, paymentTerms: e.target.value })} />
              {errors.paymentTerms && <span className="field-error">{errors.paymentTerms}</span>}
            </div>
          </div>
          <div className="modal-actions">
            <button type="button" className="btn-secondary" onClick={onClose} disabled={submitting}>Cancelar</button>
            <button type="submit" className="btn" disabled={submitting}>{submitting ? 'Guardando...' : 'Guardar Proveedor'}</button>
          </div>
        </form>
      </div>
    </div>
  );
}
