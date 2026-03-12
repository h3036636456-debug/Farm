import 'package:flutter/material.dart';
import '../models/models.dart';
import '../services/api_service.dart';
import '../widgets/plot_tile.dart';
import 'login_screen.dart';

class FarmScreen extends StatefulWidget {
  const FarmScreen({Key? key}) : super(key: key);

  @override
  State<FarmScreen> createState() => _FarmScreenState();
}

class _FarmScreenState extends State<FarmScreen> {
  final _api = ApiService();
  UserInfo? _user;
  List<PlotInfo> _plots = [];
  WeatherInfo? _weather;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _loadData();
  }

  Future<void> _loadData() async {
    setState(() => _loading = true);
    try {
      final results = await Future.wait([
        _api.getUserInfo(),
        _api.getPlots(),
        _api.getCurrentWeather(),
      ]);
      if (!mounted) return;
      setState(() {
        _user = results[0] as UserInfo;
        _plots = results[1] as List<PlotInfo>;
        _weather = results[2] as WeatherInfo;
        _loading = false;
      });
    } on ApiException catch (e) {
      if (e.message.contains('token') || e.message.contains('登录')) {
        await _api.clearToken();
        if (!mounted) return;
        Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => const LoginScreen()));
      } else {
        _showError(e.message);
        setState(() => _loading = false);
      }
    } catch (e) {
      _showError('加载失败: $e');
      setState(() => _loading = false);
    }
  }

  void _showError(String msg) {
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(msg)));
  }

  void _showSuccess(String msg) {
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(msg), backgroundColor: Colors.green),
    );
  }

  Future<void> _onPlotTap(PlotInfo plot) async {
    if (!plot.unlocked) {
      _showError('地块未解锁');
      return;
    }

    switch (plot.status) {
      case 'empty':
      case 'withered':
        _showPlotActions(plot);
        break;
      case 'growing':
        _showGrowingActions(plot);
        break;
      case 'mature':
        _showMatureActions(plot);
        break;
    }
  }

  void _showPlotActions(PlotInfo plot) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Text(plot.status == 'withered' ? '枯萎的地块' : '空闲地块'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text('土地类型: ${_soilName(plot.soilType)}', style: TextStyle(color: Colors.grey.shade600)),
            const SizedBox(height: 12),
            ListTile(
              leading: const Icon(Icons.spa, color: Colors.green),
              title: const Text('种植'),
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
              tileColor: Colors.green.shade50,
              onTap: () {
                Navigator.pop(ctx);
                _showSeedPicker(plot);
              },
            ),
            if (plot.status == 'empty') ...[
              const SizedBox(height: 8),
              ListTile(
                leading: const Icon(Icons.landscape, color: Colors.brown),
                title: const Text('耕地'),
                subtitle: Text('当前: ${_soilName(plot.soilType)}'),
                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
                tileColor: Colors.brown.shade50,
                onTap: () async {
                  Navigator.pop(ctx);
                  try {
                    await _api.till(plot.plotIndex);
                    _showSuccess('耕地成功！');
                    _loadData();
                  } on ApiException catch (e) {
                    _showError(e.message);
                  }
                },
              ),
            ],
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('关闭')),
        ],
      ),
    );
  }

  void _showGrowingActions(PlotInfo plot) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Row(
          children: [
            const Icon(Icons.spa, color: Colors.green),
            const SizedBox(width: 8),
            Text('${plot.cropName}'),
          ],
        ),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('品质: ${_qualityName(plot.cropQuality)}', style: TextStyle(color: Colors.grey.shade600)),
            Text('状态: 生长中', style: TextStyle(color: Colors.grey.shade600)),
            const SizedBox(height: 16),
            ListTile(
              leading: Icon(Icons.water_drop, color: plot.canWater ? Colors.blue : Colors.grey),
              title: const Text('浇水'),
              subtitle: Text(plot.canWater ? '可以浇水' : '冷却中'),
              enabled: plot.canWater,
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
              tileColor: plot.canWater ? Colors.blue.shade50 : Colors.grey.shade100,
              onTap: () async {
                Navigator.pop(ctx);
                try {
                  await _api.water(plot.plotIndex);
                  _showSuccess('浇水成功！');
                  _loadData();
                } on ApiException catch (e) {
                  _showError(e.message);
                }
              },
            ),
            const SizedBox(height: 8),
            ListTile(
              leading: const Icon(Icons.auto_awesome, color: Colors.purple),
              title: const Text('祈福'),
              subtitle: Text('剩余 ${_user?.blessingCount ?? 0} 次'),
              enabled: (_user?.blessingCount ?? 0) > 0,
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
              tileColor: (_user?.blessingCount ?? 0) > 0 ? Colors.purple.shade50 : Colors.grey.shade100,
              onTap: () async {
                Navigator.pop(ctx);
                try {
                  final result = await _api.bless(plot.plotIndex);
                  if (result.success) {
                    _showSuccess('祈福成功！品质提升为${_qualityName(result.newQuality)}');
                  } else {
                    _showError('祈福未能提升品质');
                  }
                  _loadData();
                } on ApiException catch (e) {
                  _showError(e.message);
                }
              },
            ),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('关闭')),
        ],
      ),
    );
  }

  void _showMatureActions(PlotInfo plot) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: Row(
          children: [
            const Icon(Icons.local_florist, color: Colors.amber),
            const SizedBox(width: 8),
            Text('${plot.cropName} 已成熟！'),
          ],
        ),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('品质: ${_qualityName(plot.cropQuality)}', style: TextStyle(color: Colors.grey.shade600)),
            const SizedBox(height: 16),
            ListTile(
              leading: const Icon(Icons.agriculture, color: Colors.amber),
              title: const Text('收获'),
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
              tileColor: Colors.amber.shade50,
              onTap: () async {
                Navigator.pop(ctx);
                try {
                  final result = await _api.harvest(plot.plotIndex);
                  _showSuccess('收获${result.cropName}！金币+${result.coins} 经验+${result.exp}');
                  _loadData();
                } on ApiException catch (e) {
                  _showError(e.message);
                }
              },
            ),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('关闭')),
        ],
      ),
    );
  }

  Future<void> _showSeedPicker(PlotInfo plot) async {
    try {
      final seeds = await _api.getSeeds();
      if (!mounted) return;
      showDialog(
        context: context,
        builder: (ctx) => AlertDialog(
          title: const Text('选择种子'),
          content: SizedBox(
            width: double.maxFinite,
            height: 400,
            child: ListView.separated(
              shrinkWrap: true,
              itemCount: seeds.length,
              separatorBuilder: (_, __) => const SizedBox(height: 4),
              itemBuilder: (_, i) {
                final s = seeds[i];
                return ListTile(
                  leading: CircleAvatar(
                    backgroundColor: _cropTypeColor(s.cropType),
                    child: Text(s.name.substring(0, 1), style: const TextStyle(color: Colors.white)),
                  ),
                  title: Text(s.name),
                  subtitle: Text('${s.matureTimeDisplay} · ${s.cropTypeDisplay} · 成本${s.seedCost}'),
                  trailing: Text('收益${s.harvestCoins}', style: TextStyle(color: Colors.green.shade700, fontWeight: FontWeight.bold)),
                  shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
                  tileColor: Colors.green.shade50,
                  onTap: () async {
                    Navigator.pop(ctx);
                    try {
                      await _api.plant(plot.plotIndex, s.id);
                      _showSuccess('种植${s.name}成功！');
                      _loadData();
                    } on ApiException catch (e) {
                      _showError(e.message);
                    }
                  },
                );
              },
            ),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('关闭')),
          ],
        ),
      );
    } on ApiException catch (e) {
      _showError(e.message);
    }
  }

  String _soilName(String soil) {
    switch (soil) {
      case 'black': return '黑土地';
      case 'red': return '红土地';
      default: return '黄土地';
    }
  }

  String _qualityName(String quality) {
    switch (quality) {
      case 'golden': return '金色';
      case 'colorful': return '彩色';
      default: return '普通';
    }
  }

  Color _cropTypeColor(String type) {
    switch (type) {
      case 'high_exp': return Colors.blue;
      case 'high_coins': return Colors.amber.shade700;
      default: return Colors.green;
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('我的农场'),
        actions: [
          IconButton(icon: const Icon(Icons.refresh), onPressed: _loadData),
          IconButton(
            icon: const Icon(Icons.logout),
            onPressed: () async {
              await _api.clearToken();
              if (!mounted) return;
              Navigator.pushReplacement(context, MaterialPageRoute(builder: (_) => const LoginScreen()));
            },
          ),
        ],
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : RefreshIndicator(
              onRefresh: _loadData,
              child: CustomScrollView(
                slivers: [
                  SliverToBoxAdapter(child: _buildUserBar()),
                  if (_weather != null && _weather!.isActive)
                    SliverToBoxAdapter(child: _buildWeatherBanner()),
                  SliverPadding(
                    padding: const EdgeInsets.all(12),
                    sliver: SliverGrid(
                      delegate: SliverChildBuilderDelegate(
                        (_, i) => PlotTile(plot: _plots[i], onTap: () => _onPlotTap(_plots[i])),
                        childCount: _plots.length,
                      ),
                      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                        crossAxisCount: 6,
                        mainAxisSpacing: 8,
                        crossAxisSpacing: 8,
                        childAspectRatio: 1,
                      ),
                    ),
                  ),
                ],
              ),
            ),
    );
  }

  Widget _buildUserBar() {
    if (_user == null) return const SizedBox.shrink();
    return Container(
      margin: const EdgeInsets.fromLTRB(12, 8, 12, 0),
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.primaryContainer,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceAround,
        children: [
          _statItem('等级', '${_user!.farmLevel}', Icons.star),
          _statItem('经验', '${_user!.farmExp}', Icons.trending_up),
          _statItem('金币', '${_user!.farmCoins}', Icons.monetization_on),
          _statItem('祈福', '${_user!.blessingCount}', Icons.auto_awesome),
        ],
      ),
    );
  }

  Widget _statItem(String label, String value, IconData icon) {
    return Column(
      children: [
        Icon(icon, size: 20, color: Theme.of(context).colorScheme.onPrimaryContainer),
        const SizedBox(height: 2),
        Text(value, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
        Text(label, style: TextStyle(fontSize: 11, color: Colors.grey.shade600)),
      ],
    );
  }

  Widget _buildWeatherBanner() {
    return Container(
      margin: const EdgeInsets.fromLTRB(12, 8, 12, 0),
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
      decoration: BoxDecoration(
        color: Colors.indigo.shade50,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: Colors.indigo.shade200),
      ),
      child: Row(
        children: [
          Text(_weather!.emoji, style: const TextStyle(fontSize: 24)),
          const SizedBox(width: 12),
          Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text('当前天气: ${_weather!.displayName}', style: const TextStyle(fontWeight: FontWeight.bold)),
              if (_weather!.endAt != null)
                Text(
                  '结束时间: ${_weather!.endAt!.hour}:${_weather!.endAt!.minute.toString().padLeft(2, '0')}',
                  style: TextStyle(fontSize: 12, color: Colors.grey.shade600),
                ),
            ],
          ),
        ],
      ),
    );
  }
}
