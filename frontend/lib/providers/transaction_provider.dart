import 'package:flutter/material.dart';
import 'package:dio/dio.dart';
import '../models/transaction.dart';
import '../services/api_service.dart';
import '../utils/constants.dart';

class TransactionProvider with ChangeNotifier {
  final ApiService _apiService = ApiService();

  List<Transaction> _transactions = [];
  Map<String, dynamic>? _statistics;
  bool _isLoading = false;
  String? _errorMessage;

  List<Transaction> get transactions => _transactions;
  Map<String, dynamic>? get statistics => _statistics;
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;

  Future<void> loadTransactions() async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final response = await _apiService.get(AppConstants.transactionsEndpoint);

      if (response.statusCode == 200) {
        _transactions = (response.data as List)
            .map((json) => Transaction.fromJson(json))
            .toList();
      }
    } on DioException catch (e) {
      _errorMessage = e.message;
    }

    _isLoading = false;
    notifyListeners();
  }

  Future<void> loadStatistics() async {
    try {
      final response = await _apiService.get('${AppConstants.transactionsEndpoint}/stats');

      if (response.statusCode == 200) {
        _statistics = response.data;
        notifyListeners();
      }
    } on DioException catch (e) {
      _errorMessage = e.message;
    }
  }

  Future<bool> createTransaction(Transaction transaction) async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final response = await _apiService.post(
        AppConstants.transactionsEndpoint,
        data: transaction.toJson(),
      );

      if (response.statusCode == 200) {
        await loadTransactions();
        await loadStatistics();
        _isLoading = false;
        notifyListeners();
        return true;
      }
    } on DioException catch (e) {
      _errorMessage = e.message;
    }

    _isLoading = false;
    notifyListeners();
    return false;
  }

  Future<bool> deleteTransaction(int id) async {
    try {
      final response = await _apiService.delete(
        '${AppConstants.transactionsEndpoint}/$id',
      );

      if (response.statusCode == 204 || response.statusCode == 200) {
        await loadTransactions();
        await loadStatistics();
        return true;
      }
    } on DioException catch (e) {
      _errorMessage = e.message;
    }

    return false;
  }

  double get totalIncome {
    return _statistics?['totalIncome']?.toDouble() ?? 0.0;
  }

  double get totalExpenses {
    return _statistics?['totalExpenses']?.toDouble() ?? 0.0;
  }

  double get currentBalance {
    return _statistics?['currentBalance']?.toDouble() ?? 0.0;
  }

  double get totalSavings {
    return _statistics?['totalSavings']?.toDouble() ?? 0.0;
  }
}
