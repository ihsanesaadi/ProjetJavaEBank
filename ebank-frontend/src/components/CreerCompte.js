import React, { useState } from 'react';
import { agentService } from '../api/services';
import axios from '../api/axios';

function CreerCompte() {
  const [formData, setFormData] = useState({
    rib: '',
    numeroIdentite: ''
  });
  const [message, setMessage] = useState(null);
  const [loading, setLoading] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [searching, setSearching] = useState(false);
  const [selectedClient, setSelectedClient] = useState(null);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSearchChange = async (e) => {
    const query = e.target.value;
    setSearchQuery(query);
    setSelectedClient(null);

    if (query.length >= 2) {
      setSearching(true);
      try {
        const response = await axios.get(`/agent/clients/search?query=${query}`);
        setSearchResults(response.data);
      } catch (err) {
        console.error('Erreur de recherche:', err);
        setSearchResults([]);
      } finally {
        setSearching(false);
      }
    } else {
      setSearchResults([]);
    }
  };

  const selectClient = (client) => {
    setSelectedClient(client);
    setFormData({
      ...formData,
      numeroIdentite: client.numeroIdentite
    });
    setSearchQuery(`${client.prenom} ${client.nom} (${client.numeroIdentite})`);
    setSearchResults([]);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage(null);
    setLoading(true);

    try {
      const response = await agentService.creerCompte(formData);
      setMessage({
        type: 'success',
        text: response.message || 'Compte créé avec succès'
      });

      // Réinitialiser le formulaire
      setFormData({
        rib: '',
        numeroIdentite: ''
      });
      setSearchQuery('');
      setSelectedClient(null);
    } catch (err) {
      setMessage({
        type: 'error',
        text: err.response?.data?.message || 'Erreur lors de la création du compte'
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <h3>Créer un nouveau compte bancaire</h3>

      {message && (
        <div className={`alert alert-${message.type}`}>
          {message.text}
        </div>
      )}

      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>RIB *</label>
          <input
            type="text"
            name="rib"
            value={formData.rib}
            onChange={handleChange}
            placeholder="16 à 24 chiffres"
            required
          />
          <small style={{ color: '#64748b', fontSize: '0.85rem' }}>
            Le RIB doit contenir entre 16 et 24 chiffres
          </small>
        </div>

        <div className="form-group" style={{ position: 'relative' }}>
          <label>Rechercher un client *</label>
          <input
            type="text"
            value={searchQuery}
            onChange={handleSearchChange}
            placeholder="Nom, prénom, numéro d'identité ou email..."
            autoComplete="off"
          />

          {searching && (
            <div style={{ padding: '0.5rem', color: '#64748b', fontSize: '0.9rem' }}>
              Recherche en cours...
            </div>
          )}

          {searchResults.length > 0 && (
            <div style={{
              position: 'absolute',
              top: '100%',
              left: 0,
              right: 0,
              background: 'white',
              border: '1px solid #e2e8f0',
              borderRadius: '8px',
              marginTop: '0.25rem',
              maxHeight: '300px',
              overflowY: 'auto',
              zIndex: 10,
              boxShadow: '0 4px 12px rgba(0,0,0,0.1)'
            }}>
              {searchResults.map((client, index) => (
                <div
                  key={index}
                  onClick={() => selectClient(client)}
                  style={{
                    padding: '0.75rem 1rem',
                    cursor: 'pointer',
                    borderBottom: index < searchResults.length - 1 ? '1px solid #f1f5f9' : 'none',
                    transition: 'background-color 0.2s'
                  }}
                  onMouseEnter={(e) => e.target.style.backgroundColor = '#f8fafc'}
                  onMouseLeave={(e) => e.target.style.backgroundColor = 'white'}
                >
                  <div style={{ fontWeight: '600', color: '#1a202c' }}>
                    {client.prenom} {client.nom}
                  </div>
                  <div style={{ fontSize: '0.85rem', color: '#64748b', marginTop: '0.25rem' }}>
                    {client.numeroIdentite} • {client.email}
                  </div>
                </div>
              ))}
            </div>
          )}

          {selectedClient && (
            <div style={{
              marginTop: '0.75rem',
              padding: '1rem',
              background: '#f0f9ff',
              border: '1px solid #bae6fd',
              borderRadius: '8px'
            }}>
              <div style={{ fontWeight: '600', color: '#0369a1', marginBottom: '0.5rem' }}>
                Client sélectionné
              </div>
              <div style={{ fontSize: '0.9rem', color: '#075985' }}>
                <strong>{selectedClient.prenom} {selectedClient.nom}</strong><br />
                N° Identité: {selectedClient.numeroIdentite}<br />
                Email: {selectedClient.email}
              </div>
            </div>
          )}
        </div>

        <div className="form-group">
          <label>Numéro d'identité *</label>
          <input
            type="text"
            name="numeroIdentite"
            value={formData.numeroIdentite}
            onChange={handleChange}
            placeholder="Sélectionnez un client ci-dessus"
            readOnly={selectedClient !== null}
            required
            style={{ backgroundColor: selectedClient ? '#f1f5f9' : 'white' }}
          />
        </div>

        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Création en cours...' : 'Créer le compte'}
        </button>
      </form>
    </div>
  );
}

export default CreerCompte;
