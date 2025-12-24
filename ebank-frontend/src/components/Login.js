import React, { useState } from 'react';
import { authService } from '../api/services';
import Logo from './Logo';

function Login({ onLogin }) {
  const [formData, setFormData] = useState({
    login: '',
    password: ''
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await authService.login(formData);
      
      if (response.token) {
        localStorage.setItem('token', response.token);
        localStorage.setItem('user', JSON.stringify({
          login: response.login,
          roles: response.roles
        }));
        onLogin();
      } else {
        setError(response.message || 'Login ou mot de passe erronés');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Login ou mot de passe erronés');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <div className="login-card">
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div style={{ display: 'flex', justifyContent: 'center', marginBottom: '1.5rem' }}>
            <Logo size="large" />
          </div>
          <h2 style={{ marginBottom: '0.5rem', color: '#1a365d' }}>Bienvenue</h2>
          <p className="login-subtitle">
            Connexion à votre espace personnel sécurisé
          </p>
        </div>

        {error && (
          <div className="alert alert-error">
            <strong>Erreur:</strong> {error}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="login">Identifiant</label>
            <input
              id="login"
              type="text"
              name="login"
              value={formData.login}
              onChange={handleChange}
              required
              placeholder="Votre identifiant"
              autoComplete="username"
            />
          </div>

          <div className="form-group">
            <label htmlFor="password">Mot de passe</label>
            <input
              id="password"
              type="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              required
              placeholder="Votre mot de passe"
              autoComplete="current-password"
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', marginTop: '1.5rem' }}
            disabled={loading}
          >
            {loading ? 'Authentification...' : 'Connexion'}
          </button>
        </form>

        <div style={{ marginTop: '1.5rem', textAlign: 'center', fontSize: '0.875rem', color: '#718096' }}>
          <p>Plateforme bancaire sécurisée</p>
        </div>
      </div>
    </div>
  );
}

export default Login;
