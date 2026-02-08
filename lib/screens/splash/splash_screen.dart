import 'package:flutter/material.dart';

class SplashScreen extends StatefulWidget {
  const SplashScreen({Key? key}) : super(key: key);

  @override
  State<SplashScreen> createState() => _SplashScreenState();
}

class _SplashScreenState extends State<SplashScreen> {
  @override
  void initState() {
    super.initState();
    // Navigation automatique après 3 secondes
    Future.delayed(const Duration(seconds: 3), () {
      if (mounted) {
        _goToLogin();
      }
    });
  }

  void _goToLogin() {
    Navigator.pushReplacementNamed(context, '/login');
  }

  Widget _iconButton(IconData icon) {
    return MouseRegion(
      cursor: SystemMouseCursors.click, //  curseur main
      child: GestureDetector(
        onTap: _goToLogin,
        child: Icon(
          icon,
          size: 32,
          color: const Color(0xFF2A7FFF),
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.white,
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            // Logo avec gestion d'erreur
            Image.asset(
              'assets/images/logo.png',
              width: 120,
              height: 120,
              errorBuilder: (context, error, stackTrace) {
                return Container(
                  width: 120,
                  height: 120,
                  color: Colors.grey[300],
                  child: const Icon(Icons.medical_services, size: 60, color: Colors.blue),
                );
              },
            ),

            const SizedBox(height: 24),

            // Titre
            const Text(
              'Bienvenue à MediCare',
              style: TextStyle(
                fontSize: 24,
                fontWeight: FontWeight.w600,
                color: Color(0xFF2A7FFF),
              ),
            ),

            const SizedBox(height: 8),

            // Slogan
            const Text(
              'Réserver. Gérer. Prendre soin',
              style: TextStyle(
                fontSize: 14,
                color: Color(0xFF6B7280),
              ),
            ),

            const SizedBox(height: 40),

            // Icônes cliquables
            Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                _iconButton(Icons.medical_services_outlined),
                const SizedBox(width: 24),
                _iconButton(Icons.person_outline),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
