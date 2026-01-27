# MediCare - Système de Gestion de Rendez-vous Médicaux

## Description
MediCare est une application Spring Boot pour la gestion des rendez-vous médicaux entre médecins et patients. L'application offre des fonctionnalités complètes de gestion de profils, de disponibilités, de rendez-vous et de notifications.

## Fonctionnalités Principales

### 1. Gestion des Profils
- **Profil Médecin** : Spécialité, téléphone, adresse
- **Profil Patient** : Date de naissance, genre, téléphone, adresse, historique médical
- **Authentification JWT** : Inscription et connexion sécurisées
- **Rôles** : DOCTOR, PATIENT

### 2. Recherche de Médecins
- Recherche par spécialité
- Recherche par nom
- Liste de toutes les spécialités disponibles
- Liste de tous les médecins

### 3. Gestion des Disponibilités (Médecins)
- Création de créneaux horaires
- Suppression de créneaux
- Validation des chevauchements (prévention des conflits)
- Marquage disponible/indisponible
- Consultation des disponibilités par plage de dates

### 4. Prise de Rendez-vous (Patients)
- Réservation de rendez-vous
- Vérification automatique de disponibilité
- Statuts : PENDING, CONFIRMED, CANCELLED
- Consultation des rendez-vous à venir

### 5. Modification et Annulation
- Modification de la date par patient ou médecin
- Annulation par patient ou médecin
- Validation pour empêcher les conflits

### 6. Gestion par le Médecin
- Agenda des rendez-vous
- Confirmation des rendez-vous
- Annulation des rendez-vous
- Filtrage par statut et date

### 7. Système de Notifications
- Notifications automatiques pour :
  - Création de rendez-vous
  - Modification de rendez-vous
  - Annulation de rendez-vous
  - Confirmation de rendez-vous
- Compteur de notifications non lues
- Marquage comme lu

### 8. Prévention des Conflits Horaires
- Validation des créneaux de disponibilité
- Vérification des rendez-vous existants
- Validation des dates (pas dans le passé)

## Architecture Technique

### Stack Technique
- **Backend** : Spring Boot 3.x
- **Sécurité** : Spring Security + JWT
- **Base de données** : JPA/Hibernate
- **Documentation** : Swagger/OpenAPI 3
- **Build** : Maven

### Structure du Projet
```
src/main/java/com/example/medicare/
├── config/
│   └── SwaggerConfig.java
├── controller/
│   ├── AppointmentController.java
│   ├── AvailabilityController.java
│   ├── DoctorController.java
│   ├── NotificationController.java
│   └── PatientController.java
├── DTO/
│   ├── AuthResponse.java
│   ├── AvailabilityDTO.java
│   ├── DoctorDTO.java
│   ├── LoginRequest.java
│   ├── PatientDTO.java
│   └── RegisterRequest.java
├── model/
│   ├── Appointment.java
│   ├── Availability.java
│   ├── Notification.java
│   ├── Role.java
│   ├── Status.java
│   └── User.java
├── repository/
│   ├── AppointmentRepository.java
│   ├── AvailabilityRepository.java
│   ├── NotificationRepository.java
│   └── UserRepository.java
├── security/
│   ├── AuthController.java
│   ├── AuthService.java
│   ├── CustomUserDetailsService.java
│   ├── JwtRequestFilter.java
│   ├── JwtUtil.java
│   └── SecurityConfig.java
└── service/
    ├── AppointmentService.java
    ├── AvailabilityService.java
    ├── DoctorService.java
    ├── NotificationService.java
    └── PatientService.java
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Inscription (public)
- `POST /api/auth/login` - Connexion (public)

### Doctors
- `GET /api/doctors` - Liste des médecins (public)
- `GET /api/doctors/{id}` - Détails d'un médecin (public)
- `GET /api/doctors/specialty/{specialty}` - Recherche par spécialité (public)
- `GET /api/doctors/search?query={query}` - Recherche (public)
- `GET /api/doctors/specialties` - Liste des spécialités (public)
- `PUT /api/doctors/{id}/profile` - Mise à jour profil (DOCTOR)

### Patients
- `GET /api/patients` - Liste des patients (DOCTOR)
- `GET /api/patients/{id}` - Détails d'un patient (DOCTOR/PATIENT)
- `PUT /api/patients/{id}/profile` - Mise à jour profil (PATIENT)

### Availability
- `GET /api/availability/doctor/{doctorId}` - Disponibilités d'un médecin (authenticated)
- `GET /api/availability/doctor/{doctorId}/available` - Créneaux disponibles (authenticated)
- `GET /api/availability/doctor/{doctorId}/range` - Par plage de dates (authenticated)
- `POST /api/availability/doctor/{doctorId}` - Créer un créneau (DOCTOR)
- `DELETE /api/availability/{id}/doctor/{doctorId}` - Supprimer un créneau (DOCTOR)
- `PUT /api/availability/{id}/mark-unavailable` - Marquer indisponible (DOCTOR)
- `PUT /api/availability/{id}/mark-available` - Marquer disponible (DOCTOR)

### Appointments
- `GET /api/appointments/{id}` - Détails d'un rendez-vous (authenticated)
- `GET /api/appointments/doctor/{doctorId}` - Rendez-vous du médecin (DOCTOR)
- `GET /api/appointments/patient/{patientId}` - Rendez-vous du patient (PATIENT/DOCTOR)
- `GET /api/appointments/doctor/{doctorId}/status/{status}` - Par statut (DOCTOR)
- `GET /api/appointments/patient/{patientId}/status/{status}` - Par statut (PATIENT)
- `GET /api/appointments/doctor/{doctorId}/range` - Par plage de dates (DOCTOR)
- `GET /api/appointments/patient/{patientId}/upcoming` - Rendez-vous à venir (PATIENT)
- `POST /api/appointments` - Créer un rendez-vous (PATIENT)
- `PUT /api/appointments/{id}/update-date` - Modifier la date (PATIENT/DOCTOR)
- `PUT /api/appointments/{id}/confirm` - Confirmer (DOCTOR)
- `PUT /api/appointments/{id}/cancel` - Annuler (PATIENT/DOCTOR)
- `DELETE /api/appointments/{id}` - Supprimer (PATIENT/DOCTOR)

### Notifications
- `GET /api/notifications/user/{userId}` - Toutes les notifications (PATIENT/DOCTOR)
- `GET /api/notifications/user/{userId}/unread` - Notifications non lues (PATIENT/DOCTOR)
- `GET /api/notifications/user/{userId}/unread/count` - Compteur (PATIENT/DOCTOR)
- `PUT /api/notifications/{id}/mark-read` - Marquer comme lu (PATIENT/DOCTOR)
- `PUT /api/notifications/user/{userId}/mark-all-read` - Tout marquer comme lu (PATIENT/DOCTOR)
- `DELETE /api/notifications/{id}` - Supprimer (PATIENT/DOCTOR)

## Configuration

### application.properties
```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/medicare
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update

