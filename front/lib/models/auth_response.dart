class AuthResponse {
  final String token;
  final String userType;
  final String email;
  final String name;
  final String? message;

  AuthResponse({
    required this.token,
    required this.userType,
    required this.email,
    required this.name,
    this.message,
  });

  factory AuthResponse.fromJson(Map<String, dynamic> json) {
    return AuthResponse(
      token: json['token'] ?? '',
      userType: json['userType'] ?? '',
      email: json['email'] ?? '',
      name: json['name'] ?? '',
      message: json['message'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'token': token,
      'userType': userType,
      'email': email,
      'name': name,
      'message': message,
    };
  }
}

class ErrorResponse {
  final String message;

  ErrorResponse({required this.message});

  factory ErrorResponse.fromJson(Map<String, dynamic> json) {
    return ErrorResponse(
      message: json['message'] ?? 'Une erreur est survenue',
    );
  }
}
