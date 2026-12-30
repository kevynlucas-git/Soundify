# Soundify — Android project v2

Projeto Android independente em Kotlin + Jetpack Compose, com Dynamic Color no Android 12+ e fallback Material nos sistemas anteriores.

## Requisitos
- Android Studio recente
- JDK 17
- Android SDK 36
- minSdk 26 (Android 8.0)

## Funcionalidades implementadas nesta versão
- **Equalizer:** integra `android.media.audiofx.Equalizer` no global output mix (session 0), com cinco controles de banda e estado on/off.
- **Bass Boost:** integra `android.media.audiofx.BassBoost` com intensidade configurável.
- **Volume Booster:** integra `LoudnessEnhancer` com ganho limitado a 0–1000 mB. O driver pode rejeitar ou ignorar efeitos globais.
- **Volume Styles:** seletor e prévia local dentro do Soundify. Não substitui o painel global do sistema.
- **Custom Haptics:** reproduz três padrões de vibração de teste dentro do Soundify, usando `Vibrator`/`VibratorManager`.
- **Custom Sounds:** seleciona um arquivo de áudio e reproduz ao conectar o carregador, por BroadcastReceiver.
- **Call/Alarm Vibrations:** NotificationListenerService reage a notificações com categoria CALL/ALARM. O usuário precisa conceder acesso às notificações nas Configurações do Android.

## Limitações importantes
Os efeitos Equalizer, BassBoost e LoudnessEnhancer usam session 0. Alguns fabricantes bloqueiam, não implementam ou ignoram efeitos no mix global; alguns apps/rotas de áudio podem não ser afetados. A interface reporta inicialização, mas isso não garante efeito audível em todos os aparelhos.

O Android não oferece API pública para substituir universalmente o painel de volume do sistema ou mudar a vibração de todos os aplicativos. Por isso Volume Styles é uma prévia interna e Custom Haptics testa padrões no Soundify. A detecção de chamadas/alarmes depende das notificações emitidas pelo fabricante e da permissão de acesso às notificações.

## Abrir e executar
1. Extraia o ZIP.
2. Abra a pasta `Soundify` no Android Studio.
3. Aguarde a sincronização do Gradle e instale em um dispositivo real.
4. Teste efeitos de áudio durante a reprodução e conceda acesso às notificações para o módulo de chamadas/alarmes.

A compilação ainda precisa ser validada no Android Studio/Gradle com SDK 36 instalado. Não é fornecido APK nesta entrega.
