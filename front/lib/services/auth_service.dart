import 'dart:convert';
import 'package:http/http.dart' as http;
import 'package:shared_preferences/shared_preferences.dart';
import '../models/auth_response.dart';
import 'api_config.dart';

class AuthService {
  // Singleton pattern
  static final AuthService _instance = AuthService._internal();
  factory AuthService() => _instance;
  AuthService._internal();

  // Login
  Future<AuthResponse> login(String email, String password) async {
    try {
      final response = await http.post(
        Uri.parse('${ApiConfig.baseUrl}${ApiConfig.loginEndpoint}'),
        headers: ApiConfig.headers,
        body: jsonEncode({
          'email': email,
          'password': password,
        }),
      );

      if (response.statusCode == 200) {
        final authResponse = AuthResponse.fromJson(jsonDecode(response.body));
        await _saveToken(authResponse.token);
        await _saveUserInfo(authResponse);
        return authResponse;
      } else {
        final error = ErrorResponse.fromJson(jsonDecode(response.body));
        throw Exception(error.message);
      }
    } catch (e) {
      throw Exception('Erreur de connexion: ${e.toString()}');
    }
  }

  // Register Doctor
  Future<AuthResponse> registerDoctor({
    required String name,
    required String email,
    required String specialty,
    required String phone,
    required String address,
    required String password,
    required String confirmPassword,
  }) async {
    try {
      final requestBody = {
        'userName': name,
        'email': email,
        'specialty': specialty,
        'phone': phone,
        'address': address,
        'password': password,
        'confirmPassword': confirmPassword,
      };
      
      print('🔵 Register Doctor Request: $requestBody');
      
      final response = await http.post(
        Uri.parse('${ApiConfig.baseUrl}${ApiConfig.registerDoctorEndpoint}'),
        headers: ApiConfig.headers,
        body: jsonEncode(requestBody),
      );

      print('🔵 Register Doctor Response Status: ${response.statusCode}');
      print('🔵 Register Doctor Response Body: ${response.body}');

      if (response.statusCode == 201 || response.statusCode == 200) {
        final authResponse = AuthResponse.fromJson(jsonDecode(response.body));
        await _saveToken(authResponse.token);
        await _saveUserInfo(authResponse);
        return authResponse;
      } else {
        final error = ErrorResponse.fromJson(jsonDecode(response.body));
        throw Exception(error.message);
      }
    } catch (e) {
      print('🔴 Register Doctor Error: $e');
      throw Exception('Erreur d\'inscription: ${e.toString()}');
    }
  }

  // Register Patient
  Future<AuthResponse> registerPatient({
    required String userName,
    required String email,
    required String phone,
    required String address,
    required String dateOfBirth,
    required String gender,
    required String password,
    required String confirmPassword,
  }) async {
    try {
      final response = await http.post(
        Uri.parse('${ApiConfig.baseUrl}${ApiConfig.registerPatientEndpoint}'),
        headers: ApiConfig.headers,
        body: jsonEncode({
          'userName': userName,
          'email': email,
          'phone': phone,
          'address': address,
          'dateOfBirth': dateOfBirth,
          'gender': gender,
          'password': password,
          'confirmPassword': confirmPassword,
        }),
      );

      if (response.statusCode == 201 || response.statusCode == 200) {
        final authResponse = AuthResponse.fromJson(jsonDecode(response.body));
        await _saveToken(authResponse.token);
        await _saveUserInfo(authResponse);
        return authResponse;
      } else {
        final error = ErrorResponse.fromJson(jsonDecode(response.body));
        throw Exception(error.message);
      }
    } catch (e) {
      throw Exception('Erreur d\'inscription: ${e.toString()}');
    }
  }

  // Send Reset Code (Forgot Password)
  Future<String> sendResetCode({required String email}) async {
    try {
      String normalizedEmail = email.trim().toLowerCase();
      print('🔵 Sending reset code to: $normalizedEmail');
      
      final response = await http.post(
        Uri.parse('${ApiConfig.baseUrl}${ApiConfig.forgotPasswordEndpoint}'),
        headers: ApiConfig.headers,
        body: jsonEncode({'email': normalizedEmail}),
      );

      print('🔵 Send Reset Code Response Status: ${response.statusCode}');
      print('🔵 Send Reset Code Response Body: ${response.body}');

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return data['message'] ?? 'Code envoyé avec succès';
      } else {
        final error = ErrorResponse.fromJson(jsonDecode(response.body));
        throw Exception(error.message);
      }
    } catch (e) {
      print('🔴 Send Reset Code Error: $e');
      throw Exception('Erreur d\'envoi du code: ${e.toString()}');
    }
  }

  // Reset Password with Reset Code
  Future<String> resetPassword({
    required String resetCode,
    required String newPassword,
    required String confirmPassword,
  }) async {
    try {
      print('🔵 Resetting password with code: $resetCode');
      
      final response = await http.post(
        Uri.parse('${ApiConfig.baseUrl}${ApiConfig.resetPasswordEndpoint}'),
        headers: ApiConfig.headers,
        body: jsonEncode({
          'resetCode': resetCode,
          'newPassword': newPassword,
          'confirmNewPassword': confirmPassword,
        }),
      );

      print('🔵 Reset Password Response Status: ${response.statusCode}');
      print('🔵 Reset Password Response Body: ${response.body}');

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        return data['message'] ?? 'Mot de passe réinitialisé avec succès';
      } else {
        final error = ErrorResponse.fromJson(jsonDecode(response.body));
        throw Exception(error.message);
      }
    } catch (e) {
      print('🔴 Reset Password Error: $e');
      throw Exception('Erreur de réinitialisation: ${e.toString()}');
    }
  }

  // Save token
  Future<void> _saveToken(String token) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString('auth_token', token);
  }

  // Save user info
  Future<void> _saveUserInfo(AuthResponse authResponse) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString('user_type', authResponse.userType);
    await prefs.setString('user_email', authResponse.email);
    await prefs.setString('user_name', authResponse.name);
  }

  // Get token
  Future<String?> getToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString('auth_token');
  }

  // Get user type
  Future<String?> getUserType() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString('user_type');
  }

  // Check if user is logged in
  Future<bool> isLoggedIn() async {
    final token = await getToken();
    return token != null && token.isNotEmpty;
  }

  // Logout
  Future<void> logout() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.clear();
  }
}
