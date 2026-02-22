import 'package:flutter/material.dart';
import 'package:medicare/screens/auth/register_account.dart';
import 'package:medicare/screens/auth/register_account_patient.dart';
import 'package:medicare/services/auth_service.dart';
import 'reset_password.dart';

class LoginScreen extends StatefulWidget {
  final String userType; // 'doctor' ou 'patient'

  const LoginScreen({Key? key, this.userType = 'doctor'}) : super(key: key);

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _formKey = GlobalKey<FormState>();
  final _emailController = TextEditingController();
  final _passwordController = TextEditingController();
  final _authService = AuthService();
  bool _obscurePassword = true;
  bool _isLoading = false;
  AutovalidateMode _autovalidateMode = AutovalidateMode.onUserInteraction;

  // ─── Regex Helpers ───────────────────────────────────────────────────────────

  /// Validates a proper email format: local@domain.tld
  static final RegExp _emailRegex = RegExp(
    r'^[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}$',
  );

  /// At least 8 chars, one uppercase, one lowercase, one digit, one special char
  static final RegExp _passwordStrong = RegExp(
    r'^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#\$&*~%^()\-_=+]).{8,}$',
  );

  // ─── Validators ──────────────────────────────────────────────────────────────

  String? _validateEmail(String? value) {
    if (value == null || value.trim().isEmpty) {
      return 'Veuillez entrer votre adresse email';
    }
    final trimmed = value.trim();
    if (!_emailRegex.hasMatch(trimmed)) {
      return 'Format d\'email invalide (ex: nom@domaine.com)';
    }
    return null;
  }

  String? _validatePassword(String? value) {
    if (value == null || value.isEmpty) {
      return 'Veuillez entrer votre mot de passe';
    }
    if (value.length < 8) {
      return 'Le mot de passe doit contenir au moins 8 caractères';
    }
    if (!value.contains(RegExp(r'[A-Z]'))) {
      return 'Ajoutez au moins une lettre majuscule';
    }
    if (!value.contains(RegExp(r'[a-z]'))) {
      return 'Ajoutez au moins une lettre minuscule';
    }
    if (!value.contains(RegExp(r'[0-9]'))) {
      return 'Ajoutez au moins un chiffre';
    }
    if (!value.contains(RegExp(r'[!@#\$&*~%^()\-_=+]'))) {
      return 'Ajoutez au moins un caractère spécial (!@#\$&*~...)';
    }
    return null;
  }

  // ─── Password Strength Indicator ─────────────────────────────────────────────

  PasswordStrength _getPasswordStrength(String value) {
    if (value.isEmpty) return PasswordStrength.empty;
    if (value.length < 6) return PasswordStrength.weak;
    if (_passwordStrong.hasMatch(value)) return PasswordStrength.strong;
    if (value.length >= 8 &&
        (value.contains(RegExp(r'[A-Z]')) ||
            value.contains(RegExp(r'[0-9]')))) {
      return PasswordStrength.medium;
    }
    return PasswordStrength.weak;
  }

