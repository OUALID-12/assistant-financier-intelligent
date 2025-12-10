class User {
  final int id;
  final String username;
  final String email;
  final String? fullName;
  final String? phoneNumber;
  final String role;
  final String preferredLanguage;
  final double? monthlyIncome;
  final double? savingsGoal;

  User({
    required this.id,
    required this.username,
    required this.email,
    this.fullName,
    this.phoneNumber,
    required this.role,
    required this.preferredLanguage,
    this.monthlyIncome,
    this.savingsGoal,
  });

  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      id: json['id'] ?? json['userId'],
      username: json['username'],
      email: json['email'],
      fullName: json['fullName'],
      phoneNumber: json['phoneNumber'],
      role: json['role'],
      preferredLanguage: json['preferredLanguage'],
      monthlyIncome: json['monthlyIncome']?.toDouble(),
      savingsGoal: json['savingsGoal']?.toDouble(),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'username': username,
      'email': email,
      'fullName': fullName,
      'phoneNumber': phoneNumber,
      'role': role,
      'preferredLanguage': preferredLanguage,
      'monthlyIncome': monthlyIncome,
      'savingsGoal': savingsGoal,
    };
  }
}
