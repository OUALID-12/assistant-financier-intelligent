# Documentation API - Assistant Financier Intelligent

## 🔐 Authentification

Toutes les requêtes nécessitent un token JWT dans le header :
```
Authorization: Bearer <your_jwt_token>
```

### POST /api/auth/register
Inscription d'un nouvel utilisateur

**Request Body:**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "phoneNumber": "+212600000000",
  "preferredLanguage": "FRENCH"
}
```

**Response (200):**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "USER",
  "preferredLanguage": "FRENCH"
}
```

### POST /api/auth/login
Connexion utilisateur

**Request Body:**
```json
{
  "username": "john_doe",
  "password": "password123"
}
```

**Response (200):** Même format que register

---

## 💬 Assistant IA

### POST /api/assistant/chat
Envoyer un message à l'assistant IA

**Request Body:**
```json
{
  "message": "Comment puis-je économiser de l'argent?",
  "language": "FRENCH",
  "isVoice": false
}
```

**Response (200):**
```json
{
  "response": "Voici mes conseils pour bien épargner...",
  "intentDetected": "SAVINGS_INQUIRY",
  "confidence": 0.85,
  "timestamp": "2025-12-09T11:48:20",
  "conversationId": 123
}
```

### GET /api/assistant/history/{userId}
Récupérer l'historique des conversations

**Response (200):**
```json
[
  {
    "id": 1,
    "userMessage": "Comment économiser?",
    "assistantResponse": "Voici mes conseils...",
    "messageType": "TEXT",
    "language": "FRENCH",
    "createdAt": "2025-12-09T10:30:00"
  }
]
```

---

## 💰 Transactions

### POST /api/transactions
Créer une nouvelle transaction

**Request Body:**
```json
{
  "amount": 150.50,
  "type": "EXPENSE",
  "category": "FOOD",
  "description": "Courses du mois",
  "merchantName": "Carrefour"
}
```

**Response (200):**
```json
{
  "id": 1,
  "amount": 150.50,
  "type": "EXPENSE",
  "category": "FOOD",
  "description": "Courses du mois",
  "transactionDate": "2025-12-09T11:48:20",
  "balanceAfter": 1849.50
}
```

### GET /api/transactions
Récupérer toutes les transactions de l'utilisateur

**Response (200):** Array de transactions

### GET /api/transactions/stats
Obtenir les statistiques financières

**Response (200):**
```json
{
  "totalIncome": 5000.00,
  "totalExpenses": 3150.50,
  "totalSavings": 500.00,
  "currentBalance": 1849.50,
  "totalTransactions": 45
}
```

### DELETE /api/transactions/{id}
Supprimer une transaction

**Response (204):** No Content

---

## 🏦 Prêts

### POST /api/loans/apply
Faire une demande de prêt

**Request Body:**
```json
{
  "requestedAmount": 10000.00,
  "loanTermMonths": 24,
  "loanPurpose": "BUSINESS",
  "interestRate": 5.0
}
```

**Response (200):**
```json
{
  "id": 1,
  "requestedAmount": 10000.00,
  "approvedAmount": null,
  "interestRate": 5.0,
  "loanTermMonths": 24,
  "status": "PENDING",
  "loanPurpose": "BUSINESS",
  "eligibilityScore": 75.5,
  "riskAssessment": "MEDIUM RISK: Acceptable candidate...",
  "monthlyPayment": 438.71,
  "createdAt": "2025-12-09T11:48:20"
}
```

### GET /api/loans/eligibility
Vérifier l'éligibilité pour un prêt

**Query Parameters:**
- `amount`: Montant demandé (required)
- `termMonths`: Durée en mois (required)

**Response (200):**
```json
{
  "eligibilityScore": 75.5,
  "isEligible": true,
  "recommendedInterestRate": 4.5,
  "estimatedMonthlyPayment": 438.71,
  "riskLevel": "MEDIUM",
  "recommendations": [
    "Your application is likely to be approved with standard terms"
  ]
}
```

### GET /api/loans
Récupérer les prêts de l'utilisateur

**Response (200):** Array de prêts

### PUT /api/loans/{id}/status (Admin only)
Mettre à jour le statut d'un prêt

**Query Parameters:**
- `status`: PENDING | APPROVED | REJECTED | DISBURSED | COMPLETED

**Response (200):** Loan object mis à jour

---

## 📊 Types et Énumérations

### Transaction Types
- `INCOME` : Revenu
- `EXPENSE` : Dépense
- `SAVINGS` : Épargne
- `LOAN_PAYMENT` : Remboursement de prêt

### Transaction Categories
**Revenue:**
- `SALARY`, `BUSINESS`, `AGRICULTURE`, `OTHER_INCOME`

**Dépenses:**
- `FOOD`, `TRANSPORT`, `HEALTHCARE`, `EDUCATION`
- `UTILITIES`, `ENTERTAINMENT`, `CLOTHING`, `OTHER_EXPENSE`

**Épargne & Prêts:**
- `SAVINGS`, `LOAN`, `INVESTMENT`

### Loan Purposes
- `AGRICULTURE` : Agriculture
- `BUSINESS` : Commerce
- `EDUCATION` : Éducation
- `HEALTHCARE` : Santé
- `HOME_IMPROVEMENT` : Amélioration de l'habitat
- `EMERGENCY` : Urgence
- `OTHER` : Autre

### Loan Status
- `PENDING` : En attente
- `APPROVED` : Approuvé
- `REJECTED` : Rejeté
- `DISBURSED` : Décaissé
- `COMPLETED` : Complété

### Languages
- `ENGLISH` : Anglais
- `FRENCH` : Français
- `ARABIC` : Arabe
- `MOROCCAN_DARIJA` : Darija marocain

---

## ❌ Codes d'Erreur

| Code | Description |
|------|-------------|
| 400 | Bad Request - Données invalides |
| 401 | Unauthorized - Token manquant ou invalide |
| 403 | Forbidden - Accès refusé |
| 404 | Not Found - Ressource non trouvée |
| 409 | Conflict - Ressource déjà existante |
| 500 | Internal Server Error - Erreur serveur |

**Format d'erreur:**
```json
{
  "timestamp": "2025-12-09T11:48:20",
  "status": 400,
  "error": "Bad Request",
  "message": "Username already exists",
  "path": "/api/auth/register"
}
```

---

## 🧪 Exemples avec cURL

### Inscription
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "preferredLanguage": "FRENCH"
  }'
```

### Connexion
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

### Chat avec l'assistant
```bash
curl -X POST http://localhost:8080/api/assistant/chat \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "message": "Comment économiser de l argent?",
    "language": "FRENCH"
  }'
```

### Créer une transaction
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "amount": 150.50,
    "type": "EXPENSE",
    "category": "FOOD",
    "description": "Courses"
  }'
```

---

## 📚 Documentation Interactive

Une documentation Swagger interactive est disponible à :
`http://localhost:8080/swagger-ui.html`

Elle permet de :
- Tester les endpoints directement
- Voir les schémas de données
- Générer des exemples de requêtes

---

**Version:** 1.0.0  
**Dernière mise à jour:** Décembre 2025
