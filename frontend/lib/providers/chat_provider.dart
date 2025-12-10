import 'package:flutter/material.dart';
import 'package:dio/dio.dart';
import '../models/chat_message.dart';
import '../services/api_service.dart';
import '../services/voice_service.dart';
import '../utils/constants.dart';

class ChatProvider with ChangeNotifier {
  final ApiService _apiService = ApiService();
  final VoiceService _voiceService = VoiceService();

  final List<ChatMessage> _messages = [];
  bool _isLoading = false;
  bool _isListening = false;
  String _currentLanguage = 'FRENCH';

  List<ChatMessage> get messages => _messages;
  bool get isLoading => _isLoading;
  bool get isListening => _isListening;
  String get currentLanguage => _currentLanguage;

  void setLanguage(String language) {
    _currentLanguage = language;
    _voiceService.setLanguage(language);
    notifyListeners();
  }

  Future<void> sendMessage(String message, {bool isVoice = false}) async {
    // Add user message
    _messages.add(ChatMessage.userMessage(message));
    _isLoading = true;
    notifyListeners();

    try {
      final response = await _apiService.post(
        AppConstants.chatEndpoint,
        data: {
          'message': message,
          'language': _currentLanguage,
          'isVoice': isVoice,
        },
      );

      if (response.statusCode == 200) {
        final assistantMessage = ChatMessage.fromResponse(response.data);
        _messages.add(assistantMessage);

        // Speak response if voice mode
        if (isVoice) {
          await _voiceService.speak(
            assistantMessage.message,
            language: _currentLanguage,
          );
        }
      }
    } on DioException catch (e) {
      _messages.add(ChatMessage(
        message: 'Error: ${e.message}',
        isUser: false,
        timestamp: DateTime.now(),
      ));
    }

    _isLoading = false;
    notifyListeners();
  }

  Future<void> startListening() async {
    _isListening = true;
    notifyListeners();

    await _voiceService.listen(
      language: _currentLanguage,
      onResult: (text) async {
        _isListening = false;
        notifyListeners();
        await sendMessage(text, isVoice: true);
      },
      onError: (error) {
        _isListening = false;
        notifyListeners();
      },
    );
  }

  Future<void> stopListening() async {
    await _voiceService.stopListening();
    _isListening = false;
    notifyListeners();
  }

  void clearMessages() {
    _messages.clear();
    notifyListeners();
  }

  Future<void> loadConversationHistory(int userId) async {
    try {
      final response = await _apiService.get(
        '/assistant/history/$userId',
      );

      if (response.statusCode == 200) {
        // Parse and add historical messages
        // Implementation depends on API response structure
      }
    } catch (e) {
      debugPrint('Error loading history: $e');
    }
  }
}
