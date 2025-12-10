class ChatMessage {
  final String message;
  final bool isUser;
  final DateTime timestamp;
  final String? intent;
  final double? confidence;

  ChatMessage({
    required this.message,
    required this.is User,
    required this.timestamp,
    this.intent,
    this.confidence,
  });

  factory ChatMessage.fromResponse(Map<String, dynamic> json) {
    return ChatMessage(
      message: json['response'],
      isUser: false,
      timestamp: DateTime.parse(json['timestamp']),
      intent: json['intentDetected'],
      confidence: json['confidence']?.toDouble(),
    );
  }

  factory ChatMessage.userMessage(String message) {
    return ChatMessage(
      message: message,
      isUser: true,
      timestamp: DateTime.now(),
    );
  }
}
