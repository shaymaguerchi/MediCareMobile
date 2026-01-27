# ⚡ Référence Rapide API MediCare

## 🌐 Base URL
```
http://localhost:8082/MediCare
```

## 🔑 Authentification
```http
Authorization: Bearer {token}
```

---

# 📋 ENDPOINTS PAR CATÉGORIE

## 🔐 AUTHENTIFICATION (6 endpoints)
| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| `POST` | `/api/auth/register/doctor` | Inscription médecin | Public |
| `POST` | `/api/auth/register/patient` | Inscription patient | Public |
| `POST` | `/api/auth/login` | Connexion | Public |
| `POST` | `/api/auth/forgot-password` | Demander code reset | Public |
| `POST` | `/api/auth/reset-password` | Réinitialiser mot de passe | Public |
| `POST` | `/api/auth/get-password` | Récupérer mot de passe (dev) | Public |

## 👨‍⚕️ MÉDECINS (7 endpoints)
| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| `GET` | `/api/doctors` | Liste médecins | Public |
| `GET` | `/api/doctors/{id}` | Détails médecin | Public |
| `GET` | `/api/doctors/specialty/{specialty}` | Médecins par spécialité | Public |
| `GET` | `/api/doctors/search?query={query}` | Recherche médecins | Public |
| `GET` | `/api/doctors/specialties` | Liste spécialités | Public |
| `GET` | `/api/doctors/me` | Mon profil | DOCTOR |
| `PUT` | `/api/doctors/{id}/profile` | Modifier profil | DOCTOR |

## 🏥 PATIENTS (4 endpoints)
| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| `GET` | `/api/patients` | Liste patients | DOCTOR/ADMIN |
| `GET` | `/api/patients/{id}` | Détails patient | DOCTOR/ADMIN/PATIENT |
| `GET` | `/api/patients/me` | Mon profil | PATIENT |
| `PUT` | `/api/patients/{id}/profile` | Modifier profil | PATIENT |

## 📅 RENDEZ-VOUS PATIENTS (7 endpoints)
| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| `POST` | `/api/appointments` | Créer RDV | PATIENT |
| `GET` | `/api/appointments/my-appointments` | Mes RDV | PATIENT |
| `GET` | `/api/appointments/patient/{id}/upcoming` | Prochains RDV | PATIENT |
| `GET` | `/api/appointments/patient/{id}/status/{status}` | RDV par statut | PATIENT |
| `PUT` | `/api/appointments/{id}/update-date` | Modifier date | PATIENT/DOCTOR |
| `PUT` | `/api/appointments/{id}/cancel` | Annuler RDV | PATIENT/DOCTOR |
| `DELETE` | `/api/appointments/{id}` | Supprimer RDV | PATIENT/DOCTOR |

## 📅 RENDEZ-VOUS MÉDECINS (6 endpoints)
| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| `GET` | `/api/appointments/doctor/{id}` | Mes RDV | DOCTOR |
| `GET` | `/api/appointments/doctor/{id}/status/{status}` | RDV par statut | DOCTOR |
| `GET` | `/api/appointments/doctor/{id}/range` | RDV par période | DOCTOR |
| `PUT` | `/api/appointments/{id}/confirm` | Confirmer RDV | DOCTOR |
| `PUT` | `/api/appointments/{id}/reject` | Refuser RDV | DOCTOR |
| `GET` | `/api/appointments/patient/{id}` | RDV d'un patient | DOCTOR |

## 🔍 COMMUN (1 endpoint)
| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| `GET` | `/api/appointments/{id}` | Détails RDV | JWT |

## 🧪 TESTS (0 endpoints)
*Endpoints de test supprimés*

---

# 🚀 EXEMPLES RAPIDES

## Inscription & Connexion
```bash
# Inscription médecin
curl -X POST http://localhost:8082/MediCare/api/auth/register/doctor \
  -H "Content-Type: application/json" \
  -d '{"userName":"Dr. Martin","email":"martin@hospital.com","password":"pass123","specialty":"Cardiologie"}'

# Connexion
curl -X POST http://localhost:8082/MediCare/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"martin@hospital.com","password":"pass123"}'
```

## Rendez-vous
```bash
# Créer RDV (patient)
curl -X POST http://localhost:8082/MediCare/api/appointments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer TOKEN" \
  -d '{"doctorId":15,"appointmentDate":"2025-02-15T10:00:00"}'

# Confirmer RDV (médecin)
curl -X PUT http://localhost:8082/MediCare/api/appointments/201/confirm \
  -H "Authorization: Bearer TOKEN"
```

## Mot de passe oublié
```bash
# Demander code
curl -X POST http://localhost:8082/MediCare/api/auth/forgot-password \
  -H "Content-Type: application/json" \
  -d '{"email":"user@email.com"}'

# Réinitialiser
curl -X POST http://localhost:8082/MediCare/api/auth/reset-password \
  -H "Content-Type: application/json" \
  -d '{"email":"user@email.com","resetCode":"123456","newPassword":"newpass123"}'
```

---

# 📊 STATUTS

## Rôles Utilisateur
- `DOCTOR` - Médecin
- `PATIENT` - Patient  
- `ADMIN` - Administrateur

## Statuts Rendez-vous
- `PENDING` - En attente
- `CONFIRMED` - Confirmé
- `CANCELLED` - Annulé

---

# ⚠️ ERREURS FRÉQUENTES

| Code | Message | Solution |
|------|---------|----------|
| 400 | "Email already exists" | Changer l'email |
| 400 | "Invalid email or password" | Vérifier identifiants |
| 400 | "Appointment date cannot be in the past" | Date future |
| 400 | "You can only view your own appointments" | Utiliser son ID |
| 401 | "Unauthorized" | Ajouter token JWT |
| 403 | "Access Denied" | Vérifier le rôle |

---

# 🎯 CHECKLIST TEST

- [ ] Inscription médecin/patient
- [ ] Connexion avec tokens
- [ ] Création rendez-vous
- [ ] Confirmation par médecin
- [ ] Modification profils
- [ ] Mot de passe oublié
- [ ] Tests de sécurité

**Total : 32 endpoints | 2 modules complets** ✅