# JWT Configuration
jwt.secret=your_secret_key
jwt.expiration=86400000

# Server Configuration
server.port=8080
```

## Démarrage

### Prérequis
- Java 17+
- MySQL 8+
- Maven 3+

### Installation
```bash
# Cloner le projet
git clone <repository-url>

# Naviguer dans le dossier
cd medicare

# Configurer la base de données
# Créer une base de données MySQL nommée 'medicare'

# Mettre à jour application.properties avec vos identifiants

# Compiler et démarrer
mvn spring-boot:run
```

### Accès à l'application
- **API** : http://localhost:8080
- **Swagger UI** : http://localhost:8080/swagger-ui.html
- **API Docs** : http://localhost:8080/v3/api-docs

## Sécurité

### Authentification JWT
Toutes les requêtes (sauf auth et recherche publique) nécessitent un token JWT dans le header :
```
Authorization: Bearer <token>
```

### Rôles et Autorisations
- **DOCTOR** : Gestion des disponibilités, confirmation des rendez-vous, accès agenda
- **PATIENT** : Prise de rendez-vous, modification de profil, consultation disponibilités

## Validation des Données

### Prévention des Conflits
- Les créneaux de disponibilité ne peuvent pas se chevaucher
- Un médecin ne peut avoir qu'un seul rendez-vous à une date donnée
- Les dates ne peuvent pas être dans le passé
- Validation de l'appartenance (seul le propriétaire peut modifier/supprimer)

## Notifications Automatiques

Les notifications sont créées automatiquement pour :
- **APPOINTMENT_CREATED** : Création d'un rendez-vous (médecin + patient)
- **APPOINTMENT_MODIFIED** : Modification d'un rendez-vous (médecin + patient)
- **APPOINTMENT_CONFIRMED** : Confirmation par le médecin (patient uniquement)
- **APPOINTMENT_CANCELLED** : Annulation (notifie l'autre partie)

## Tests avec Swagger

1. Accéder à http://localhost:8080/swagger-ui.html
2. S'inscrire via `/api/auth/register`
3. Se connecter via `/api/auth/login` pour obtenir le token
4. Cliquer sur "Authorize" et entrer : `Bearer <votre-token>`
5. Tester les différents endpoints

## Exemples de Requêtes

### 1. Inscription Patient
```json
POST /api/auth/register
{
  "userName": "Jean Dupont",
  "email": "jean.dupont@example.com",
  "password": "password123",
  "role": "PATIENT"
}
```

### 2. Inscription Médecin
```json
POST /api/auth/register
{
  "userName": "Dr. Marie Martin",
  "email": "dr.martin@example.com",
  "password": "password123",
  "role": "DOCTOR"
}
```

### 3. Créer Disponibilité
```
POST /api/availability/doctor/1?startTime=2025-01-10T09:00:00&endTime=2025-01-10T10:00:00
Authorization: Bearer <doctor-token>
```

### 4. Créer Rendez-vous
```
POST /api/appointments?doctorId=1&patientId=2&appointmentDate=2025-01-10T09:00:00
Authorization: Bearer <patient-token>
```

## Auteur
Projet MediCare - Système de gestion de rendez-vous médicaux

## Licence
Ce projet est sous licence MIT.
#   M e d i C a r e M o b i l e  
 