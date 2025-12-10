import 'package:flutter_tts/flutter_tts.dart';
import 'package:speech_to_text/speech_to_text.dart';
import 'package:permission_handler/permission_handler.dart';

class VoiceService {
  static final VoiceService _instance = VoiceService._internal();
  factory VoiceService() => _instance;
  VoiceService._internal();

  late SpeechToText _speechToText;
  late FlutterTts _flutterTts;
  bool _isInitialized = false;

  Future<void> initialize() async {
    if (_isInitialized) return;

    _speechToText = SpeechToText();
    _flutterTts = FlutterTts();

    // Request microphone permission
    await Permission.microphone.request();

    // Initialize speech recognition
    await _speechToText.initialize();

    // Configure TTS
    await _flutterTts.setLanguage('fr-FR'); // Default French
    await _flutterTts.setSpeechRate(0.5);
    await _flutterTts.setVolume(1.0);
    await _flutterTts.setPitch(1.0);

    _isInitialized = true;
  }

  Future<void> setLanguage(String language) async {
    String locale;
    switch (language) {
      case 'ENGLISH':
        locale = 'en-US';
        break;
      case 'FRENCH':
        locale = 'fr-FR';
        break;
      case 'ARABIC':
      case 'MOROCCAN_DARIJA':
        locale = 'ar-SA';
        break;
      default:
        locale = 'fr-FR';
    }
    await _flutterTts.setLanguage(locale);
  }

  Future<String?> listen({
    required String language,
    required Function(String) onResult,
    Function(String)? onError,
  }) async {
    if (!_isInitialized) await initialize();

    if (!await _speechToText.hasPermission) {
      onError?.call('Microphone permission not granted');
      return null;
    }

    // Determine locale for speech recognition
    String locale = _getLocaleForSpeech(language);

    await _speechToText.listen(
      onResult: (result) {
        if (result.finalResult) {
          onResult(result.recognizedWords);
        }
      },
      localeId: locale,
    );

    return null;
  }

  Future<void> stopListening() async {
    await _speechToText.stop();
  }

  Future<void> speak(String text, {String language = 'FRENCH'}) async {
    if (!_isInitialized) await initialize();

    await setLanguage(language);
    await _flutterTts.speak(text);
  }

  Future<void> stop() async {
    await _flutterTts.stop();
  }

  bool get isListening => _speechToText.isListening;

  String _getLocaleForSpeech(String language) {
    switch (language) {
      case 'ENGLISH':
        return 'en_US';
      case 'FRENCH':
        return 'fr_FR';
      case 'ARABIC':
      case 'MOROCCAN_DARIJA':
        return 'ar_SA';
      default:
        return 'fr_FR';
    }
  }

  Future<List<dynamic>> getAvailableLanguages() async {
    return await _flutterTts.getLanguages;
  }

  Future<void> dispose() async {
    await _speechToText.stop();
    await _flutterTts.stop();
  }
}
