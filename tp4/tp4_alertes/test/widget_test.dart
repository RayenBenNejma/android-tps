import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:tp4_alertes/main.dart';

void main() {
  testWidgets('affiche les quatre fonctionnalités du TP', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(const MaterialApp(home: PageAlertes()));
    await tester.pump();

    expect(find.text('TP 4 – Alertes natives'), findsOneWidget);
    expect(find.text('1. Notification native'), findsOneWidget);
    expect(find.text('2. Dernière action reçue de la notification'), findsOneWidget);
    expect(find.text('3. Vérification périodique (WorkManager)'), findsOneWidget);
    expect(
      find.text('4. Surveillance continue (service au premier plan)'),
      findsOneWidget,
    );
  });
}
