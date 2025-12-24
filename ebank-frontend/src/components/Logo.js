import React from 'react';

function Logo({ size = 'medium' }) {
  const sizes = {
    small: { container: '40px', fontSize: '16px', spacing: '10px', textSize: '1rem' },
    medium: { container: '56px', fontSize: '22px', spacing: '14px', textSize: '1.4rem' },
    large: { container: '72px', fontSize: '28px', spacing: '18px', textSize: '1.8rem' }
  };

  const currentSize = sizes[size];

  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: currentSize.spacing }}>
      <div style={{
        width: currentSize.container,
        height: currentSize.container,
        background: '#2563eb',
        borderRadius: '12px',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        boxShadow: '0 4px 12px rgba(37, 99, 235, 0.15)',
        position: 'relative'
      }}>
        <div style={{
          color: 'white',
          fontWeight: '800',
          fontSize: currentSize.fontSize,
          fontFamily: '"Inter", -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif',
          letterSpacing: '-0.02em'
        }}>
          I & I
        </div>
      </div>

      <div>
        <div style={{
          fontSize: currentSize.textSize,
          fontWeight: '700',
          color: '#1a202c',
          letterSpacing: '-0.02em',
          lineHeight: '1.2'
        }}>
          Ihsane & Ibtissam Bank
        </div>
        <div style={{
          fontSize: size === 'large' ? '0.85rem' : size === 'medium' ? '0.75rem' : '0.65rem',
          color: '#64748b',
          fontWeight: '500',
          letterSpacing: '0.02em',
          marginTop: '2px'
        }}>
          Votre Partenaire Financier
        </div>
      </div>
    </div>
  );
}

export default Logo;
