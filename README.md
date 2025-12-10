# 🏦 Assistant Financier Intelligent - Inclusion Bancaire Rurale

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Flutter](https://img.shields.io/badge/Flutter-3.16.0-blue.svg)](https://flutter.dev/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue.svg)](https://www.postgresql.org/)

## 📋 Vue d'ensemble

**Assistant Financier Intelligent** est une application mobile destinée à l'inclusion bancaire des populations rurales non bancarisées. L'application utilise l'IA pour fournir des conseils financiers personnalisés avec un support vocal multilingue (anglais, français, arabe, darija marocain).

### 🎯 Fonctionnalités Principales

- ✅ **Authentification sécurisée** : JWT avec Spring Security
- 💬 **Assistant vocal intelligent** : Support multilingue avec IA (Hugging Face)
- 💰 **Évaluation d'éligibilité aux prêts** : Analyse personnalisée basée sur l'IA
- 📊 **Recommandations d'épargne** : Conseils personnalisés
- 📱 **Budgétisation** : Outils de gestion financière
- 🗣️ **Interactions vocales naturelles** : Reconnaissance et synthèse vocale
- 🌐 **Support RTL** : Interface complète en arabe
- 📈 **Statistiques et rapports** : Visualisation des données financières
- 👥 **Panneau administrateur** : Gestion des utilisateurs et monitoring

## 🏗️ Architecture

```
┌─────────────────┐
│  Flutter App    │ ← Interface utilisateur mobile
│  (Frontend)     │
└────────┬────────┘
         │ HTTP/REST
         ▼
┌─────────────────┐
│  Spring Boot    │ ← API REST sécurisée (JWT)
│  (Backend)      │
└────────┬────────┘
         │
    ┌────┴────┬──────────┐
    ▼         ▼          ▼
┌─────────┐ ┌──────┐ ┌──────────┐
│PostgreSQL│ │Hugging│ │Voice API│
│         │ │Face AI│ │         │
└─────────┘ └──────┘ └──────────┘
```

## 🛠️ Stack Technologique

### Backend
- **Framework** : Spring Boot 3.2.0
- **Langage** : Java 17
- **Sécurité** : Spring Security + JWT
- **Base de données** : PostgreSQL 15
- **ORM** : Spring Data JPA
- **IA/NLP** : Hugging Face Transformers
- **Documentation API** : Swagger/OpenAPI

### Frontend
- **Framework** : Flutter 3.16.0
- **Langage** : Dart
- **State Management** : Provider / Riverpod
- **Reconnaissance vocale** : speech_to_text
- **Synthèse vocale** : flutter_tts
- **HTTP Client** : Dio
- **Stockage local** : shared_preferences, sqflite

### DevOps
- **Conteneurisation** : Docker & Docker Compose
- **CI/CD** : GitHub Actions
- **Déploiement** : Heroku (backend), Firebase/TestFlight (mobile)
- **Monitoring** : Actuator + Prometheus

## 📁 Structure du Projet

```
assistant-financier-intelligent/
├── backend/                 # Spring Boot API
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/fintech/assistant/
│   │   │   │       ├── config/          # Configuration (Security, JWT, CORS)
│   │   │   │       ├── controller/      # REST Controllers
│   │   │   │       ├── service/         # Business Logic
│   │   │   │       ├── repository/      # Data Access Layer
│   │   │   │       ├── model/           # Entities & DTOs
│   │   │   │       ├── security/        # JWT & Auth
│   │   │   │       └── ai/              # Hugging Face Integration
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── data.sql
│   │   └── test/                        # Tests unitaires & intégration
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/                # Flutter App
│   ├── lib/
│   │   ├── main.dart
│   │   ├── models/          # Data Models
│   │   ├── services/        # API Services
│   │   ├── providers/       # State Management
│   │   ├── screens/         # UI Screens
│   │   ├── widgets/         # Reusable Widgets
│   │   ├── utils/           # Helpers & Constants
│   │   └── l10n/            # Localizations
│   ├── pubspec.yaml
│   └── README.md
│
├── docker/
│   ├── docker-compose.yml
│   └── postgres/
│       └── init.sql
│
├── docs/
│   ├── API.md               # Documentation API
│   ├── ARCHITECTURE.md      # Architecture détaillée
│   ├── DEPLOYMENT.md        # Guide de déploiement
│   └── USER_GUIDE.md        # Guide utilisateur
│
├── .github/
│   └── workflows/
│       ├── backend-ci.yml
│       └── frontend-ci.yml
│
└── README.md
```

## 🚀 Installation et Lancement

### Prérequis

- Java 17+
- Flutter 3.16.0+
- Docker & Docker Compose
- PostgreSQL 15 (ou via Docker)
- Node.js 18+ (optionnel pour outils)

### 1. Cloner le repository

```bash
git clone https://github.com/votre-username/assistant-financier-intelligent.git
cd assistant-financier-intelligent
```

### 2. Lancer avec Docker Compose (Recommandé)

```bash
# Lancer l'ensemble de la stack (PostgreSQL + Backend)
docker-compose up -d

# Vérifier les logs
docker-compose logs -f
```

L'API sera accessible sur : `http://localhost:8080`

### 3. Lancer manuellement

#### Backend

```bash
cd backend
./mvnw clean install
./mvnw spring-boot:run
```

#### Frontend

```bash
cd frontend
flutter pub get
flutter run
```

## 🔐 Configuration

### Variables d'environnement (Backend)

Créer un fichier `.env` dans `/backend` :

```env
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=financial_assistant
DB_USER=postgres
DB_PASSWORD=your_password

# JWT
JWT_SECRET=your-secret-key-change-in-production
JWT_EXPIRATION=86400000

# Hugging Face
HUGGING_FACE_API_KEY=your-api-key

# Server
SERVER_PORT=8080
```

### Configuration Flutter

Modifier `frontend/lib/utils/constants.dart` :

```dart
const String API_BASE_URL = 'http://localhost:8080/api';
```

## 📊 API Endpoints

### Authentification
- `POST /api/auth/register` - Inscription
- `POST /api/auth/login` - Connexion
- `POST /api/auth/refresh` - Rafraîchir le token

### Assistant Vocal
- `POST /api/assistant/chat` - Conversation textuelle
- `POST /api/assistant/voice` - Conversation vocale

### Transactions
- `GET /api/transactions` - Liste des transactions
- `POST /api/transactions` - Créer une transaction
- `GET /api/transactions/stats` - Statistiques

### Prêts
- `POST /api/loans/eligibility` - Vérifier l'éligibilité
- `GET /api/loans/recommendations` - Recommandations

Documentation complète : `http://localhost:8080/swagger-ui.html`

## 🧪 Tests

### Backend

```bash
cd backend
./mvnw test
./mvnw verify  # Tests d'intégration
```

### Frontend

```bash
cd frontend
flutter test
flutter test --coverage
```

## 📱 Captures d'écran

(À ajouter après finalisation de l'UI)

## 🤝 Contribution

Les contributions sont les bienvenues ! Veuillez :

1. Fork le projet
2. Créer une branche (`git checkout -b feature/AmazingFeature`)
3. Commit vos changements (`git commit -m 'Add AmazingFeature'`)
4. Push vers la branche (`git push origin feature/AmazingFeature`)
5. Ouvrir une Pull Request

## 📄 Licence

Ce projet est sous licence MIT. Voir le fichier `LICENSE` pour plus de détails.

## 👥 Auteurs

- **Votre Nom** - *Travail initial*

## 🙏 Remerciements

- [Hugging Face](https://huggingface.co/) pour les modèles NLP
- [Flutter](https://flutter.dev/) pour le framework mobile
- [Spring Boot](https://spring.io/projects/spring-boot) pour le backend
- Communauté open-source

## 📞 Support

Pour toute question ou problème :
- Ouvrir une issue sur GitHub
- Email : support@financial-assistant.com

---

**Fait avec ❤️ pour l'inclusion financière rurale**
