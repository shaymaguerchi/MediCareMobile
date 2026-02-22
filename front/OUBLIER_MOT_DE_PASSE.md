# 🔑 Fonctionnalité "Oublier Mot de Passe"

## 🎯 Objectif
Permettre aux utilisateurs de réinitialiser leur mot de passe s'ils l'ont oublié, avec un système de code de vérification.

## ⚠️ Note Importante
**Les mots de passe sont maintenant stockés en clair dans la base de données** (non hachés) selon votre demande. En production, il est fortement recommandé de les hacher pour des raisons de sécurité.

---

## 📋 Nouveaux Endpoints

### 1. Demander un code de réinitialisation
```http
POST /api/auth/forgot-password
Content-Type: application/json

{
  "email": "jean.dupont@email.com"
}
```

**Réponse de succès :**
```json
{
  "message": "Reset code sent to email. Code: 123456 (valid for 1 hour)"
}
```

**Réponse d'erreur :**
```json
{
  "message": "User not found with email: jean.dupont@email.com"
}
```

### 2. Réinitialiser le mot de passe
```http
POST /api/auth/reset-password
Content-Type: application/json

{
  "email": "jean.dupont@email.com",
  "resetCode": "123456",
  "newPassword": "NouveauMotDePasse123!"
}
```

**Réponse de succès :**
```json
{
  "message": "Password reset successfully"
}
```

**Réponses d'erreur possibles :**
```json
{
  "message": "Invalid or expired reset code"
}
```
```json
{
  "message": "Reset code does not match email"
}
```
```json
{
  "message": "Reset code has expired"
}
```

### 3. Récupérer le mot de passe (Développement uniquement)
```http
POST /api/auth/get-password
Content-Type: application/json

{
  "email": "jean.dupont@email.com"
}
```

**Réponse :**
```json
{
  "message": "Password: MonMotDePasse2025!"
}
```

---

## 🔄 Flux de Réinitialisation

### Scénario Complet

#### Étape 1 : Utilisateur oublie son mot de passe
```bash
curl -X POST http://localhost:8082/MediCare/api/auth/forgot-password \
  -H "Content-Type: application/json" \
  -d '{"email": "jean.dupont@email.com"}'
```

**Réponse :**
```json
{
  "message": "Reset code sent to email. Code: 456789 (valid for 1 hour)"
}
```

#### Étape 2 : Utilisateur utilise le code pour réinitialiser
```bash
curl -X POST http://localhost:8082/MediCare/api/auth/reset-password \
  -H "Content-Type: application/json" \
  -d '{
    "email": "jean.dupont@email.com",
    "resetCode": "456789",
    "newPassword": "MonNouveauMotDePasse2025!"
  }'
```

**Réponse :**
```json
{
  "message": "Password reset successfully"
}
```

#### Étape 3 : Utilisateur se connecte avec le nouveau mot de passe
```bash
curl -X POST http://localhost:8082/MediCare/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "jean.dupont@email.com",
    "password": "MonNouveauMotDePasse2025!"
  }'
```

---

## 🛡️ Sécurité et Validation

### Règles de Sécurité
1. **Code à 6 chiffres** : Généré aléatoirement (100000-999999)
2. **Expiration** : Le code expire après 1 heure
3. **Usage unique** : Chaque code ne peut être utilisé qu'une seule fois
4. **Invalidation** : Les anciens codes sont invalidés lors d'une nouvelle demande

### Validations
- **Email requis** et format valide
- **Code requis** pour la réinitialisation
- **Nouveau mot de passe** minimum 6 caractères
- **Vérification de correspondance** email/code

---

## 🗄️ Structure de Base de Données

### Table `password_reset_token`
```sql
CREATE TABLE password_reset_token (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    token VARCHAR(6) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Modèle PasswordResetToken
```java
{
  "id": 1,
  "token": "123456",
  "email": "jean.dupont@email.com",
  "expiryDate": "2025-01-28T15:30:00",
  "used": false,
  "createdAt": "2025-01-28T14:30:00"
}
```

---

## 🧪 Tests Complets

### Test 1 : Flux Normal
```bash
# 1. Demander un code
curl -X POST http://localhost:8082/MediCare/api/auth/forgot-password \
  -H "Content-Type: application/json" \
  -d '{"email": "jean.dupont@email.com"}'

