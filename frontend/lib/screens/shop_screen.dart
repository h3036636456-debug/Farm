import 'package:flutter/material.dart';
import '../models/models.dart';
import '../services/api_service.dart';

class ShopScreen extends StatefulWidget {
  const ShopScreen({Key? key}) : super(key: key);

  @override
  State<ShopScreen> createState() => _ShopScreenState();
}

class _ShopScreenState extends State<ShopScreen> {
  final _api = ApiService();
  List<SeedInfo> _seeds = [];
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _loadSeeds();
  }

  Future<void> _loadSeeds() async {
    setState(() => _loading = true);
    try {
      _seeds = await _api.getSeeds();
    } on ApiException catch (e) {
      _showMsg(e.message);
    } catch (e) {
      _showMsg('加载失败');
    }
    if (mounted) setState(() => _loading = false);
  }

  void _showMsg(String msg) {
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(msg)));
  }

  Color _typeColor(String type) {
    switch (type) {
      case 'high_exp':
        return Colors.blue;
      case 'high_coins':
        return Colors.amber.shade700;
      default:
        return Colors.green;
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('种子商店')),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : RefreshIndicator(
              onRefresh: _loadSeeds,
              child: ListView.builder(
                padding: const EdgeInsets.all(12),
                itemCount: _seeds.length,
                itemBuilder: (_, i) {
                  final s = _seeds[i];
                  return Card(
                    margin: const EdgeInsets.only(bottom: 8),
                    child: Padding(
                      padding: const EdgeInsets.all(12),
                      child: Row(
                        children: [
                          CircleAvatar(
                            backgroundColor: _typeColor(s.cropType),
                            radius: 24,
                            child: Text(s.name.substring(0, 1),
                                style: const TextStyle(color: Colors.white, fontSize: 18)),
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Row(
                                  children: [
                                    Text(s.name, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                                    const SizedBox(width: 8),
                                    Container(
                                      padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
                                      decoration: BoxDecoration(
                                        color: _typeColor(s.cropType).withOpacity(0.15),
                                        borderRadius: BorderRadius.circular(4),
                                      ),
                                      child: Text(s.cropTypeDisplay,
                                          style: TextStyle(fontSize: 11, color: _typeColor(s.cropType))),
                                    ),
                                  ],
                                ),
                                const SizedBox(height: 4),
                                Text(
                                  'Lv.${s.levelRequired} · ${s.matureTimeDisplay}',
                                  style: TextStyle(fontSize: 13, color: Colors.grey.shade600),
                                ),
                                const SizedBox(height: 4),
                                Row(
                                  children: [
                                    _chip('💰 ${s.seedCost}', Colors.red.shade50),
                                    const SizedBox(width: 6),
                                    _chip('📈 ${s.harvestCoins}', Colors.green.shade50),
                                    const SizedBox(width: 6),
                                    _chip('⭐ ${s.harvestExp}', Colors.blue.shade50),
                                  ],
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                    ),
                  );
                },
              ),
            ),
    );
  }

  Widget _chip(String label, Color bg) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
      decoration: BoxDecoration(color: bg, borderRadius: BorderRadius.circular(4)),
      child: Text(label, style: const TextStyle(fontSize: 11)),
    );
  }
}
