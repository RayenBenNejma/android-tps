import 'package:flutter/services.dart';

/// Point d'accès unique aux fonctionnalités natives Kotlin.
class CanauxNatifs {
  static const _alerte = MethodChannel('alerte/notifier');
  static const _sync = MethodChannel('sync/planifier');
  static const _service = MethodChannel('service/surveillance');

  static Future<bool> demanderPermissionNotif() async =>
      await _alerte.invokeMethod<bool>('demanderPermission') ?? false;

  static Future<int?> notifier(String titre, String texte) =>
      _alerte.invokeMethod<int>(
        'notifier',
        {'titre': titre, 'texte': texte},
      );

  static Future<Map<String, dynamic>?> actionInitiale() =>
      _alerte.invokeMapMethod<String, dynamic>('actionInitiale');

  static void ecouterActions(
    void Function(Map<String, dynamic>) traiter,
  ) {
    _alerte.setMethodCallHandler((call) async {
      if (call.method == 'surAction') {
        final arguments = call.arguments;
        if (arguments is Map) {
          traiter(Map<String, dynamic>.from(arguments));
        }
      }
    });
  }

  static void arreterEcouteActions() {
    _alerte.setMethodCallHandler(null);
  }

  static Future<void> planifier(int seuil) =>
      _sync.invokeMethod<void>('planifier', {'seuil': seuil});

  static Future<void> verifierMaintenant(int seuil) =>
      _sync.invokeMethod<void>('maintenant', {'seuil': seuil});

  static Future<void> annulerPlanification() =>
      _sync.invokeMethod<void>('annuler');

  static Future<void> demarrerSurveillance(double seuil) =>
      _service.invokeMethod<void>('demarrer', {'seuil': seuil});

  static Future<void> arreterSurveillance() =>
      _service.invokeMethod<void>('arreter');

  static Future<bool> surveillanceActive() async =>
      await _service.invokeMethod<bool>('estActif') ?? false;
}
