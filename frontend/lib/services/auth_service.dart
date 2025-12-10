import 'package:dio/dio.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/user.dart';
import '../utils/constants.dart';
import 'api_service.dart';

class AuthService {
  final ApiService _apiService = ApiService();

  Future<User?> login(String username, String password) async {
    try {
      final response = await _apiService.post(
        AppConstants.loginEndpoint,
        data: {
          'username': username,
          'password': password,
        },
      );

      if (response.statusCode == 200) {
        final data = response.data;
        await _saveAuthData(data);
        return User.fromJson(data);
      }
    } on DioException catch (e) {
      throw _handleError(e);
    }
    return null;
  }

  Future<User?> register({
    required String username,
    required String email,
    required String password,
    String? fullName,
    String? phoneNumber,
    String preferredLanguage = 'FRENCH',
  }) async {
    try {
      final response = await _apiService.post(
        AppConstants.registerEndpoint,
        data: {
          'username': username,
          'email': email,
          'password': password,
          'fullName': fullName,
          'phoneNumber': phoneNumber,
          'preferredLanguage': preferredLanguage,
        },
      );

      if (response.statusCode == 200) {
        final data = response.data;
        await _saveAuthData(data);
        return User.fromJson(data);
      }
    } on DioException catch (e) {
      throw _handleError(e);
    }
    return null;
  }

  Future<void> _saveAuthData(Map<String, dynamic> data) async {
    final prefs = await SharedPreferences.getInstance();
    await _apiService.saveToken(data['token']);
    await prefs.setString(AppConstants.refreshTokenKey, data['refreshToken']);
    await prefs.setInt(AppConstants.userIdKey, data['userId']);
    await prefs.setString(AppConstants.usernameKey, data['username']);
    await prefs.setString(AppConstants.languageKey, data['preferredLanguage']);
  }

  Future<void> logout() async {
    await _apiService.clearToken();
    final prefs = await SharedPreferences.getInstance();
    await prefs.clear();
  }

  Future<bool> isLoggedIn() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(AppConstants.tokenKey) != null;
  }

  Future<int?> getCurrentUserId() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getInt(AppConstants.userIdKey);
  }

  Future<String?> getCurrentLanguage() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(AppConstants.languageKey) ?? 'FRENCH';
  }

  String _handleError(DioException e) {
    if (e.response != null) {
      final message = e.response?.data['message'] ?? 'An error occurred';
      return message;
    } else {
      return 'Network error. Please check your connection.';
    }
  }
}
