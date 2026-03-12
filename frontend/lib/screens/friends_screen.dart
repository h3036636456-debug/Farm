import 'package:flutter/material.dart';
import '../models/models.dart';
import '../services/api_service.dart';
import 'friend_farm_screen.dart';

class FriendsScreen extends StatefulWidget {
  const FriendsScreen({Key? key}) : super(key: key);

  @override
  State<FriendsScreen> createState() => _FriendsScreenState();
}

class _FriendsScreenState extends State<FriendsScreen> {
  final _api = ApiService();
  List<FriendInfo> _friends = [];
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _loadFriends();
  }

  Future<void> _loadFriends() async {
    setState(() => _loading = true);
    try {
      _friends = await _api.listFriends();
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

  Future<void> _searchAndAdd() async {
    final phoneCtrl = TextEditingController();
    final result = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('搜索用户'),
        content: TextField(
          controller: phoneCtrl,
          keyboardType: TextInputType.phone,
          decoration: const InputDecoration(labelText: '输入手机号', border: OutlineInputBorder()),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: const Text('取消')),
          FilledButton(
            onPressed: () async {
              try {
                final friend = await _api.searchUser(phoneCtrl.text.trim());
                await _api.addFriend(friend.userId);
                Navigator.pop(ctx, true);
              } on ApiException catch (e) {
                ScaffoldMessenger.of(ctx).showSnackBar(SnackBar(content: Text(e.message)));
              }
            },
            child: const Text('搜索并添加'),
          ),
        ],
      ),
    );
    if (result == true) {
      _showMsg('好友请求已发送', success: true);
      _loadFriends();
    }
  }

  Future<void> _acceptFriend(FriendInfo friend) async {
    try {
      await _api.acceptFriend(friend.friendshipId!);
      _showMsg('已接受好友请求', success: true);
      _loadFriends();
    } on ApiException catch (e) {
      _showMsg(e.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    final accepted = _friends.where((f) => f.status == 'accepted').toList();
    final pending = _friends.where((f) => f.status == 'pending' && f.incoming == true).toList();

    return Scaffold(
      appBar: AppBar(title: const Text('好友')),
      floatingActionButton: FloatingActionButton(
        onPressed: _searchAndAdd,
        child: const Icon(Icons.person_add),
      ),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : RefreshIndicator(
              onRefresh: _loadFriends,
              child: ListView(
                padding: const EdgeInsets.all(12),
                children: [
                  if (pending.isNotEmpty) ...[
                    Padding(
                      padding: const EdgeInsets.only(bottom: 8),
                      child: Text('待处理请求', style: Theme.of(context).textTheme.titleMedium),
                    ),
                    ...pending.map((f) => Card(
                          child: ListTile(
                            leading: CircleAvatar(child: Text('Lv${f.farmLevel}')),
                            title: Text(f.phone),
                            subtitle: const Text('请求加你为好友'),
                            trailing: FilledButton(
                              onPressed: () => _acceptFriend(f),
                              child: const Text('接受'),
                            ),
                          ),
                        )),
                    const Divider(height: 24),
                  ],
                  Padding(
                    padding: const EdgeInsets.only(bottom: 8),
                    child: Text('我的好友 (${accepted.length})', style: Theme.of(context).textTheme.titleMedium),
                  ),
                  if (accepted.isEmpty)
                    const Center(child: Padding(padding: EdgeInsets.all(32), child: Text('还没有好友，点右下角添加')))
                  else
                    ...accepted.map((f) => Card(
                          child: ListTile(
                            leading: CircleAvatar(
                              backgroundColor: Theme.of(context).colorScheme.primary,
                              child: Text('${f.farmLevel}', style: const TextStyle(color: Colors.white)),
                            ),
                            title: Text(f.phone),
                            subtitle: Text('Lv.${f.farmLevel}'),
                            trailing: const Icon(Icons.chevron_right),
                            onTap: () {
                              Navigator.push(
                                context,
                                MaterialPageRoute(
                                  builder: (_) => FriendFarmScreen(
                                    friendId: f.userId,
                                    friendPhone: f.phone,
                                  ),
                                ),
                              ).then((_) => _loadFriends());
                            },
                          ),
                        )),
                ],
              ),
            ),
    );
  }
}
