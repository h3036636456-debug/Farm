import 'package:flutter/material.dart';
import '../models/models.dart';
import '../services/api_service.dart';
import '../widgets/plot_tile.dart';

class FriendFarmScreen extends StatefulWidget {
  final int friendId;
  final String friendPhone;

  const FriendFarmScreen({Key? key, required this.friendId, required this.friendPhone}) : super(key: key);

  @override
  State<FriendFarmScreen> createState() => _FriendFarmScreenState();
}

class _FriendFarmScreenState extends State<FriendFarmScreen> {
  final _api = ApiService();
  List<PlotInfo> _plots = [];
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _loadFarm();
  }

  Future<void> _loadFarm() async {
    setState(() => _loading = true);
    try {
      _plots = await _api.viewFriendFarm(widget.friendId);
    } on ApiException catch (e) {
      _showMsg(e.message);
    } catch (e) {
      _showMsg('加载失败');
    }
    if (mounted) setState(() => _loading = false);
  }

  void _showMsg(String msg, {bool success = false}) {
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(msg), backgroundColor: success ? Colors.green : null),
    );
  }

  Future<void> _onPlotTap(PlotInfo plot) async {
    if (plot.status != 'mature') {
      _showMsg('只能偷成熟的作物');
      return;
    }

    final confirm = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('偷菜'),
        content: Text('要偷 ${plot.cropName} 吗？'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: const Text('算了')),
          FilledButton(onPressed: () => Navigator.pop(ctx, true), child: const Text('偷！')),
        ],
      ),
    );

    if (confirm == true) {
      try {
        final result = await _api.steal(widget.friendId, plot.plotIndex);
        _showMsg('偷到 ${result['cropName']}，获得 ${result['amountStolen']} 金币！', success: true);
        _loadFarm();
      } on ApiException catch (e) {
        _showMsg(e.message);
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text('${widget.friendPhone} 的农场'),
        actions: [
          IconButton(icon: const Icon(Icons.refresh), onPressed: _loadFarm),
        ],
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : RefreshIndicator(
              onRefresh: _loadFarm,
              child: GridView.builder(
                padding: const EdgeInsets.all(12),
                gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                  crossAxisCount: 6,
                  mainAxisSpacing: 8,
                  crossAxisSpacing: 8,
                ),
                itemCount: _plots.length,
                itemBuilder: (_, i) => PlotTile(
                  plot: _plots[i],
                  onTap: () => _onPlotTap(_plots[i]),
                ),
              ),
            ),
    );
  }
}
