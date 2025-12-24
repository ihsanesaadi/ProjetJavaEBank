# 🚀 Ihsane & Ibtissam Bank - Guide de Démarrage

## 📋 Prérequis

- Docker Desktop installé et en cours d'exécution
- Port 3000 (Frontend), 8081 (Backend), et 3306 (MySQL) disponibles

## 🏃 Démarrage de l'Application

### Méthode 1: Démarrage rapide
```bash
cd projet
docker-compose up -d
```

### Méthode 2: Rebuild complet
```bash
cd projet
docker-compose up -d --build
```

### Vérifier l'état des conteneurs
```bash
docker-compose ps
```

Tous les conteneurs doivent afficher le statut "Up".

## 🌐 Accès à l'Application

- **Frontend (Interface Web):** http://localhost:3000
- **Backend (API):** http://localhost:8081
- **Base de données MySQL:** localhost:3306

## 👥 Identifiants de Connexion

### 🏦 Agent Guichet

**Compte Agent Bancaire**
- **Login:** `admin.bank`
- **Password:** `Agent@EliteBank#2025`
- **Nom complet:** Karim Benali
- **Email:** k.benali@ebank.com
- **N° Identité:** AG001

**Fonctionnalités:**
- Ajouter de nouveaux clients
- Créer des comptes bancaires
- Rechercher des clients

---

### 👤 Clients

#### Client 1 - Fouad Alami
- **Login:** `fouad.alami`
- **Password:** `Client@Elite#123`
- **Nom complet:** Fouad Alami
- **Email:** f.alami@email.com
- **N° Identité:** CL001
- **RIB:** MA64011234567890123456
- **Solde initial:** 42 500,00 MAD

#### Client 2 - Laila Tazi
- **Login:** `laila.tazi`
- **Password:** `Banking@Secure#456`
- **Nom complet:** Laila Tazi
- **Email:** l.tazi@email.com
- **N° Identité:** CL002
- **RIB:** MA64029876543210987654
- **Solde initial:** 68 000,00 MAD

#### Client 3 - Omar Bennani
- **Login:** `omar.bennani`
- **Password:** `Elite@Pass#789`
- **Nom complet:** Omar Bennani
- **Email:** o.bennani@email.com
- **N° Identité:** CL003
- **RIB:** MA64013456789012345678
- **Solde initial:** 55 200,00 MAD

#### Client 4 - Sara Idrissi
- **Login:** `sara.idrissi`
- **Password:** `Secure@Bank#321`
- **Nom complet:** Sara Idrissi
- **Email:** s.idrissi@email.com
- **N° Identité:** CL004
- **RIB:** MA64014567890123456789
- **Solde initial:** 31 800,00 MAD

#### Client 5 - Youssef Mansouri
- **Login:** `youssef.mansouri`
- **Password:** `MyBank@Elite#654`
- **Nom complet:** Youssef Mansouri
- **Email:** y.mansouri@email.com
- **N° Identité:** CL005
- **RIB:** MA64015678901234567890
- **Solde initial:** 78 900,00 MAD

#### Client 6 - Nadia El Fassi
- **Login:** `nadia.el.fassi`
- **Password:** `Pass@Elite#987`
- **Nom complet:** Nadia El Fassi
- **Email:** n.elfassi@email.com
- **N° Identité:** CL006
- **RIB:** MA64016789012345678901
- **Solde initial:** 44 600,00 MAD

**Fonctionnalités Client:**
- Consulter le tableau de bord
- Voir le solde du compte
- Consulter l'historique des opérations
- Effectuer des virements
- Changer le mot de passe

---

## 🗄️ Base de Données

**Informations de connexion MySQL:**
- **Host:** localhost
- **Port:** 3306
- **Database:** ebank_db
- **Username:** root
- **Password:** ihsane@@2003@@

### Accès direct à la base de données
```bash
docker-compose exec mysql mysql -uroot -pihsane@@2003@@ -e "USE ebank_db; SELECT login, nom, prenom FROM users;"
```

---

## 🔧 Commandes Utiles

### Arrêter l'application
```bash
docker-compose down
```

### Voir les logs
```bash
# Tous les services
docker-compose logs -f

# Backend uniquement
docker-compose logs -f backend

# Frontend uniquement
docker-compose logs -f frontend

# MySQL uniquement
docker-compose logs -f mysql
```

### Redémarrer un service spécifique
```bash
docker-compose restart backend
docker-compose restart frontend
docker-compose restart mysql
```

### Reconstruire un service
```bash
docker-compose up -d --build backend
docker-compose up -d --build frontend
```

### Nettoyer complètement (ATTENTION: Supprime les données)
```bash
docker-compose down -v
docker-compose up -d --build
```

---

## 📊 Données de Test

Chaque client possède 6 opérations de démonstration:
1. Transfert reçu - Salaire mensuel (CREDIT)
2. Paiement électricité - LYDEC (DEBIT)
3. Virement reçu - Remboursement prêt (CREDIT)
4. Retrait DAB - Agence Centre Ville (DEBIT)
5. Paiement CB - Marjane (DEBIT)
6. Virement reçu - Freelance (CREDIT)

---

## 🎨 Fonctionnalités de l'Application

### Pour les Agents
- ✅ Authentification sécurisée avec JWT
- ✅ Ajout de nouveaux clients
- ✅ Création de comptes bancaires avec validation RIB
- ✅ Recherche intelligente de clients (par nom, prénom, email, ou N° identité)
- ✅ Interface moderne et responsive

### Pour les Clients
- ✅ Authentification sécurisée avec JWT
- ✅ Tableau de bord avec solde en temps réel
- ✅ Historique des 10 dernières opérations
- ✅ Effectuer des virements avec validation
- ✅ Gestion multi-comptes
- ✅ Changement de mot de passe
- ✅ Interface moderne et responsive

---

## 🔒 Sécurité

- ✅ Mots de passe cryptés avec BCrypt
- ✅ Authentification JWT avec expiration (1 heure)
- ✅ Protection des routes par rôle (RBAC)
- ✅ Validation des données côté backend et frontend
- ✅ Sessions sécurisées

---

## 🆘 Dépannage

### Le frontend ne charge pas
1. Vérifier que le port 3000 est libre
2. Vérifier les logs: `docker-compose logs frontend`
3. Reconstruire: `docker-compose up -d --build frontend`

### Le backend retourne des erreurs 500
1. Vérifier que MySQL est démarré et healthy
2. Vérifier les logs: `docker-compose logs backend`
3. Vérifier la connexion DB: `docker-compose exec mysql mysql -uroot -pihsane@@2003@@ -e "SHOW DATABASES;"`

### Erreur de connexion à la base de données
1. Attendre que MySQL soit "healthy": `docker-compose ps`
2. Si le problème persiste, redémarrer: `docker-compose restart mysql backend`

### Réinitialiser complètement l'application
```bash
docker-compose down -v
docker system prune -f
docker-compose up -d --build
```

---

## 📞 Support

Pour toute question ou problème:
- Consulter les logs avec `docker-compose logs -f`
- Vérifier la documentation dans VERIFICATION_CONFORMITE.md
- Vérifier que tous les ports requis sont disponibles

---

## ✨ Version

**Ihsane & Ibtissam Bank v1.0.0**
- Backend: Spring Boot 3.2.0 + Java 17
- Frontend: React 18
- Database: MySQL 8.0
- Containerisation: Docker + Docker Compose
