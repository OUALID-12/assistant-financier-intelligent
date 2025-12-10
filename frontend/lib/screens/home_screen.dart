import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../providers/auth_provider.dart';
import '../providers/transaction_provider.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  int _selectedIndex = 0;

  @override
  void initState() {
    super.initState();
    _loadData();
  }

  Future<void> _loadData() async {
    final transactionProvider = Provider.of<TransactionProvider>(context, listen: false);
    await transactionProvider.loadTransactions();
    await transactionProvider.loadStatistics();
  }

  @override
  Widget build(BuildContext context) {
    final authProvider = Provider.of<AuthProvider>(context);
    
    return Scaffold(
      appBar: AppBar(
        title: const Text('Assistant Financier'),
        actions: [
          IconButton(
            icon: const Icon(Icons.logout),
            onPressed: () async {
              await authProvider.logout();
              if (context.mounted) {
                Navigator.pushReplacementNamed(context, '/login');
              }
            },
          ),
        ],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Welcome Card
            _buildWelcomeCard(context, authProvider),
            const SizedBox(height: 24),

            // Statistics Cards
            Consumer<TransactionProvider>(
              builder: (context, provider, child) {
                return Column(
                  children: [
                    Row(
                      children: [
                        Expanded(child: _buildStatCard(
                          'Solde',
                          provider.currentBalance,
                          Icons.account_balance_wallet,
                          Colors.blue,
                        )),
                        const SizedBox(width: 16),
                        Expanded(child: _buildStatCard(
                          'Revenus',
                          provider.totalIncome,
                          Icons.arrow_downward,
                          Colors.green,
                        )),
                      ],
                    ),
                    const SizedBox(height: 16),
                    Row(
                      children: [
                        Expanded(child: _buildStatCard(
                          'Dépenses',
                          provider.totalExpenses,
                          Icons.arrow_upward,
                          Colors.red,
                        )),
                        const SizedBox(width: 16),
                        Expanded(child: _buildStatCard(
                          'Épargne',
                          provider.totalSavings,
                          Icons.savings,
                          Colors.orange,
                        )),
                      ],
                    ),
                  ],
                );
              },
            ),

            const SizedBox(height: 24),

            // Quick Actions
            Text(
              'Actions rapides',
              style: Theme.of(context).textTheme.titleLarge?.copyWith(
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 16),
            GridView.count(
              shrinkWrap: true,
              physics: const NeverScrollableScrollPhysics(),
              crossAxisCount: 2,
              mainAxisSpacing: 16,
              crossAxisSpacing: 16,
              children: [
                _buildActionCard(
                  context,
                  'Assistant IA',
                  Icons.chat,
                  Colors.purple,
                  () => Navigator.pushNamed(context, '/chat'),
                ),
                _buildActionCard(
                  context,
                  'Transactions',
                  Icons.receipt_long,
                  Colors.blue,
                  () => Navigator.pushNamed(context, '/transactions'),
                ),
                _buildActionCard(
                  context,
                  'Prêts',
                  Icons.request_quote,
                  Colors.green,
                  () => Navigator.pushNamed(context, '/loans'),
                ),
                _buildActionCard(
                  context,
                  'Profil',
                  Icons.person,
                  Colors.orange,
                  () => Navigator.pushNamed(context, '/profile'),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildWelcomeCard(BuildContext context, AuthProvider auth) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Row(
          children: [
            CircleAvatar(
              radius: 30,
              child: Text(
                (auth.currentUser?.fullName?.substring(0, 1) ?? 
                 auth.currentUser?.username.substring(0, 1) ?? 
                 'U').toUpperCase(),
                style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold),
              ),
            ),
            const SizedBox(width: 16),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Bienvenue !',
                    style: Theme.of(context).textTheme.titleMedium,
                  ),
                  Text(
                    auth.currentUser?.fullName ?? auth.currentUser?.username ?? '',
                    style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildStatCard(String title, double value, IconData icon, Color color) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(icon, color: color, size: 32),
            const SizedBox(height: 8),
            Text(
              title,
              style: const TextStyle(color: Colors.grey),
            ),
            const SizedBox(height: 4),
            Text(
              '${value.toStringAsFixed(2)} MAD',
              style: const TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.bold,
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildActionCard(
    BuildContext context,
    String title,
    IconData icon,
    Color color,
    VoidCallback onTap,
  ) {
    return Card(
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(16),
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(icon, size: 48, color: color),
              const SizedBox(height: 8),
              Text(
                title,
                style: const TextStyle(
                  fontSize: 16,
                  fontWeight: FontWeight.bold,
                ),
                textAlign: TextAlign.center,
              ),
            ],
          ),
        ),
      ),
    );
  }
}
