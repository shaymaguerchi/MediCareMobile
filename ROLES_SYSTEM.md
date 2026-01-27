# 🔐 Système de Rôles - MediCare

## Vue d'ensemble

MediCare utilise un système de rôles simplifié avec seulement **deux rôles** pour garantir une gestion claire et sécurisée des permissions.

## 👥 Rôles Disponibles

### 1. DOCTOR (Médecin)
**Permissions :**
- ✅ Voir la liste de tous les patients
- ✅ Consulter le profil de n'importe quel patient
- ✅ Modifier son propre profil médecin
- ✅ Gérer ses disponibilités (créer, modifier, supprimer)
- ✅ Confirmer/annuler les rendez-vous
- ✅ Consulter tous ses rendez-vous
- ✅ Rechercher d'autres médecins

**Restrictions :**
- ❌ Ne peut pas créer de rendez-vous (seuls les patients peuvent en créer)
- ❌ Ne peut pas modifier le profil d'autres médecins
- ❌ Ne peut pas modifier les profils des patients

### 2. PATIENT (Patient)
**Permissions :**
- ✅ Consulter son propre profil uniquement
- ✅ Modifier son propre profil patient
- ✅ Rechercher des médecins par spécialité ou nom
- ✅ Consulter les disponibilités des médecins
- ✅ Créer des rendez-vous avec les médecins
- ✅ Consulter ses propres rendez-vous
- ✅ Annuler/modifier ses rendez-vous

**Restrictions :**
- ❌ Ne peut pas voir la liste de tous les patients
- ❌ Ne peut pas consulter le profil d'autres patients
- ❌ Ne peut pas gérer les disponibilités
- ❌ Ne peut pas confirmer les rendez-vous (seuls les médecins peuvent)

## 🛡️ Matrice des Permissions

| Fonctionnalité | DOCTOR | PATIENT |
|----------------|--------|---------|
| **Authentification** |
| S'inscrire | ✅ | ✅ |
| Se connecter | ✅ | ✅ |
| **Gestion des profils** |
| Voir son propre profil | ✅ | ✅ |
| Modifier son propre profil | ✅ | ✅ |
| Voir tous les patients | ✅ | ❌ |
| Voir le profil d'un patient spécifique | ✅ | ❌* |
| **Recherche de médecins** |
| Rechercher des médecins | ✅ | ✅ |
| Voir les spécialités disponibles | ✅ | ✅ |
| **Gestion des disponibilités** |
| Créer des créneaux | ✅ | ❌ |
| Modifier ses créneaux | ✅ | ❌ |
| Supprimer ses créneaux | ✅ | ❌ |
| Consulter les disponibilités | ✅ | ✅ |
| **Gestion des rendez-vous** |
| Créer un rendez-vous | ❌ | ✅ |
| Confirmer un rendez-vous | ✅ | ❌ |
| Annuler un rendez-vous | ✅ | ✅ |
| Modifier un rendez-vous | ✅ | ✅ |
| Consulter ses rendez-vous | ✅ | ✅ |

*\* Les patients ne peuvent voir que leur propre profil*

## 🔒 Implémentation de la Sécurité

### 1. Authentification JWT
Tous les endpoints protégés nécessitent un token JWT valide dans le header :
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 2. Annotations de Sécurité

#### @PreAuthorize
Utilisée pour contrôler l'accès au niveau des méthodes :

```java
// Accessible uniquement aux médecins
@PreAuthorize("hasRole('DOCTOR')")
public ResponseEntity<List<User>> getAllPatients() { ... }

// Accessible uniquement aux patients
@PreAuthorize("hasRole('PATIENT')")
public ResponseEntity<User> createAppointment() { ... }

// Accessible aux deux rôles
@PreAuthorize("hasRole('DOCTOR') or hasRole('PATIENT')")
public ResponseEntity<User> getProfile() { ... }
```

### 3. Vérifications dans les Services

Les services implémentent des vérifications supplémentaires :

```java
// Vérifier que l'utilisateur modifie son propre profil
if (!currentUser.getId().equals(userId)) {
    throw new RuntimeException("You can only update your own profile");
}

// Vérifier que le patient ne peut voir que son profil
if (currentUser.getRole() == Role.PATIENT && !currentUser.getId().equals(patientId)) {
    throw new RuntimeException("You can only access your own profile");
}
```

