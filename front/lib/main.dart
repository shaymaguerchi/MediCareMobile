import 'package:flutter/material.dart';
import 'package:medicare/screens/auth/login.dart';
import 'package:medicare/screens/auth/reset_password.dart';
import 'package:medicare/screens/auth/new_password.dart';
import 'package:medicare/screens/splash/splash_screen.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'MediCare',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(
          seedColor: const Color(0xFF6FA8DC),
        ),
        useMaterial3: true,
      ),
      home: const SplashScreen(),
      routes: {
        '/login': (context) => const LoginScreen(),
        '/reset-password': (context) => const ResetPassword(),
        '/new-password': (context) => const NewPassword(),
      },
    );
  }
}

