import 'package:flutter/material.dart';
import 'package:medicare/screens/auth/login.dart';
import 'package:medicare/screens/splash/splash_screen.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'MediCare',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
        useMaterial3: true,
      ),
      // Route initiale vers SplashScreen
      initialRoute: '/',
      // Routes nommées
      routes: {
        '/': (context) => const SplashScreen(),
        '/login':(context) => const LoginScreen(),


      },
    );
  }
}

