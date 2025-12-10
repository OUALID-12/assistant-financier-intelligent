# 📱 Assistant Financier - Frontend Flutter

Application mobile cross-platform pour l'inclusion bancaire rurale avec support vocal multilingue.

## 🎯 Fonctionnalités

- ✅ Authentification utilisateur (JWT)
- 💬 Chat avec assistant IA (texte + vocal)
- 🗣️ Support multilingue : Français, Anglais, Arabe, Darija marocain
- 💰 Gestion des transactions financières
- 🏦 Demande et suivi de prêts
- 📊 Tableau de bord avec statistiques
- 🎤 Reconnaissance vocale et synthèse vocale
- 🌓 Interface adaptée RTL pour l'arabe

## 📋 Prérequis

- Flutter SDK 3.16.0+
- Dart SDK 3.0.0+
- Android Studio / Xcode (pour émulateurs)
- Backend API en cours d'exécution

## 🚀 Installation

```bash
# 1. Installer les dépendances
flutter pub get

# 2. Configurer l'URL de l'API
# Éditer lib/utils/constants.dart
static const String apiBaseUrl = 'http://votre-ip:8080/api';

# 3. Lancer l'application
flutter run
```

## 📁 Structure du Projet

```
lib/
├── main.dart                 # Point d'entrée de l'app
├── models/                   # Modèles de données
│   ├── user.dart
│   ├── transaction.dart
│   └── chat_message.dart
├── services/                 # Services API et métier
│   ├── api_service.dart
│   ├── auth_service.dart
│   └── voice_service.dart
├── providers/                # État global (Provider)
│   ├── auth_provider.dart
│   ├── chat_provider.dart
│   └── transaction_provider.dart
├── screens/                  # Écrans de l'application
│   ├── splash_screen.dart
│   ├── login_screen.dart
│   ├── register_screen.dart
│   ├── home_screen.dart
│   ├── chat_screen.dart
│   ├── transactions_screen.dart
│   ├── loans_screen.dart
│   └── profile_screen.dart
├── widgets/                  # Widgets réutilisables
└── utils/                    # Utilitaires et constantes
    └── constants.dart
```

## 🔧 Configuration

### URL de l'API

Éditer `lib/utils/constants.dart` :

```dart
// Pour émulateur Android
static const String apiBaseUrl = 'http://10.0.2.2:8080/api';

// Pour appareil physique (remplacer par votre IP)
static const String apiBaseUrl = 'http://192.168.1.100:8080/api';

// Pour iOS Simulator
static const String apiBaseUrl = 'http://localhost:8080/api';

// Pour production
static const String apiBaseUrl = 'https://api.votre-domaine.com/api';
```

### Permissions

#### Android (`android/app/src/main/AndroidManifest.xml`)

```xml
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.RECORD_AUDIO"/>
<uses-permission android:name="android.permission.MICROPHONE"/>
```

#### iOS (`ios/Runner/Info.plist`)

```xml
<key>NSMicrophoneUsageDescription</key>
<string>L'application a besoin d'accéder au microphone pour la reconnaissance vocale</string>
<key>NSSpeechRecognitionUsageDescription</key>
<string>L'application utilise la reconnaissance vocale pour l'assistant</string>
```

## 🌍 Support Multilingue

L'application supporte 4 langues :
- 🇬🇧 Anglais (ENGLISH)
- 🇫🇷 Français (FRENCH)
- 🇸🇦 Arabe (ARABIC)
- 🇲🇦 Darija marocain (MOROCCAN_DARIJA)

La langue est sélectionnable lors de l'inscription et modifiable dans les paramètres.

## 🎤 Fonctionnalités Vocales

### Reconnaissance Vocale
- Appuyez sur le bouton microphone dans le chat
- Parlez votre question
- L'application transcrit et envoie automatiquement

### Synthèse Vocale
- Les réponses de l'assistant peuvent être lues à voix haute
- Support des 4 langues configurées
- Contrôle du volume et de la vitesse

## 🧪 Tests

```bash
# Lancer tous les tests
flutter test

# Tests avec coverage
flutter test --coverage

# Analyser le code
flutter analyze
```

## 📱 Build

### Android APK

```bash
# Debug
flutter build apk --debug

# Release
flutter build apk --release

# Split par ABI (tailles réduites)
flutter build apk --split-per-abi
```

### iOS

```bash
flutter build ios --release
```

### Web

```bash
flutter build web --release
```

## 🎨 Thème et Design

L'application utilise Material Design 3 avec :
- Couleur principale : `#6C63FF` (Purple)
- Google Fonts : Poppins
- Design moderne avec cards et animations
- Support du mode sombre (à venir)

## 📦 Dépendances Principales

```yaml
dependencies:
  provider: ^6.1.1          # State management
  dio: ^5.4.0               # HTTP client
  shared_preferences: ^2.2.2 # Local storage
  speech_to_text: ^6.5.1    # Voice recognition
  flutter_tts: ^3.8.5       # Text-to-speech
  google_fonts: ^6.1.0      # Typography
  fl_chart: ^0.66.0         # Charts
```

## 🐛 Debugging

### Logs réseau

Les requêtes HTTP sont loggées dans la console :

```dart
// Activer les logs détaillés dans api_service.dart
dio.interceptors.add(LogInterceptor(
  requestBody: true,
  responseBody: true,
));
```

### Issues communes

**Erreur de connexion API:**
- Vérifier que le backend est lancé
- Vérifier l'URL dans constants.dart
- Vérifier les permissions Internet

**Microphone ne fonctionne pas:**
- Vérifier les permissions dans AndroidManifest.xml / Info.plist
- Redémarrer l'application après modification des permissions

**Synthèse vocale silencieuse:**
- Vérifier le volume de l'appareil
- Tester avec différentes langues
- Redémarrer le service TTS : `flutter run --hot-reload`

## 🚀 Déploiement

### Google Play Store

1. Configurer signing dans `android/app/build.gradle`
2. Build le bundle : `flutter build appbundle`
3. Uploader sur Play Console

### Apple App Store

1. Ouvrir dans Xcode : `open ios/Runner.xcworkspace`
2. Configurer signing et provisioning
3. Archive et upload vers App Store Connect

### Web

```bash
flutter build web --release
# Déployer le dossier build/web sur votre serveur
```

## 📖 Documentation

- [Documentation API](../docs/API.md)
- [Guide de déploiement](../docs/DEPLOYMENT.md)
- [README principal](../README.md)

## 🤝 Contribution

Voir [CONTRIBUTING.md](../CONTRIBUTING.md) pour les guidelines.

## 📄 Licence

MIT License - voir [LICENSE](../LICENSE)

---

**Développé avec ❤️ pour l'inclusion financière**
