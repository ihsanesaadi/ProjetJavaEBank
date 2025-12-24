import React, { useState } from 'react';
import Header from './Header';
import AjouterClient from './AjouterClient';
import CreerCompte from './CreerCompte';

function AgentDashboard({ onLogout }) {
  const [activeTab, setActiveTab] = useState('client');

  return (
    <>
      <Header onLogout={onLogout} />
      <div className="container">
        <div className="card">
          <h2 style={{ marginBottom: '0.5rem' }}>Tableau de bord - Agent Bancaire</h2>
          <p style={{ color: '#718096', marginBottom: '1.5rem' }}>
            Gérez les comptes et les clients de votre agence
          </p>

          <div className="nav-tabs">
            <button
              className={`nav-tab ${activeTab === 'client' ? 'active' : ''}`}
              onClick={() => setActiveTab('client')}
            >
              Nouveau Client
            </button>
            <button
              className={`nav-tab ${activeTab === 'compte' ? 'active' : ''}`}
              onClick={() => setActiveTab('compte')}
            >
              Ouverture de Compte
            </button>
          </div>

          {activeTab === 'client' && <AjouterClient />}
          {activeTab === 'compte' && <CreerCompte />}
        </div>
      </div>
    </>
  );
}

export default AgentDashboard;
