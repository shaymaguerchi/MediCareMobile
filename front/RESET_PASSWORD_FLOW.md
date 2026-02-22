# Flux de Réinitialisation du Mot de Passe

## Vue d'ensemble
Le système de réinitialisation du mot de passe fonctionne en deux étapes:
1. L'utilisateur demande un code de réinitialisation (reçu par email)
2. L'utilisateur fournit le code + nouveau mot de passe pour réinitialiser

## Endpoints API

### 1. Demander un code de réinitialisation
**POST** `/api/auth/forgot-password`

**Request:**
```json
{
  "email": "user@example.com"
}
```

**Response (200 OK):**
```json
{
  "message": "Reset code sent to your email"
}
```

**Erreurs possibles:**
- 400: Email non trouvé

---

### 2. Vérifier le code et réinitialiser le mot de passe
**POST** `/api/auth/verify-reset-code`

**Request:**
```json
{
  "email": "user@example.com",
  "resetCode": "123456",
  "newPassword": "newPassword123",
  "confirmNewPassword": "newPassword123"
}
```

**Response (200 OK):**
```json
{
  "message": "Password reset successfully"
}
```

**Erreurs possibles:**
- 400: Code invalide
- 400: Code expiré (15 minutes)
- 400: Les mots de passe ne correspondent pas
- 400: Email non trouvé

---

## Flux Utilisateur (Frontend)

### Étape 1: Écran "Mot de passe oublié"
1. Utilisateur entre son email
2. Clique sur "Envoyer le code"
3. Appel API: `POST /api/auth/forgot-password`
4. Message de confirmation: "Code envoyé à votre email"

### Étape 2: Écran "Réinitialiser le mot de passe"
1. Utilisateur entre:
   - Le code reçu par email
   - Le nouveau mot de passe
   - Confirmation du mot de passe
2. Clique sur "Réinitialiser"
3. Appel API: `POST /api/auth/verify-reset-code`
4. Redirection vers l'écran de connexion

---

## Configuration Email

Le fichier `application.properties` contient la configuration SMTP:

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

**Important:** Pour Gmail, utiliser un "App Password" au lieu du mot de passe normal.

---

## Détails Techniques

### Modèle User
Nouveaux champs ajoutés:
- `resetCode`: Code de réinitialisation (6 chiffres)
- `resetCodeExpiry`: Timestamp d'expiration (15 minutes)

### Service EmailService
- Envoie le code par email
- Utilise Spring Mail

### Validations
- Code expire après 15 minutes
- Les mots de passe doivent correspondre
- Le code doit être valide et non expiré
