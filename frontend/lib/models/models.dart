class UserInfo {
  final int id;
  final String phone;
  final int farmLevel;
  final int farmExp;
  final int farmCoins;
  final int blessingCount;

  UserInfo({
    required this.id,
    required this.phone,
    required this.farmLevel,
    required this.farmExp,
    required this.farmCoins,
    required this.blessingCount,
  });

  factory UserInfo.fromJson(Map<String, dynamic> json) {
    return UserInfo(
      id: json['id'],
      phone: json['phone'],
      farmLevel: json['farmLevel'],
      farmExp: json['farmExp'],
      farmCoins: json['farmCoins'],
      blessingCount: json['blessingCount'],
    );
  }
}

class PlotInfo {
  final int id;
  final int plotIndex;
  final bool unlocked;
  final String soilType;
  final int? cropConfigId;
  final String? cropName;
  final String cropQuality;
  final String status;
  final DateTime? plantedAt;
  final DateTime? lastWateredAt;
  final int waterCount;
  final DateTime? matureAt;
  final bool canWater;

  PlotInfo({
    required this.id,
    required this.plotIndex,
    required this.unlocked,
    required this.soilType,
    this.cropConfigId,
    this.cropName,
    required this.cropQuality,
    required this.status,
    this.plantedAt,
    this.lastWateredAt,
    required this.waterCount,
    this.matureAt,
    required this.canWater,
  });

  factory PlotInfo.fromJson(Map<String, dynamic> json) {
    return PlotInfo(
      id: json['id'],
      plotIndex: json['plotIndex'],
      unlocked: json['unlocked'] ?? false,
      soilType: json['soilType'] ?? 'yellow',
      cropConfigId: json['cropConfigId'],
      cropName: json['cropName'],
      cropQuality: json['cropQuality'] ?? 'normal',
      status: json['status'] ?? 'empty',
      plantedAt: json['plantedAt'] != null ? DateTime.parse(json['plantedAt']) : null,
      lastWateredAt: json['lastWateredAt'] != null ? DateTime.parse(json['lastWateredAt']) : null,
      waterCount: json['waterCount'] ?? 0,
      matureAt: json['matureAt'] != null ? DateTime.parse(json['matureAt']) : null,
      canWater: json['canWater'] ?? false,
    );
  }
}

class SeedInfo {
  final int id;
  final String name;
  final int levelRequired;
  final int baseMatureMinutes;
  final int seedCost;
  final int harvestExp;
  final int harvestCoins;
  final String cropType;

  SeedInfo({
    required this.id,
    required this.name,
    required this.levelRequired,
    required this.baseMatureMinutes,
    required this.seedCost,
    required this.harvestExp,
    required this.harvestCoins,
    required this.cropType,
  });

  factory SeedInfo.fromJson(Map<String, dynamic> json) {
    return SeedInfo(
      id: json['id'],
      name: json['name'],
      levelRequired: json['levelRequired'],
      baseMatureMinutes: json['baseMatureMinutes'],
      seedCost: json['seedCost'],
      harvestExp: json['harvestExp'],
      harvestCoins: json['harvestCoins'],
      cropType: json['cropType'] ?? 'balanced',
    );
  }

  String get matureTimeDisplay {
    if (baseMatureMinutes >= 60) {
      int hours = baseMatureMinutes ~/ 60;
      int mins = baseMatureMinutes % 60;
      return mins > 0 ? '${hours}h${mins}m' : '${hours}h';
    }
    return '${baseMatureMinutes}m';
  }

  String get cropTypeDisplay {
    switch (cropType) {
      case 'balanced':
        return '平衡';
      case 'high_exp':
        return '高经验';
      case 'high_coins':
        return '高金币';
      default:
        return cropType;
    }
  }
}

class WeatherInfo {
  final String? weatherType;
  final DateTime? startedAt;
  final DateTime? endAt;
  final int? durationHours;

  WeatherInfo({this.weatherType, this.startedAt, this.endAt, this.durationHours});

  factory WeatherInfo.fromJson(Map<String, dynamic> json) {
    return WeatherInfo(
      weatherType: json['weatherType'],
      startedAt: json['startedAt'] != null ? DateTime.parse(json['startedAt']) : null,
      endAt: json['endAt'] != null ? DateTime.parse(json['endAt']) : null,
      durationHours: json['durationHours'],
    );
  }

  bool get isActive => weatherType != null;

  String get displayName {
    switch (weatherType) {
      case 'storm':
        return '风雨';
      case 'thunder':
        return '雷电';
      case 'blizzard':
        return '暴雪';
      case 'drought':
        return '干旱';
      default:
        return '晴天';
    }
  }

  String get emoji {
    switch (weatherType) {
      case 'storm':
        return '🌧️';
      case 'thunder':
        return '⚡';
      case 'blizzard':
        return '❄️';
      case 'drought':
        return '☀️';
      default:
        return '🌤️';
    }
  }
}

class FriendInfo {
  final int? friendshipId;
  final int userId;
  final String phone;
  final int farmLevel;
  final String? status;
  final bool? incoming;

  FriendInfo({
    this.friendshipId,
    required this.userId,
    required this.phone,
    required this.farmLevel,
    this.status,
    this.incoming,
  });

  factory FriendInfo.fromJson(Map<String, dynamic> json) {
    return FriendInfo(
      friendshipId: json['friendshipId'],
      userId: json['userId'],
      phone: json['phone'],
      farmLevel: json['farmLevel'],
      status: json['status'],
      incoming: json['incoming'],
    );
  }
}

class HarvestResult {
  final int coins;
  final int exp;
  final String cropName;
  final String cropQuality;

  HarvestResult({
    required this.coins,
    required this.exp,
    required this.cropName,
    required this.cropQuality,
  });

  factory HarvestResult.fromJson(Map<String, dynamic> json) {
    return HarvestResult(
      coins: json['coins'],
      exp: json['exp'],
      cropName: json['cropName'],
      cropQuality: json['cropQuality'],
    );
  }
}

class BlessResult {
  final String oldQuality;
  final String newQuality;
  final bool success;
  final int remainingCount;

  BlessResult({
    required this.oldQuality,
    required this.newQuality,
    required this.success,
    required this.remainingCount,
  });

  factory BlessResult.fromJson(Map<String, dynamic> json) {
    return BlessResult(
      oldQuality: json['oldQuality'],
      newQuality: json['newQuality'],
      success: json['success'],
      remainingCount: json['remainingCount'],
    );
  }
}
