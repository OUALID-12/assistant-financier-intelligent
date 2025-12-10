class Transaction {
  final int? id;
  final double amount;
  final String type;
  final String category;
  final String? description;
  final String? merchantName;
  final DateTime transactionDate;
  final double? balanceAfter;

  Transaction({
    this.id,
    required this.amount,
    required this.type,
    required this.category,
    this.description,
    this.merchantName,
    required this.transactionDate,
    this.balanceAfter,
  });

  factory Transaction.fromJson(Map<String, dynamic> json) {
    return Transaction(
      id: json['id'],
      amount: json['amount'].toDouble(),
      type: json['type'],
      category: json['category'],
      description: json['description'],
      merchantName: json['merchantName'],
      transactionDate: DateTime.parse(json['transactionDate']),
      balanceAfter: json['balanceAfter']?.toDouble(),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'amount': amount,
      'type': type,
      'category': category,
      'description': description,
      'merchantName': merchantName,
    };
  }

  String get formattedAmount {
    return '${amount.toStringAsFixed(2)} MAD';
  }

  String get formattedDate {
    return '${transactionDate.day}/${transactionDate.month}/${transactionDate.year}';
  }
}
