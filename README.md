# Standby Timer for Sleep

[Italiano](#italiano) · [English](#english)

## Italiano

Un piccolo timer di inattività per Fire TV: se non usi il telecomando, avvisa e mette in pausa la riproduzione. È un prototipo, non un prodotto Amazon.

### Come funziona

1. Scegli 30, 60, 90 o 120 minuti, oppure inserisci un numero da 1 a 10.080 minuti e premi **Imposta minuti**.
2. Il timer riparte quando il servizio rileva un tasto. Trascorso il tempo, se è attiva una riproduzione audio, compare un avviso per 15 secondi.
3. Premi un tasto durante l'avviso per continuare e ricominciare il conto. Altrimenti viene inviato un comando di pausa. Il timer non spegne la TV.

Richiede che il servizio **Standby Timer for Sleep** sia attivato nelle impostazioni di accessibilità della Fire TV. Il servizio osserva i tasti del telecomando anche mentre sono aperte altre app, per azzerare il timer; durante l'avviso intercetta il tasto che rinvia la pausa. Scrive eventi diagnostici (codice dei tasti e stato del timer) nel log di sistema. L'app non richiede il permesso di accesso a Internet.

Il sistema o altre app possono gestire alcuni tasti prima del servizio; i tasti che controllano la TV direttamente via infrarossi potrebbero non arrivare alla Stick. Il comando di pausa e la ripresa del servizio dopo il riavvio dipendono dal dispositivo e dalle app. Il timer richiede audio multimediale attivo al momento dell'avviso e della pausa, quindi non è adatto a video silenziosi. Dopo una pausa automatica il timer riparte alla successiva interazione rilevata.

### Installazione

Scarica l'APK dalla [pagina delle release](../../releases/latest), trasferiscilo sulla Fire TV e installalo con il metodo di sideload disponibile sul dispositivo. Apri **Standby Timer for Sleep** e abilita il suo servizio in **Impostazioni → Accessibilità**. L'attivazione richiede l'intervento dell'utente. Il servizio avvia il conto dopo l'attivazione e, sui dispositivi compatibili, dopo il riavvio.

Testato su una Fire TV Stick con Fire OS 8: avviso e pausa su HBO Max, SmartTube e RaiPlay; avvio del servizio dopo riavvio. Non sono state provate tutte le versioni delle app o di Fire OS. Il servizio è stato osservato attivo contemporaneamente a FireStick Fixer; questo non garantisce l'assenza di conflitti in ogni configurazione.

### Compilazione

Servono JDK con `javac` e `keytool`, Android SDK Platform 35, Build Tools 35.0.0, `zip` e una shell POSIX. Imposta `ANDROID_SDK_ROOT` o `ANDROID_HOME` se l'SDK non si trova in `~/Android/Sdk`, quindi esegui:

```sh
./build.sh
```

L'APK firmato si trova in `build/standby-timer-for-sleep.apk`. Alla prima compilazione viene generata una chiave locale in `build/`: conservala privatamente se desideri firmare aggiornamenti compatibili. Una chiave generata su un'altra macchina non può aggiornare l'app firmata con una chiave diversa; disinstallare l'app elimina le sue impostazioni.

## English

A small inactivity timer for Fire TV: if you stop using the remote, it warns you and pauses playback. This is a prototype, not an Amazon product.

### How it works

1. Choose 30, 60, 90 or 120 minutes, or enter a value from 1 to 10,080 minutes and select **Imposta minuti** (Set minutes).
2. Detected remote key presses reset the timer. When it expires, if media audio is active, a warning appears for 15 seconds.
3. Press a key during the warning to continue and restart the timer. Otherwise, a pause command is sent. The timer does not turn off the TV.

The **Standby Timer for Sleep** accessibility service must be enabled in Fire TV settings. The service observes remote keys even while other apps are open to reset the timer; it consumes the key used to dismiss the warning. It writes diagnostic events (key codes and timer state) to the system log. The app does not request Internet access.

The system or other apps may handle some keys before the service; keys that control the TV directly via infrared may not reach the Stick. Pause behavior and service startup after reboot depend on the device and apps. The timer requires active media audio when the warning and pause occur, so it is not suitable for silent video. Following an automatic pause, the timer starts again after the next detected interaction.

### Installation

Download the APK from the [release page](../../releases/latest), transfer it to the Fire TV, and install it using a sideloading method available on the device. Open **Standby Timer for Sleep** and enable its service under **Settings → Accessibility**. The user must enable the service. It starts the countdown after activation and, on compatible devices, after reboot.

Tested on a Fire TV Stick running Fire OS 8: warning and pause with HBO Max, SmartTube and RaiPlay; service startup after reboot. Not all app or Fire OS versions have been tested. The service was observed running alongside FireStick Fixer; this does not guarantee freedom from conflicts in every configuration.

### Build

You need a JDK with `javac` and `keytool`, Android SDK Platform 35, Build Tools 35.0.0, `zip` and a POSIX shell. Set `ANDROID_SDK_ROOT` or `ANDROID_HOME` if the SDK is not at `~/Android/Sdk`, then run:

```sh
./build.sh
```

The signed APK is created at `build/standby-timer-for-sleep.apk`. A local signing key is generated in `build/` on the first build: keep it private if you need compatible updates. A key generated on a different machine cannot update an app signed with another key; uninstalling the app deletes its settings.
