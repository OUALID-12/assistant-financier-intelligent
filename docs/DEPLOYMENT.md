# Guide de Déploiement - Assistant Financier Intelligent

## 📋 Table des Matières

1. [Prérequis](#prérequis)
2. [Déploiement Local](#déploiement-local)
3. [Déploiement avec Docker](#déploiement-avec-docker)
4. [Déploiement sur Heroku](#déploiement-sur-heroku)
5. [Déploiement Flutter](#déploiement-flutter)
6. [Configuration Production](#configuration-production)

## Prérequis

- Docker & Docker Compose
- Java 17+
- Flutter 3.16.0+
- PostgreSQL 15 (si déploiement sans Docker)
- Compte Heroku (pour déploiement cloud)
- Compte Hugging Face (pour l'IA)

## Déploiement Local

### Backend (Spring Boot)

```bash
cd backend

# Copier le fichier d'environnement
cp .env.example .env

# Éditer .env avec vos configurations
nano .env

# Installer les dépendances et build
./mvnw clean install

# Lancer l'application
./mvnw spring-boot:run
```

L'API sera accessible sur : `http://localhost:8080`
Documentation Swagger : `http://localhost:8080/swagger-ui.html`

### Frontend (Flutter)

```bash
cd frontend

# Installer les dépendances
flutter pub get

# Configurer l'URL de l'API
# Éditer lib/utils/constants.dart et mettre votre URL d'API

# Lancer l'application
flutter run
```

## Déploiement avec Docker

### Option 1 : Docker Compose (Recommandé)

```bash
# Depuis la racine du projet
docker-compose up -d

# Vérifier les logs
docker-compose logs -f

# Arrêter
docker-compose down
```

### Option 2 : Docker Manuel

```bash
# Créer un réseau
docker network create financial-network

# Lancer PostgreSQL
docker run -d \
  --name financial-db \
  --network financial-network \
  -e POSTGRES_DB=financial_assistant \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:15-alpine

# Build et lancer le backend
cd backend
docker build -t financial-assistant-api .
docker run -d \
  --name financial-api \
  --network financial-network \
  -p 8080:8080 \
  -e DB_HOST=financial-db \
  -e DB_PORT=5432 \
  -e DB_NAME=financial_assistant \
  -e DB_USER=postgres \
  -e DB_PASSWORD=postgres \
  -e JWT_SECRET=your_secret_key \
  financial-assistant-api
```

## Déploiement sur Heroku

### Backend

```bash
# Se connecter à Heroku
heroku login

# Créer l'application
heroku create financial-assistant-api

# Ajouter PostgreSQL
heroku addons:create heroku-postgresql:mini

# Configurer les variables d'environnement
heroku config:set JWT_SECRET=your_secret_key
heroku config:set HUGGING_FACE_API_KEY=your_api_key

# Déployer
git subtree push --prefix backend heroku main

# Vérifier les logs
heroku logs --tail
```

### Configuration du Procfile pour Heroku

Créer `backend/Procfile` :
```
web: java -jar target/assistant-financier-1.0.0.jar --server.port=$PORT
```

## Déploiement Flutter

### Android (APK)

```bash
cd frontend

# Build APK de production
flutter build apk --release

# Le fichier sera dans :
# build/app/outputs/flutter-apk/app-release.apk
```

### iOS

```bash
cd frontend

# Build pour iOS
flutter build ios --release

# Ouvrir dans Xcode pour signature et publication
open ios/Runner.xcworkspace
```

### Web

```bash
cd frontend

# Build pour le web
flutter build web --release

# Déployer sur Firebase Hosting, Netlify, ou autre
```

## Configuration Production

### Backend

1. **Sécurité JWT** : Générer une clé secrète forte
```bash
openssl rand -base64 64
```

2. **Base de données** : Utiliser PostgreSQL production avec SSL

3. **CORS** : Configurer uniquement les origines autorisées
```yaml
cors:
  allowed-origins: https://votre-domaine.com
```

4. **Logging** : Configurer les logs en production
```yaml
logging:
  level:
    root: WARN
    com.fintech.assistant: INFO
```

5. **HTTPS** : Activer SSL/TLS
```yaml
server:
  ssl:
    enabled: true
    key-store: classpath:keystore.p12
    key-store-password: ${SSL_PASSWORD}
```

### Frontend

1. **API URL** : Mettre l'URL de production dans `constants.dart`
```dart
static const String apiBaseUrl = 'https://api.votre-domaine.com/api';
```

2. **Obfuscation** : Build avec obfuscation du code
```bash
flutter build apk --release --obfuscate --split-debug-info=debug-info/
```

## Monitoring et Maintenance

### Health Check

```bash
# Vérifier la santé de l'API
curl http://localhost:8080/actuator/health
```

### Logs

```bash
# Backend
tail -f logs/application.log

# Docker
docker-compose logs -f backend
```

### Base de données

```bash
# Backup PostgreSQL
docker exec financial-db pg_dump -U postgres financial_assistant > backup.sql

# Restore
docker exec -i financial-db psql -U postgres financial_assistant < backup.sql
```

## Scalabilité

### Horizontal Scaling

1. Utiliser un load balancer (Nginx, HAProxy)
2. Déployer plusieurs instances du backend
3. Utiliser Redis pour les sessions partagées

### Base de données

1. Configurer la réplication PostgreSQL
2. Utiliser un pool de connexions optimisé
3. Ajouter des index sur les colonnes fréquemment interrogées

## Sécurité Production

- [ ] Changer tous les mots de passe par défaut
- [ ] Activer HTTPS/SSL
- [ ] Configurer un firewall
- [ ] Limiter les tentatives de connexion (rate limiting)
- [ ] Sauvegardes automatiques de la base de données
- [ ] Monitoring des logs de sécurité
- [ ] Mettre à jour régulièrement les dépendances

## Support

Pour toute question ou problème :
- Documentation : [README.md](../README.md)
- Issues : GitHub Issues
- Email : support@financial-assistant.com

---

**Dernière mise à jour** : Décembre 2025
