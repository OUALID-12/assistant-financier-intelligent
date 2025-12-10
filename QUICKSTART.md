# 🚀 Guide de Démarrage Rapide

## Installation en 5 minutes

### Prérequis
- Docker & Docker Compose installés
- OU Java 17+ et Flutter 3.16+

### Option 1 : Docker (Le plus simple!) 🐳

```bash
# 1. Cloner le projet
git clone https://github.com/votre-username/assistant-financier-intelligent.git
cd assistant-financier-intelligent

# 2. Configurer les variables d'environnement (optionnel)
cp backend/.env.example backend/.env
# Éditer backend/.env si nécessaire

# 3. Lancer avec Docker Compose
docker-compose up -d

# 4. Vérifier que tout fonctionne
curl http://localhost:8080/actuator/health
```

✅ **C'est fait !** L'API est maintenant accessible sur `http://localhost:8080`

Documentation interactive : `http://localhost:8080/swagger-ui.html`

### Option 2 : Installation Manuelle

#### Backend

```bash
cd backend

# 1. Configurer la base de données PostgreSQL
# Assurez-vous que PostgreSQL est installé et lancé

# 2. Créer la base de données
psql -U postgres -c "CREATE DATABASE financial_assistant;"

# 3. Configurer les variables d'environnement
cp .env.example .env
nano .env  # Modifier avec vos paramètres

# 4. Build et lancer
./mvnw clean install
./mvnw spring-boot:run
```

#### Frontend

```bash
cd frontend

# 1. Installer les dépendances
flutter pub get

# 2. Configurer l'URL de l'API
# Éditer lib/utils/constants.dart
# Remplacer 'http://localhost:8080/api' par votre URL

# 3. Lancer l'application
flutter run
```

## Premier Test

### 1. Créer un compte

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demo",
    "email": "demo@example.com",
    "password": "demo123",
    "preferredLanguage": "FRENCH"
  }'
```

Vous recevrez un token JWT. Copiez-le !

### 2. Tester l'assistant IA

```bash
curl -X POST http://localhost:8080/api/assistant/chat \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer VOTRE_TOKEN" \
  -d '{
    "message": "Comment puis-je faire des économies?",
    "language": "FRENCH"
  }'
```

### 3. Explorer l'application Flutter

Si vous avez lancé Flutter, vous pouvez :
1. Vous inscrire via l'interface
2. Discuter avec l'assistant IA (avec support vocal!)
3. Ajouter des transactions
4. Vérifier votre éligibilité aux prêts

## Fonctionnalités Disponibles

✅ **Authentification sécurisée** (JWT)  
✅ **Assistant IA multilingue** (FR, EN, AR, Darija)  
✅ **Support vocal** (reconnaissance et synthèse)  
✅ **Gestion des transactions**  
✅ **Évaluation d'éligibilité aux prêts**  
✅ **Tableau de bord financier**  
✅ **Support RTL pour l'arabe**  

## Problèmes Courants

### Le backend ne démarre pas

```bash
# Vérifier que PostgreSQL est lancé
psql -U postgres -c "\l"

# Vérifier les logs
docker-compose logs backend
```

### Erreur de connexion à la base de données

```bash
# Vérifier la configuration dans backend/.env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=financial_assistant
DB_USER=postgres
DB_PASSWORD=postgres
```

### Flutter ne trouve pas l'API

Éditer `frontend/lib/utils/constants.dart` :
```dart
static const String apiBaseUrl = 'http://10.0.2.2:8080/api'; // Pour émulateur Android
// OU
static const String apiBaseUrl = 'http://localhost:8080/api'; // Pour iOS/Web
```

## Comptes de Test

Après le premier lancement, vous pouvez utiliser :

**Admin:**
- Username: `admin`
- Password: `admin123` (à créer manuellement)

**Utilisateur:**
- Username: `demo`
- Password: `demo123`

## Étapes Suivantes

1. 📖 Lire la [documentation complète](README.md)
2. 🔐 Configurer votre clé Hugging Face pour une IA avancée
3. 🎨 Personnaliser l'interface Flutter
4. 🚀 Déployer en production (voir [DEPLOYMENT.md](docs/DEPLOYMENT.md))

## Support

- 📧 Email: support@financial-assistant.com
- 💬 Discord: [Rejoindre](https://discord.gg/financial-assistant)
- 📝 Issues: [GitHub Issues](https://github.com/votre-username/assistant-financier-intelligent/issues)

---

**Bon développement ! 🎉**
