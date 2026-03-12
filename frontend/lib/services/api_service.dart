import 'dart:convert';
import 'package:http/http.dart' as http;
import 'package:shared_preferences/shared_preferences.dart';
import '../utils/constants.dart';
import '../models/models.dart';

class ApiService {
  static final ApiService _instance = ApiService._internal();
  factory ApiService() => _instance;
  ApiService._internal();

  String? _token;

  Future<void> loadToken() async {
    final prefs = await SharedPreferences.getInstance();
    _token = prefs.getString(AppConstants.tokenKey);
  }

  Future<void> saveToken(String token) async {
    _token = token;
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(AppConstants.tokenKey, token);
  }

  Future<void> clearToken() async {
    _token = null;
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(AppConstants.tokenKey);
    await prefs.remove(AppConstants.userIdKey);
  }

  bool get isLoggedIn => _token != null;

  Map<String, String> get _headers => {
        'Content-Type': 'application/json',
        if (_token != null) 'Authorization': 'Bearer $_token',
      };

  Future<Map<String, dynamic>> _get(String path, {Map<String, String>? params}) async {
    var uri = Uri.parse('${AppConstants.baseUrl}$path');
    if (params != null) uri = uri.replace(queryParameters: params);
    final response = await http.get(uri, headers: _headers);
    return _handleResponse(response);
  }

  Future<Map<String, dynamic>> _post(String path, {Map<String, dynamic>? body}) async {
    final uri = Uri.parse('${AppConstants.baseUrl}$path');
    final response = await http.post(uri, headers: _headers, body: body != null ? jsonEncode(body) : null);
    return _handleResponse(response);
  }

  Map<String, dynamic> _handleResponse(http.Response response) {
    final data = jsonDecode(utf8.decode(response.bodyBytes)) as Map<String, dynamic>;
    if (data['code'] != 200) {
      throw ApiException(data['message'] ?? '请求失败');
    }
    return data;
  }

  // --- Auth ---
  Future<void> register(String phone, String password) async {
    await _post('/api/auth/register', body: {'phone': phone, 'password': password});
  }

  Future<int> login(String phone, String password) async {
    final data = await _post('/api/auth/login', body: {'phone': phone, 'password': password});
    final result = data['data'];
    await saveToken(result['token']);
    final prefs = await SharedPreferences.getInstance();
    await prefs.setInt(AppConstants.userIdKey, result['userId']);
    return result['userId'];
  }

  Future<UserInfo> getUserInfo() async {
    final data = await _get('/api/user/info');
    return UserInfo.fromJson(data['data']);
  }

  // --- Farm ---
  Future<List<PlotInfo>> getPlots() async {
    final data = await _get('/api/farm/plots');
    return (data['data'] as List).map((e) => PlotInfo.fromJson(e)).toList();
  }

  Future<void> plant(int plotIndex, int cropConfigId) async {
    await _post('/api/farm/plant', body: {'plotIndex': plotIndex, 'cropConfigId': cropConfigId});
  }

  Future<void> water(int plotIndex) async {
    await _post('/api/farm/water', body: {'plotIndex': plotIndex});
  }

  Future<HarvestResult> harvest(int plotIndex) async {
    final data = await _post('/api/farm/harvest', body: {'plotIndex': plotIndex});
    return HarvestResult.fromJson(data['data']);
  }

  Future<void> till(int plotIndex) async {
    await _post('/api/farm/till', body: {'plotIndex': plotIndex});
  }

  Future<BlessResult> bless(int plotIndex) async {
    final data = await _post('/api/farm/bless', body: {'plotIndex': plotIndex});
    return BlessResult.fromJson(data['data']);
  }

  // --- Weather ---
  Future<WeatherInfo> getCurrentWeather() async {
    final data = await _get('/api/weather/current');
    return WeatherInfo.fromJson(data['data']);
  }

  // --- Friends ---
  Future<FriendInfo> searchUser(String phone) async {
    final data = await _get('/api/friend/search', params: {'phone': phone});
    return FriendInfo.fromJson(data['data']);
  }

  Future<void> addFriend(int friendId) async {
    await _post('/api/friend/add', body: {'friendId': friendId});
  }

  Future<void> acceptFriend(int friendshipId) async {
    await _post('/api/friend/accept', body: {'friendshipId': friendshipId});
  }

  Future<List<FriendInfo>> listFriends() async {
    final data = await _get('/api/friend/list');
    return (data['data'] as List).map((e) => FriendInfo.fromJson(e)).toList();
  }

  Future<List<PlotInfo>> viewFriendFarm(int friendId) async {
    final data = await _get('/api/friend/farm', params: {'friendId': friendId.toString()});
    return (data['data'] as List).map((e) => PlotInfo.fromJson(e)).toList();
  }

  Future<Map<String, dynamic>> steal(int friendId, int plotIndex) async {
    final data = await _post('/api/friend/steal', body: {'friendId': friendId, 'plotIndex': plotIndex});
    return data['data'];
  }

  // --- Shop ---
  Future<List<SeedInfo>> getSeeds() async {
    final data = await _get('/api/shop/seeds');
    return (data['data'] as List).map((e) => SeedInfo.fromJson(e)).toList();
  }
}

class ApiException implements Exception {
  final String message;
  ApiException(this.message);

  @override
  String toString() => message;
}