  @override
  void dispose() {
    _emailController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  // ─── Build ───────────────────────────────────────────────────────────────────

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.white,
      appBar: AppBar(
        backgroundColor: Colors.transparent,
        elevation: 0,
        leading: IconButton(
          icon: const Icon(Icons.arrow_back_ios, color: Color(0xFF1A1A1A)),
          onPressed: () => Navigator.pop(context),
        ),
      ),
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.symmetric(horizontal: 24),
            child: Form(
              key: _formKey,
              autovalidateMode: _autovalidateMode,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  const SizedBox(height: 20),

                  // ── Logo ──────────────────────────────────────────────────────
                  Hero(
                    tag: 'logo',
                    child: Center(
                      child: Container(
                        padding: const EdgeInsets.all(16),
                        decoration: BoxDecoration(
                          color: const Color(0xFF6FA8DC).withOpacity(0.1),
                          shape: BoxShape.circle,
                        ),
                        child: Image.asset(
                          'assets/images/logo.png',
                          width: 80,
                          height: 80,
                        ),
                      ),
                    ),
                  ),

                  const SizedBox(height: 32),

                  // ── Titre ─────────────────────────────────────────────────────
                  Text(
                    widget.userType == 'doctor'
                        ? 'Espace Docteur'
                        : 'Espace Patient',
                    style: const TextStyle(
                      fontSize: 32,
                      fontWeight: FontWeight.bold,
                      color: Color(0xFF1A1A1A),
                    ),
                    textAlign: TextAlign.center,
                  ),

                  const SizedBox(height: 8),

                  Text(
                    'Connectez-vous à votre compte',
                    style: TextStyle(fontSize: 16, color: Colors.grey[600]),
                    textAlign: TextAlign.center,
                  ),

                  const SizedBox(height: 40),

                  // ── Champ Email ───────────────────────────────────────────────
                  TextFormField(
                    controller: _emailController,
                    keyboardType: TextInputType.emailAddress,
                    textInputAction: TextInputAction.next,
                    autocorrect: false,
                    decoration: _buildInputDecoration(
                      label: 'Email',
                      hint: 'exemple@email.com',
                      icon: Icons.email_outlined,
                    ),
                    validator: _validateEmail,
                  ),

                  const SizedBox(height: 20),

                  // ── Champ Mot de passe ────────────────────────────────────────
                  ValueListenableBuilder<TextEditingValue>(
                    valueListenable: _passwordController,
                    builder: (context, value, _) {
                      final strength = _getPasswordStrength(value.text);
                      return Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          TextFormField(
                            controller: _passwordController,
                            obscureText: _obscurePassword,
                            textInputAction: TextInputAction.done,
                            decoration: _buildInputDecoration(
                              label: 'Mot de passe',
                              hint: '••••••••',
                              icon: Icons.lock_outline,
                              suffixIcon: IconButton(
                                icon: Icon(
                                  _obscurePassword
                                      ? Icons.visibility_outlined
                                      : Icons.visibility_off_outlined,
                                ),
                                onPressed: () => setState(
                                    () => _obscurePassword = !_obscurePassword),
                              ),
                            ),
                            validator: _validatePassword,
                          ),

                          // ── Indicateur de force ───────────────────────────────
                          if (value.text.isNotEmpty) ...[
                            const SizedBox(height: 8),
                            _PasswordStrengthBar(strength: strength),
                          ],
                        ],
                      );
                    },
                  ),

                  const SizedBox(height: 12),

                  // ── Mot de passe oublié ───────────────────────────────────────
                  Align(
                    alignment: Alignment.centerRight,
                    child: TextButton(
                      onPressed: () {
                        Navigator.push(
                          context,
                          MaterialPageRoute(
                            builder: (context) => const ResetPassword(),
                          ),
                        );
                      },
                      child: const Text(
                        'Mot de passe oublié ?',
                        style: TextStyle(
                          color: Color(0xFF6FA8DC),
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ),

                  const SizedBox(height: 24),

                  // ── Bouton Connexion ──────────────────────────────────────────
                  SizedBox(
                    height: 56,
                    child: ElevatedButton(
                      onPressed: _isLoading
                          ? null
                          : () async {
                              setState(() {
                                _autovalidateMode =
                                    AutovalidateMode.onUserInteraction;
                              });
                              if (_formKey.currentState!.validate()) {
                                setState(() => _isLoading = true);
                                
                                try {
                                  final response = await _authService.login(
                                    _emailController.text.trim(),
                                    _passwordController.text,
                                  );
                                  
                                  if (mounted) {
                                    ScaffoldMessenger.of(context).showSnackBar(
                                      SnackBar(
                                        content: Text('Bienvenue ${response.name}!'),
                                        backgroundColor: Colors.green,
                                      ),
                                    );
                                    // TODO: Naviguer vers la page d'accueil
                                  }
                                } catch (e) {
                                  if (mounted) {
                                    ScaffoldMessenger.of(context).showSnackBar(
                                      SnackBar(
                                        content: Text(e.toString().replaceAll('Exception: ', '')),
                                        backgroundColor: Colors.red,
                                      ),
                                    );
                                  }
                                } finally {
                                  if (mounted) {
                                    setState(() => _isLoading = false);
                                  }
                                }
                              }
                            },
                      style: ElevatedButton.styleFrom(
                        backgroundColor: const Color(0xFF6FA8DC),
                        foregroundColor: Colors.white,
                        elevation: 2,
                        shadowColor:
                            const Color(0xFF6FA8DC).withOpacity(0.4),
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(12),
                        ),
                      ),
                      child: _isLoading
                          ? const SizedBox(
                              height: 24,
                              width: 24,
                              child: CircularProgressIndicator(
                                color: Colors.white,
                                strokeWidth: 2.5,
                              ),
                            )
                          : const Text(
                              'Se connecter',
                              style: TextStyle(
                                fontSize: 18,
                                fontWeight: FontWeight.w600,
                              ),
                            ),
                    ),
                  ),

                  const SizedBox(height: 32),

                  // ── Divider ───────────────────────────────────────────────────
                  Row(
                    children: [
                      Expanded(child: Divider(color: Colors.grey[300])),
                      Padding(
                        padding: const EdgeInsets.symmetric(horizontal: 16),
                        child: Text(
                          'OU',
                          style: TextStyle(
                            color: Colors.grey[600],
                            fontWeight: FontWeight.w500,
                          ),
                        ),
                      ),
                      Expanded(child: Divider(color: Colors.grey[300])),
                    ],
                  ),

                  const SizedBox(height: 32),

                  // ── Créer un compte ───────────────────────────────────────────
                  Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Text(
                        'Pas encore de compte ? ',
                        style: TextStyle(fontSize: 15, color: Colors.grey[700]),
                      ),
                      TextButton(
                        onPressed: () {
                          Navigator.push(
                            context,
                            MaterialPageRoute(
                              builder: (context) =>
                                  widget.userType == 'doctor'
                                      ? const RegisterAccount()
                                      : const RegisterAccountPatient(),
                            ),
                          );
                        },
                        style: TextButton.styleFrom(
                          padding: EdgeInsets.zero,
                          minimumSize: const Size(0, 0),
                          tapTargetSize: MaterialTapTargetSize.shrinkWrap,
                        ),
                        child: const Text(
                          'Créer un compte',
                          style: TextStyle(
                            fontSize: 15,
                            fontWeight: FontWeight.bold,
                            color: Color(0xFF6FA8DC),
                          ),
                        ),
                      ),
                    ],
                  ),

