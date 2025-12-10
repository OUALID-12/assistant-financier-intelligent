import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../providers/transaction_provider.dart';
import '../models/transaction.dart';

class TransactionsScreen extends StatefulWidget {
  const TransactionsScreen({super.key});

  @override
  State<TransactionsScreen> createState() => _TransactionsScreenState();
}

class _TransactionsScreenState extends State<TransactionsScreen> {
  @override
  void initState() {
    super.initState();
    Provider.of<TransactionProvider>(context, listen: false).loadTransactions();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Transactions')),
      body: Consumer<TransactionProvider>(
        builder: (context, provider, child) {
          if (provider.isLoading) {
            return const Center(child: CircularProgressIndicator());
          }

          if (provider.transactions.isEmpty) {
            return const Center(
              child: Text('Aucune transaction'),
            );
          }

          return ListView.builder(
            itemCount: provider.transactions.length,
            itemBuilder: (context, index) {
              final transaction = provider.transactions[index];
              return _buildTransactionTile(transaction);
            },
          );
        },
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () => _showAddTransactionDialog(context),
        child: const Icon(Icons.add),
      ),
    );
  }

  Widget _buildTransactionTile(Transaction transaction) {
    IconData icon;
    Color color;

    switch (transaction.type) {
      case 'INCOME':
        icon = Icons.arrow_downward;
        color = Colors.green;
        break;
      case 'EXPENSE':
        icon = Icons.arrow_upward;
        color = Colors.red;
        break;
      case 'SAVINGS':
        icon = Icons.savings;
        color = Colors.blue;
        break;
      default:
        icon = Icons.attach_money;
        color = Colors.grey;
    }

    return ListTile(
      leading: CircleAvatar(
        backgroundColor: color.withOpacity(0.2),
        child: Icon(icon, color: color),
      ),
      title: Text(transaction.category),
      subtitle: Text(transaction.description ?? transaction.formattedDate),
      trailing: Text(
        transaction.formattedAmount,
        style: TextStyle(
          color: color,
          fontWeight: FontWeight.bold,
        ),
      ),
    );
  }

  void _showAddTransactionDialog(BuildContext context) {
    final amountController = TextEditingController();
    final descriptionController = TextEditingController();
    String selectedType = 'EXPENSE';
    String selectedCategory = 'FOOD';

    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Nouvelle transaction'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: amountController,
              decoration: const InputDecoration(labelText: 'Montant'),
              keyboardType: TextInputType.number,
            ),
            TextField(
              controller: descriptionController,
              decoration: const InputDecoration(labelText: 'Description'),
            ),
          ],
        ),
        actions: [
          TextButton(
            on Pressed: () => Navigator.pop(context),
            child: const Text('Annuler'),
          ),
          ElevatedButton(
            onPressed: () async {
              final transaction = Transaction(
                amount: double.parse(amountController.text),
                type: selectedType,
                category: selectedCategory,
                description: descriptionController.text,
                transactionDate: DateTime.now(),
              );

              final provider = Provider.of<TransactionProvider>(context, listen: false);
              await provider.createTransaction(transaction);
              if (context.mounted) Navigator.pop(context);
            },
            child: const Text('Ajouter'),
          ),
        ],
      ),
    );
  }
}
