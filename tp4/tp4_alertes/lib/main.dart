import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import 'native/canaux.dart';

void main() => runApp(const MaterialApp(
      debugShowCheckedModeBanner: false,
      home: PageAlertes(),
    ));

class PageAlertes extends StatefulWidget {
  const PageAlertes({super.key});

  @override
  State<PageAlertes> createState() => _PageAlertesState();
}

class _PageAlertesState extends State<PageAlertes>
    with WidgetsBindingObserver {
  String _derniereAction = 'aucune';
  double _seuilBatterie = 20;
  double _seuilTemp = 40;
  bool _surveillance = false;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    CanauxNatifs.ecouterActions(_traiterAction);
    _chargerActionInitiale();
    _actualiserSurveillance();
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    CanauxNatifs.arreterEcouteActions();
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      _actualiserSurveillance();
    }
  }

  Future<void> _chargerActionInitiale() async {
    try {
      final action = await CanauxNatifs.actionInitiale();
      if (action != null) _traiterAction(action);
    } on PlatformException catch (error) {
      _message('Erreur ${error.code} : ${error.message}');
    }
  }

  Future<void> _actualiserSurveillance() async {
    try {
      final active = await CanauxNatifs.surveillanceActive();
      if (mounted) setState(() => _surveillance = active);
    } on PlatformException catch (error) {
      _message('Erreur ${error.code} : ${error.message}');
    }
  }

  void _traiterAction(Map<String, dynamic> action) {
    if (!mounted) return;
    setState(() {
      _derniereAction =
          '${action['action']} : ${action['titre']} (id ${action['id']})';
    });
  }

  void _message(String texte) {
    if (!mounted) return;
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(content: Text(texte)));
  }

  Widget _carte(String titre, List<Widget> contenu) => Card(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(titre, style: Theme.of(context).textTheme.titleMedium),
              const SizedBox(height: 8),
              ...contenu,
            ],
          ),
        ),
      );

  Future<void> _autoriser() async {
    try {
      final ok = await CanauxNatifs.demanderPermissionNotif();
      _message(ok ? 'Notifications autorisées' : 'Notifications refusées');
    } on PlatformException catch (error) {
      _message('Erreur ${error.code} : ${error.message}');
    }
  }

  Future<void> _envoyerAlerte() async {
    try {
      final id = await CanauxNatifs.notifier(
        'Patient critique',
        'Fréquence cardiaque : 142 bpm',
      );
      _message('Alerte envoyée (id $id)');
    } on PlatformException catch (error) {
      _message('Erreur ${error.code} : ${error.message}');
    }
  }

  Future<void> _planifier() async {
    try {
      await CanauxNatifs.planifier(_seuilBatterie.round());
      _message('Vérification périodique planifiée');
    } on PlatformException catch (error) {
      _message('Erreur ${error.code} : ${error.message}');
    }
  }

  Future<void> _verifierMaintenant() async {
    try {
      await CanauxNatifs.verifierMaintenant(_seuilBatterie.round());
      _message('Vérification de la batterie lancée');
    } on PlatformException catch (error) {
      _message('Erreur ${error.code} : ${error.message}');
    }
  }

  Future<void> _annulerPlanification() async {
    try {
      await CanauxNatifs.annulerPlanification();
      _message('Planification annulée');
    } on PlatformException catch (error) {
      _message('Erreur ${error.code} : ${error.message}');
    }
  }

  Future<void> _basculerSurveillance(bool active) async {
    try {
      if (active) {
        await CanauxNatifs.demarrerSurveillance(_seuilTemp);
      } else {
        await CanauxNatifs.arreterSurveillance();
      }
      if (mounted) setState(() => _surveillance = active);
    } on PlatformException catch (error) {
      _message('Erreur ${error.code} : ${error.message}');
      await _actualiserSurveillance();
    }
  }

  Future<void> _mettreAJourSeuil(double seuil) async {
    setState(() => _seuilTemp = seuil);
    if (_surveillance) {
      try {
        await CanauxNatifs.demarrerSurveillance(seuil);
      } on PlatformException catch (error) {
        _message('Erreur ${error.code} : ${error.message}');
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('TP 4 – Alertes natives')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          _carte('1. Notification native', [
            const Text(
              'Envoyez une alerte locale avec des actions Voir et Ignorer.',
            ),
            const SizedBox(height: 8),
            Wrap(
              spacing: 8,
              children: [
                OutlinedButton(
                  onPressed: _autoriser,
                  child: const Text('Autoriser'),
                ),
                FilledButton(
                  onPressed: _envoyerAlerte,
                  child: const Text('Envoyer une alerte'),
                ),
              ],
            ),
          ]),
          _carte('2. Dernière action reçue de la notification', [
            Text(_derniereAction),
          ]),
          _carte('3. Vérification périodique (WorkManager)', [
            Text('Alerte si batterie ≤ ${_seuilBatterie.round()} %'),
            Slider(
              value: _seuilBatterie,
              min: 5,
              max: 100,
              divisions: 19,
              label: '${_seuilBatterie.round()} %',
              onChanged: (value) => setState(() => _seuilBatterie = value),
            ),
            Wrap(
              spacing: 8,
              children: [
                FilledButton(
                  onPressed: _planifier,
                  child: const Text('Planifier'),
                ),
                OutlinedButton(
                  onPressed: _verifierMaintenant,
                  child: const Text('Vérifier maintenant'),
                ),
                TextButton(
                  onPressed: _annulerPlanification,
                  child: const Text('Annuler'),
                ),
              ],
            ),
          ]),
          _carte('4. Surveillance continue (service au premier plan)', [
            Text('Alerte si température ≥ ${_seuilTemp.round()} °C'),
            Slider(
              value: _seuilTemp,
              min: 20,
              max: 50,
              divisions: 30,
              label: '${_seuilTemp.round()} °C',
              onChanged: (value) => setState(() => _seuilTemp = value),
              onChangeEnd: _mettreAJourSeuil,
            ),
            SwitchListTile(
              contentPadding: EdgeInsets.zero,
              title: const Text('Surveillance'),
              value: _surveillance,
              onChanged: _basculerSurveillance,
            ),
            const Text(
              'La surveillance continue en arrière-plan. Utilisez le bouton '
              'Arrêter de sa notification permanente pour la stopper.',
            ),
          ]),
        ],
      ),
    );
  }
}
