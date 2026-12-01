# BLE A07 Diagnostic

Aplicativo mínimo de diagnóstico para Android 12+.

## O que ele testa
- Presença do recurso Bluetooth LE.
- Disponibilidade de `BluetoothLeAdvertiser`.
- Permissões de anúncio/conexão Bluetooth.
- Se o Android aceita iniciar um anúncio BLE genérico.

**Importante:** este aplicativo não implementa nem imita o protocolo de nenhum acessório Pokémon GO. Um anúncio BLE genérico não significa que o Pokémon GO reconhecerá o telefone como Pokémon GO Plus.

## Compilar
Abra esta pasta no Android Studio, aguarde a sincronização do Gradle e gere o APK em:
Build > Build Bundle(s) / APK(s) > Build APK(s).

Requer Android SDK 35 e JDK 17. Instale o APK gerado no Galaxy A07 e permita as permissões Bluetooth solicitadas.
