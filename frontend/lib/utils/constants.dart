class AppConstants {
  // API Configuration
  static const String apiBaseUrl = 'http://localhost:8080/api';
  
  // Endpoints
  static const String loginEndpoint = '/auth/login';
  static const String registerEndpoint = '/auth/register';
  static const String refreshEndpoint = '/auth/refresh';
  static const String chatEndpoint = '/assistant/chat';
  static const String transactionsEndpoint = '/transactions';
  static const String loansEndpoint = '/loans';
  
  // Storage Keys
  static const String tokenKey = 'auth_token';
  static const String refreshTokenKey = 'refresh_token';
  static const String userIdKey = 'user_id';
  static const String usernameKey = 'username';
  static const String languageKey = 'preferred_language';
  
  // Languages
  static const List<String> supportedLanguages = [
    'ENGLISH',
    'FRENCH',
    'ARABIC',
    'MOROCCAN_DARIJA',
  ];
  
  static const Map<String, String> languageNames = {
    'ENGLISH': 'English',
    'FRENCH': 'Français',
    'ARABIC': 'العربية',
    'MOROCCAN_DARIJA': 'الدارجة المغربية',
  };
  
  // App Theme
  static const String appName = 'Assistant Financier';
  static const String appVersion = '1.0.0';
}
