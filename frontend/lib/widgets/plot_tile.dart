import 'package:flutter/material.dart';
import '../models/models.dart';

class PlotTile extends StatelessWidget {
  final PlotInfo plot;
  final VoidCallback onTap;

  const PlotTile({Key? key, required this.plot, required this.onTap}) : super(key: key);

  Color get _backgroundColor {
    if (!plot.unlocked) return Colors.grey.shade300;
    switch (plot.soilType) {
      case 'black':
        return Colors.brown.shade800;
      case 'red':
        return Colors.red.shade900;
      default:
        return Colors.amber.shade700;
    }
  }

  Color get _statusColor {
    switch (plot.status) {
      case 'growing':
        return Colors.green;
      case 'mature':
        return Colors.amber;
      case 'withered':
        return Colors.brown;
      default:
        return Colors.transparent;
    }
  }

  IconData get _statusIcon {
    if (!plot.unlocked) return Icons.lock;
    switch (plot.status) {
      case 'growing':
        return Icons.spa;
      case 'mature':
        return Icons.local_florist;
      case 'withered':
        return Icons.grass;
      case 'empty':
        return Icons.add;
      default:
        return Icons.help;
    }
  }

  String get _qualityIndicator {
    switch (plot.cropQuality) {
      case 'golden':
        return '★';
      case 'colorful':
        return '✦';
      default:
        return '';
    }
  }

  Color get _qualityColor {
    switch (plot.cropQuality) {
      case 'golden':
        return Colors.amber;
      case 'colorful':
        return Colors.purple;
      default:
        return Colors.transparent;
    }
  }

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        decoration: BoxDecoration(
          color: _backgroundColor,
          borderRadius: BorderRadius.circular(8),
          border: Border.all(
            color: _statusColor.withOpacity(0.8),
            width: plot.status != 'empty' ? 2 : 0.5,
          ),
          boxShadow: [
            BoxShadow(
              color: Colors.black.withOpacity(0.15),
              blurRadius: 3,
              offset: const Offset(0, 2),
            ),
          ],
        ),
        child: Stack(
          children: [
            Center(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Icon(
                    _statusIcon,
                    color: plot.unlocked ? Colors.white : Colors.grey.shade500,
                    size: 24,
                  ),
                  if (plot.cropName != null)
                    Padding(
                      padding: const EdgeInsets.only(top: 2),
                      child: Text(
                        plot.cropName!,
                        style: const TextStyle(color: Colors.white, fontSize: 10, fontWeight: FontWeight.bold),
                        overflow: TextOverflow.ellipsis,
                      ),
                    ),
                ],
              ),
            ),
            if (_qualityIndicator.isNotEmpty)
              Positioned(
                top: 2,
                right: 4,
                child: Text(_qualityIndicator, style: TextStyle(color: _qualityColor, fontSize: 14)),
              ),
            if (plot.canWater)
              Positioned(
                bottom: 2,
                left: 4,
                child: Icon(Icons.water_drop, color: Colors.blue.shade200, size: 12),
              ),
          ],
        ),
      ),
    );
  }
}
