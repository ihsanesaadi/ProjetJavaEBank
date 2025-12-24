import React from 'react';
import { authService } from '../api/services';
import Logo from './Logo';

function Header({ onLogout }) {
  const user = authService.getCurrentUser();
  const isAgent = user?.roles?.includes('AGENT_GUICHET');

  return (
    <header className="header">
      <div className="header-content">
        <div className="header-left">
          <Logo size="small" />
        </div>

        <div className="header-right">
          <div className="user-profile">
            <div className="user-avatar">
              <span>{user?.login?.charAt(0).toUpperCase()}</span>
            </div>
            <div className="user-details">
              <div className="user-name">{user?.nom || user?.login}</div>
              <div className="user-role">
                <span className={`role-badge ${isAgent ? 'role-agent' : 'role-client'}`}>
                  {isAgent ? 'Agent Guichet' : 'Client'}
                </span>
              </div>
            </div>
          </div>

          <div className="header-divider"></div>

          <button onClick={onLogout} className="btn-logout">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
              <polyline points="16 17 21 12 16 7"></polyline>
              <line x1="21" y1="12" x2="9" y2="12"></line>
            </svg>
            <span>Déconnexion</span>
          </button>
        </div>
      </div>
    </header>
  );
}

export default Header;