                  const SizedBox(height: 20),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  // ─── Input Decoration Helper ─────────────────────────────────────────────────

  InputDecoration _buildInputDecoration({
    required String label,
    required String hint,
    required IconData icon,
    Widget? suffixIcon,
  }) {
    return InputDecoration(
      labelText: label,
      hintText: hint,
      prefixIcon: Icon(icon),
      suffixIcon: suffixIcon,
      border: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: BorderSide(color: Colors.grey[300]!),
      ),
      enabledBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: BorderSide(color: Colors.grey[300]!),
      ),
      focusedBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Color(0xFF6FA8DC), width: 2),
      ),
      errorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Colors.redAccent, width: 1.5),
      ),
      focusedErrorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Colors.redAccent, width: 2),
      ),
      filled: true,
      fillColor: Colors.grey[50],
    );
  }
}

// ─── Enums & Widgets ─────────────────────────────────────────────────────────

enum PasswordStrength { empty, weak, medium, strong }

class _PasswordStrengthBar extends StatelessWidget {
  final PasswordStrength strength;

  const _PasswordStrengthBar({required this.strength});

  @override
  Widget build(BuildContext context) {
    final config = _config();
    return Row(
      children: [
        Expanded(
          child: ClipRRect(
            borderRadius: BorderRadius.circular(4),
            child: LinearProgressIndicator(
              value: config.value,
              minHeight: 5,
              backgroundColor: Colors.grey[200],
              valueColor: AlwaysStoppedAnimation<Color>(config.color),
            ),
          ),
        ),
        const SizedBox(width: 10),
        Text(
          config.label,
          style: TextStyle(
            fontSize: 12,
            color: config.color,
            fontWeight: FontWeight.w600,
          ),
        ),
      ],
    );
  }

  _StrengthConfig _config() {
    switch (strength) {
      case PasswordStrength.weak:
        return _StrengthConfig(0.33, Colors.redAccent, 'Faible');
      case PasswordStrength.medium:
        return _StrengthConfig(0.66, Colors.orange, 'Moyen');
      case PasswordStrength.strong:
        return _StrengthConfig(1.0, Colors.green, 'Fort');
      default:
        return _StrengthConfig(0, Colors.transparent, '');
    }
  }
}

class _StrengthConfig {
  final double value;
  final Color color;
  final String label;
  const _StrengthConfig(this.value, this.color, this.label);
}