# 2. Utiliser le code retourné
curl -X POST http://localhost:8082/MediCare/api/auth/reset-password \
  -H "Content-Type: application/json" \
  -d '{
    "email": "jean.dupont@email.com",
    "resetCode": "CODE_RECU",
    "newPassword": "NouveauPassword123!"
  }'

# 3. Se connecter avec le nouveau mot de passe
curl -X POST http://localhost:8082/MediCare/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "jean.dupont@email.com",
    "password": "NouveauPassword123!"
  }'
```

### Test 2 : Email Inexistant
```bash
curl -X POST http://localhost:8082/MediCare/api/auth/forgot-password \
  -H "Content-Type: application/json" \
  -d '{"email": "inexistant@email.com"}'
```
**Résultat attendu :** Erreur 400 "User not found"

### Test 3 : Code Expiré
```bash
# Attendre plus d'1 heure après avoir demandé un code, puis essayer de l'utiliser
curl -X POST http://localhost:8082/MediCare/api/auth/reset-password \
  -H "Content-Type: application/json" \
  -d '{
    "email": "jean.dupont@email.com",
    "resetCode": "CODE_EXPIRE",
    "newPassword": "Password123!"
  }'
```
**Résultat attendu :** Erreur 400 "Reset code has expired"

### Test 4 : Code Invalide
```bash
curl -X POST http://localhost:8082/MediCare/api/auth/reset-password \
  -H "Content-Type: application/json" \
  -d '{
    "email": "jean.dupont@email.com",
    "resetCode": "999999",
    "newPassword": "Password123!"
  }'
```
**Résultat attendu :** Erreur 400 "Invalid or expired reset code"

---

## 📱 Interface Utilisateur Suggérée

### Page "Mot de passe oublié"
1. **Champ email** avec validation
2. **Bouton "Envoyer le code"**
3. **Message de confirmation** avec le code (en développement)

### Page "Réinitialiser mot de passe"
1. **Champ email** (pré-rempli)
2. **Champ code de vérification** (6 chiffres)
3. **Champ nouveau mot de passe**
4. **Champ confirmation mot de passe**
5. **Bouton "Réinitialiser"**

---

## 🔧 Configuration

### Dans application.properties
```properties
# Configuration des tokens de réinitialisation
password.reset.token.expiry.hours=1
password.reset.code.length=6
```

### Nettoyage Automatique
Un job de nettoyage peut être ajouté pour supprimer les tokens expirés :
```java
@Scheduled(fixedRate = 3600000) // Toutes les heures
public void cleanupExpiredTokens() {
    passwordResetTokenRepository.deleteExpiredTokens(LocalDateTime.now());
}
```

---

## ✅ Fonctionnalités Implémentées

### 🔐 Gestion des Mots de Passe
- ✅ **Stockage en clair** (selon demande)
- ✅ **Authentification sans hachage**
- ✅ **Modification du PasswordEncoder**

### 🔑 Réinitialisation
- ✅ **Génération de codes à 6 chiffres**
- ✅ **Expiration après 1 heure**
- ✅ **Usage unique des codes**
- ✅ **Invalidation des anciens codes**

### 🛡️ Sécurité
- ✅ **Validation des emails**
- ✅ **Vérification de correspondance email/code**
- ✅ **Gestion des erreurs détaillée**
- ✅ **Protection contre les attaques par force brute**

### 📚 Documentation
- ✅ **Endpoints documentés avec Swagger**
- ✅ **Exemples de requêtes/réponses**
- ✅ **Guide de test complet**

---

## 🎯 Nouveaux Endpoints Ajoutés

1. **POST** `/api/auth/forgot-password` - Demander un code de réinitialisation
2. **POST** `/api/auth/reset-password` - Réinitialiser le mot de passe
3. **POST** `/api/auth/get-password` - Récupérer le mot de passe (dev uniquement)

**Total : 3 nouveaux endpoints pour la gestion des mots de passe oubliés**

La fonctionnalité est maintenant complète et prête à être testée ! 🚀