## 📋 Endpoints par Rôle

### Endpoints DOCTOR uniquement
```
GET    /api/patients                    - Liste tous les patients
POST   /api/availability/doctor/{id}    - Créer une disponibilité
PUT    /api/appointments/{id}/confirm   - Confirmer un rendez-vous
```

### Endpoints PATIENT uniquement
```
POST   /api/appointments                - Créer un rendez-vous
GET    /api/patients/me                 - Son propre profil
```

### Endpoints communs (DOCTOR + PATIENT)
```
GET    /api/doctors                     - Liste des médecins
GET    /api/doctors/search              - Rechercher des médecins
PUT    /api/doctors/{id}/profile        - Modifier son profil (médecin)
PUT    /api/patients/{id}/profile       - Modifier son profil (patient)
GET    /api/appointments/patient/{id}   - Ses rendez-vous
PUT    /api/appointments/{id}/cancel    - Annuler un rendez-vous
```

### Endpoints publics (pas d'authentification)
```
POST   /api/auth/register/doctor        - Inscription médecin
POST   /api/auth/register/patient       - Inscription patient
POST   /api/auth/login                  - Connexion
GET    /api/test/health                 - Test de santé
```

## 🧪 Tests des Rôles

### Endpoints de Test
```
GET /api/test/doctor-only    - Test accès médecin
GET /api/test/patient-only   - Test accès patient
GET /api/test/protected      - Test authentification
GET /api/test/roles          - Rôles disponibles
```

### Scénarios de Test

#### 1. Test Médecin
```bash
# 1. Inscription médecin
curl -X POST /api/auth/register/doctor \
  -d '{"userName":"Dr. Test","email":"test@doctor.com","password":"password","specialty":"Test"}'

# 2. Test accès médecin
curl -X GET /api/test/doctor-only \
  -H "Authorization: Bearer {token}"

# 3. Voir tous les patients
curl -X GET /api/patients \
  -H "Authorization: Bearer {token}"
```

#### 2. Test Patient
```bash
# 1. Inscription patient
curl -X POST /api/auth/register/patient \
  -d '{"userName":"Patient Test","email":"test@patient.com","password":"password"}'

# 2. Test accès patient
curl -X GET /api/test/patient-only \
  -H "Authorization: Bearer {token}"

# 3. Tentative d'accès médecin (doit échouer)
curl -X GET /api/test/doctor-only \
  -H "Authorization: Bearer {token}"
# Réponse attendue: 403 Forbidden
```

## ⚠️ Gestion des Erreurs

### Erreurs d'Autorisation
- **401 Unauthorized** : Token manquant ou invalide
- **403 Forbidden** : Rôle insuffisant pour l'action
- **400 Bad Request** : Tentative d'accès à des données non autorisées

### Messages d'Erreur Typiques
```json
{
  "message": "You can only update your own profile"
}
```

```json
{
  "message": "You can only access your own profile"
}
```

## 🚀 Avantages du Système Simplifié

### 1. **Clarté**
- Seulement 2 rôles = moins de confusion
- Permissions claires et logiques
- Facile à comprendre pour les développeurs

### 2. **Sécurité**
- Principe du moindre privilège
- Séparation claire des responsabilités
- Vérifications multiples (annotation + service)

### 3. **Maintenabilité**
- Code plus simple à maintenir
- Tests plus faciles à écrire
- Moins de cas d'edge à gérer

### 4. **Performance**
- Moins de vérifications complexes
- Logique d'autorisation optimisée
- Requêtes de base de données simplifiées

## 🔄 Évolutions Futures

Si besoin d'étendre le système :

### Rôles Potentiels (non implémentés)
- **ADMIN** : Administration système
- **NURSE** : Personnel infirmier
- **RECEPTIONIST** : Réceptionniste

### Permissions Granulaires
- Système de permissions par fonctionnalité
- Rôles composites
- Permissions temporaires

---

Le système de rôles MediCare est conçu pour être **simple, sécurisé et efficace**, répondant parfaitement aux besoins d'une application de gestion de rendez-vous médicaux.