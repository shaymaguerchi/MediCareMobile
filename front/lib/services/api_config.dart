class ApiConfig {
  // Changez cette URL selon votre configuration backend
  static const String baseUrl = 'http://localhost:8082/api';
  
  // Endpoints
  static const String loginEndpoint = '/auth/login';
  static const String registerDoctorEndpoint = '/auth/register/doctor';
  static const String registerPatientEndpoint = '/auth/register/patient';
  static const String forgotPasswordEndpoint = '/auth/forgot-password';
  static const String resetPasswordEndpoint = '/auth/reset-password';
  
  // Headers
  static Map<String, String> get headers => {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
  };
  
  static Map<String, String> getAuthHeaders(String token) => {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
    'Authorization': 'Bearer $token',
  };
}
