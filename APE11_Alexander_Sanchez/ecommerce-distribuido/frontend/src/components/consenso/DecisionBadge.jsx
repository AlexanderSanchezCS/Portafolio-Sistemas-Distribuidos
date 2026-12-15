import React from 'react';

// Componente reutilizable para mantener los colores y etiquetas de decisión consistentes.
export default function DecisionBadge({ decision }) {
  const clase = decision === 'SI' ? 'si' : decision === 'NO' || decision === 'SIN CONSENSO' ? 'no' : 'indeciso';
  return <span className={`consenso-decision consenso-decision-${clase}`}>{decision}</span>;
}
