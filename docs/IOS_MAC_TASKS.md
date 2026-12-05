# iOS work for the Mac session

The Windows side (Phases 1–4 and the shared part of 5) is done. Everything below needs a Mac
with Xcode. `docs/KMP_MIGRATION_PLAN.md` has the design behind each item.

The first Mac pass (2026-11-04) got `sharedKit` to compile and link for the simulator (task 1).
The Xcode app itself hasn't been built yet: it needs CocoaPods and `GoogleService-Info.plist`.

## 0. One-time setup
- [x] Install Xcode, `brew install xcodegen cocoapods`, and JDK 17 (JDK 21 also runs the build).
      Installing Homebrew can point `xcode-select` at the Command Line Tools, which breaks
      `simctl` and Xcode builds from the terminal. Switch back with
      `sudo xcode-select -s /Applications/Xcode.app/Contents/Developer`.
- [x] In the Firebase console, add the iOS app `com.ovasta.logisticsapp` and put its
      `GoogleService-Info.plist` in `iosApp/iosApp/`; git ignores it.
- [ ] Upload the APNs auth key to Firebase (Project settings ▸ Cloud Messaging).
- [x] In `iosApp/Podfile`, pin the Firebase pods to the Firebase iOS SDK version that GitLive
      2.7.0 was built against: `~> 11.8.0` (`firebase-cocoapods` in GitLive's
      `libs.versions.toml`). Unpinned, CocoaPods would pick 12.x.
- [x] Run `cd iosApp && xcodegen && pod install` and open `iosApp.xcworkspace`. `Podfile.lock`
      is committed, so every Mac gets the same pods.
- [x] 1024px app icon in `Assets.xcassets/AppIcon.appiconset`, rendered from the vector
      `logo.xml` on white, like the Android launcher icon; opaque, as App Store Connect requires.
      Xcode generates the smaller sizes. Signing is Automatic for now (team `H8X427WWQW`);
      fastlane/match comes in Phase 6.
- [x] Vector drawables in `composeResources` must use literal colors. Thirteen icons used
      `@android:color/white|black`, which Android resolves but the iOS vector parser rejects
      (`Invalid color value`), crashing Home on iOS right after login.
- [ ] Simulators: Apple Silicon only. There is no `iosX64` target, because JetBrains
      navigation3 isn't published for it.

## 1. Compile the iOS code written without a compiler
✅ `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64` builds. What it took:
- Kotlin 2.2.20 → 2.3.20. The iOS klibs of JetBrains navigation3 1.1.2 are built with 2.3.20,
  and Kotlin/Native 2.2.20 skips them ("incompatible ABI version"). Android builds with the older
  Kotlin anyway, so only an iOS build shows it. Kotlin 2.3 also makes `kotlinOptions { jvmTarget }`
  an error, so `:androidApp` sets it through `compilerOptions`.
- `DataTypeExt.ios.kt`: Kotlin/Native imports the rounding mode as `NSRoundingMode.NSRoundPlain`.
- `FirestoreExt.ios.kt`: GitLive's `ios` accessor needs `@OptIn(ExperimentalForeignApi::class)`.
- `sharedKit` is a static framework. Linked as a dynamic one it fails with
  `framework 'FirebaseCore' not found`, because the Firebase frameworks only exist in the app's
  pods. The seller app never hit this: it doesn't use Firestore or Auth on iOS.
- `gradlew` is executable in git (mode 755). It was committed as 644, so `./gradlew`, and with it
  the Xcode build phase that runs `embedAndSignAppleFrameworkForXcode`, failed with "permission
  denied".
- `DimensExtTest` (commonTest) uses `kotlin.test` instead of JUnit, which only exists on the JVM.
- `project.yml` sets `TARGETED_DEVICE_FAMILY: "1"` (iPhone only). xcodegen's default, iPhone and
  iPad, would mean iPad review and iPad screenshots.

These files were written on Windows, where iOS targets don't build. They compile now, but
none has run yet:

| File (`shared/src/iosMain/kotlin/com/ovasta/logisticsapp/`) | What it does |
|---|---|
| `base/PlatformAction.ios.kt` | tel:, Google/Apple Maps, wa.me, settings URL, idle timer, language-change notification |
| `base/ext/DataTypeExt.ios.kt` | `formatDecimal` with `NSDecimalNumber` (half-up) |
| `base/ext/NumberFormatExt.ios.kt` | `formatGrouped`, `formatMonthYear` with Foundation formatters |
| `base/ext/ToastEventHandler.ios.kt` | sends toasts to `IosToaster`, shown by `IosToastHost` (task 5) |
| `base/platform/ImagePicker.ios.kt` | PHPicker gallery, UIImagePickerController camera (task 4) |
| `base/platform/PlatformUi.ios.kt` | uptime clock, smallest screen width, no dynamic color |
| `data/remote/FirestoreExt.ios.kt` | `received_at` presence (NSNull counts as absent) |
| `data/remote/IosHttpEngine.kt` | Ktor Darwin engine |
| `data/setting/data/datastore/FileSessionStore.kt` | session JSON in Application Support, protected until first unlock |
| `shared/MainViewController.kt`, `shared/Platform.ios.kt` | placeholder screen |

- [ ] Run the shared tests on iOS: `./gradlew :shared:iosSimulatorArm64Test`. The tests
      compile, but the test executable fails to link with `framework 'FirebaseCore' not found`.
      Unlike the framework, it can't leave Firebase to Xcode. It needs the Firebase frameworks on
      its linker path (for example `linkerOpts("-F<dir>")` on the test binary, pointing at
      `iosApp/Pods` after `pod install`), or CI skips this task and builds the app instead.

## 2. Koin on iOS, then show the real app
✅ Written and linked (2026-11-04); not run yet, which needs the pods and
`GoogleService-Info.plist` from task 0. `initKoin()` in `shared/KoinIos.kt` starts the shared
modules with these iOS bindings, one for every type in `KoinModulesTest.platformBindings`:

| Binding | iOS implementation |
|---|---|
| `HttpClientEngine` | `createIosHttpEngine()` |
| `NetworkErrorMessages` | `IosNetworkErrorMessages`: the Res strings, loaded at start and on every new Compose view (`getString` is suspend), English until loaded |
| `SessionStore` | `FileSessionStore()` |
| `PushTokenProvider` | `PushTokenBridge.token`, which the AppDelegate sets (task 3) |
| `TrackingKeepAlive` | `IosTrackingKeepAlive` (task 6) |
| `Logger` | `println`, debug builds only, as on Android |
| `OrderAlarm` | `IosOrderAlarm`: `AVAudioPlayer` looping `new_order_alert.caf`, session category `.playback` |
| `DeviceLocation` | `IosDeviceLocation`: `requestLocation()` with a 10 s timeout, `locationServicesEnabled()`, "When In Use" status |
| `SeenTaskStore` | `UserDefaultsSeenTaskStore`, key `seen_task_ids` |
| `LocationTrackingSwitch` | stops tracking through `IHomeRepository`, as on Android |
| `AppLanguageStore` | `UserDefaultsLanguageStore`: `userLanguageKey` plus `AppleLanguages` (the seller app's `LanguageApplier`) |

- [x] `initKoin()` runs `SessionHeaderCache.initialize(sessionStore)` before anything can send
      a request, so the saved token goes out after a relaunch. (Android starts it in the
      background, so its first request can race it.)
- [x] `MainViewController()` shows `App()`. It applies the saved language (Arabic by default),
      sets RTL for Arabic, and asks for location permission (task 7).
- [x] The AppDelegate calls `KoinIosKt.doInitKoin()` right after `FirebaseApp.configure()`.
- [x] `ContentView` builds a new `ComposeView` on `LANGUAGE_CHANGED_NOTIFICATION`.
- [x] First simulator run (2026-11-04): the app builds with the pods, asks for location, and
      shows Login in Arabic, right to left. It first crashed at launch with
      `CompositionLocal LocalHostDefaultProvider not present`, from Navigation3's back handler:
      navigation3 1.1.2 lifts the Compose runtime to 1.11 while Compose Multiplatform UI was
      1.10.3. Fixed by moving Compose Multiplatform to 1.11.1. Android wasn't affected, because
      androidx Compose aligns runtime and UI (both 1.11.2).
- [x] Logged in (test account): Home loads in Arabic, online status restores on launch, and
      the statistics and available-orders cards show.
- [x] New-order alert (2026-11-04): the flash overlay and alarm ran but the sheet stayed hidden,
      because `NewDeliveryTaskBottomSheet` used `confirmValueChange = { false }`, which also
      refuses the sheet's own opening. Now it refuses only `Hidden`, so it still can't be swiped
      or tapped away. Checked: the sheet shows the order, fees, Accept and the 30 s countdown.
- [ ] TaskDetails, Profile, wallet, charge and a language switch.

## 3. Push and the custom sound
- [x] `iosApp/iosApp/new_order_alert.caf`, converted with
      `afconvert androidApp/src/main/res/raw/new_order_alert.mp3 iosApp/iosApp/new_order_alert.caf -d ima4 -f caff -v`.
      It's 10 s, within the 30 s limit. Optionally pad it to about 25 s for an alarm-like push.
- [ ] Written on Windows (2026-12-01) in `AppDelegate.swift` and `IosPush.kt`, not compiled or
      run yet. Build it on the Mac and check each item on a device:
  - [ ] permission and `registerForRemoteNotifications`, with the APNs token passed to `Messaging`
  - [ ] the FCM token passed into Kotlin through `IosPush.shared.onFcmToken(token:)`, which sets
        `PushTokenBridge.token` for `PushTokenProvider` and uploads it with
        `SettingsRepository.updateFcmToken` when it differs from the saved one
  - [ ] `willPresent` returns `[.banner, .list, .sound]`. Optionally just `[.banner]` while Home's
        in-app alarm is playing
  - [ ] `didReceive` calls `IosPush.shared.onNotificationTapped(type:orderId:)` with the push's
        `data["type"]` and `data["order_id"]`. `PendingDeepLink` maps it to a screen: an order,
        or for internal couriers Violations (`violation`, `appeal_decision`), Leave requests
        (`leave_decision`), My Work (`tier_change`) and Wallet (`withdrawal`). A `new_order`
        only opens the app.
  - [ ] At launch the Messaging delegate reports the current token, so a logged-in driver whose
        token was never uploaded gets it uploaded (Android's `checkAndSendFcmToken()`).
- [ ] Xcode capabilities: Push Notifications, Background Modes (location, remote notifications),
      Time Sensitive Notifications. `iosApp.entitlements` already declares these.
- [ ] Backend: new-order pushes send `apns.payload.aps.sound = "new_order_alert.caf"` and
      `interruption-level: "time-sensitive"`, plus `data.type` and `data.order_id`. The full
      payload is in the plan doc.
- [ ] Backend: violation pushes (`data.type = "violation"`) send `aps.sound = "violation_alert.caf"`
      and `android.notification.channel_id = "violation_channel"`. In the foreground
      `willPresent` already plays `violation_alert.caf` for them.

## 4. Image picker
`ImagePicker.ios.kt` replaces the placeholder:
- [x] `PHPickerViewController` (images, one photo; no photo library permission needed) for the
      gallery and `UIImagePickerController` for the camera, presented from the top view
      controller above the screen's `LocalUIViewController`. UIKit holds picker delegates
      weakly, so the picker keeps the open one alive.
- [x] No camera (the simulator): `capturePhoto()` shows the `camera_not_available` toast instead
      of presenting the picker, which would throw.
- [x] `ImageCompression.ios.kt` redraws the photo upright at up to 1600 px and encodes it with
      `UIImageJPEGRepresentation`, lowering the quality (80 → 60) and then the size until the
      result is under `maxBytes`, as `compressImageToJpeg` does on Android. It runs on
      `Dispatchers.Default`.
- [x] Simulator (2026-11-12): a photo picked from the gallery in the top-up sheet shows in the
      sheet, and Camera shows the toast instead of crashing. Test with the top-up sheet: in order
      details, picking a photo uploads it right away.
- [ ] On a device: camera capture, and the camera permission prompt.
- [x] Product images in order details: Coil only downloads URLs with a network module, and
      `:androidApp` adds the OkHttp one, so iOS loaded none. `:shared`'s iosMain now adds
      `coil-network-ktor3` (Darwin engine). Simulator (2026-11-12): order #356244's product
      images load from `sfo2.digitaloceanspaces.com` (HTTPS, no ATS exception needed).

## 5. In-app toast
iOS has no system toast; `base/ext/IosToast.kt` shows `ToastMsg` instead.
- [x] `IosToaster.show()` queues messages; `IosToastHost`, over `App()` in `MainViewController`,
      shows them one at a time for 2 s (Android's `LENGTH_SHORT`) with a fade. It sits 60.sdp
      above the bottom bar, where Home shows its own toast, and above the keyboard.
- [x] Each toast gets a new non-focusable `Popup`, so its layer is created above any dialog or
      sheet already open. It's only as wide as its text, so taps beside it reach the screen.
- [x] `rememberPlatformToaster()` uses it. It used to log with `NSLog("Toast: %@", message)`,
      which hung the main thread on every toast (the freeze after confirming a pickup):
      Kotlin/Native passes a `String` through C varargs as a Kotlin object, not an `NSString`.
      Never pass Kotlin strings as `NSLog` format arguments.
- [x] `PlatformAction.ios.kt` shows Android's messages: no phone or point → "not available",
      no digits for WhatsApp → "phone number not available", and a failed open → the maps or
      WhatsApp error.
- [x] Simulator (2026-11-12): toasts show on Home and Profile, over the confirm-delivery dialog,
      and a tap beside one reaches the button under it. The "not available" toasts weren't
      triggered: they come from order details, and the test account had no order without a
      phone or point.
- [x] Calls did nothing on iOS: `open()` asked `canOpenURL`, which refuses `tel:` because
      Info.plist's `LSApplicationQueriesSchemes` lists only `comgooglemaps` ("This app is not
      allowed to query for scheme tel"). `Call` now strips the number to digits with an optional
      leading `+` and calls `openURL` directly, which needs no declaration. iOS asks
      "Call <number>?" first, like Android's `ACTION_DIAL`. If nothing opens it (no Phone app, as
      on the simulator), it shows the `calls_not_available` toast.
- [x] The app task card's Call button sent `OpenContactBottomSheet`, whose sheet was deleted in
      c9484ca (5f4f33d brought the call back), so it did nothing on Android or iOS. It sends
      `CallRetailer` with the client's phone again (`TasksContent.kt`).
- [x] Simulator (2026-11-12): the order card's sender and receiver icons, the app task card's
      Call button and the Call button in order details all open `tel:` with the right number;
      the simulator can't (LaunchServices error 115) and shows the toast. The real call prompt
      is in task 10.

## 6. Location tracking
The shared half is done (task 6 on Windows):
- `LocationTracker.track(fixes)` does the 10 m filter, the Firestore write with its 15 s
  timeout, and the reports to `LocationTrackingMonitor` (covered by `LocationTrackerTest`).
- `HomeRepository` is in `trackingModule`. Its start and stop go to the platform's
  `TrackingKeepAlive`, which on Android starts and stops `LocationTrackerService`.

On iOS (`base/platform/IosLocation.kt`, written with task 2 and not run yet):
- [x] `IosTrackingKeepAlive` runs `CLLocationManager` and passes its fixes to
      `LocationTracker.track(...)` in a coroutine. `stop()` cancels that coroutine and calls
      `LocationTrackingMonitor.onTrackingStopped()`. It gets `LocationTracker` lazily, because
      `LocationTracker` → `IHomeRepository` → `TrackingKeepAlive` would otherwise be a cycle.
- [x] `CLLocationManager` settings:
  - [x] `desiredAccuracy = kCLLocationAccuracyBest`, `distanceFilter = 10.0`, `activityType = automotiveNavigation`
  - [x] `allowsBackgroundLocationUpdates = true`, `pausesLocationUpdatesAutomatically = false`, `showsBackgroundLocationIndicator = true`
  - [x] "When In Use" permission only; tracking starts from Home, so while the app is in the foreground
- [x] Stationary drivers: with `distanceFilter = 10`, iOS sends no fixes while the phone isn't
      moving, and the monitor blocks order actions after 60 s without a fix. When the last fix is
      30 s old, it is passed on again. That refreshes the monitor; `LocationTracker` doesn't write
      it, since it hasn't moved 10 m (as on Android). Android needs nothing here: its fused fixes
      keep arriving every 10 s while stationary.
- [x] Simulator check (2026-11-04), with a temporary log in `LocationTracker`: a simulated drive
      gave 45 fixes in 90 s and 44 Firestore writes, none failed. In the background and not
      moving, the 30 s re-send kept fixes coming without extra writes.
- [ ] Device test in task 10 (locked phone, real movement, the blue location indicator).
- [ ] Show a one-time hint: "Don't close the app while online". Force-quitting stops tracking
      until the next launch.

## 7. Permission requests
Android asks for location (fine and coarse) and notifications in `MainActivity` at every
launch. iOS needs the same, so nothing works on first launch before the driver goes online:
- [x] At launch: `requestWhenInUseAuthorization()` when the permission was never asked
      (`MainViewController()`). Without it, Settings has no location switch for the app.
- [ ] The notification request from task 3.
- [ ] Camera: ask when the camera opens (task 4). The usage string is in `Info.plist` already.
      The gallery needs no permission: `PHPickerViewController` runs outside the app and only
      returns the photos the driver picks.
- [ ] If location is denied, `LocationBlockedDialog` already offers the Settings button through
      `PlatformAction.OpenAppSettings`.

## 8. Crashlytics and the privacy manifest
- [ ] Crashlytics user info: Android sets the user id, name and district from
      `CrashlyticsUserInfoUseCase`. Add the same on iOS through a Kotlin → Swift bridge, the
      seller app's `CrashlyticsBridge` pattern.
- [ ] Add the Crashlytics `run` script build phase to `project.yml` so dSYMs are uploaded;
      without it, iOS crash reports aren't symbolicated.
- [ ] Add `iosApp/iosApp/PrivacyInfo.xcprivacy`, which App Store Connect requires. Declare the
      required-reason APIs:
  - `NSPrivacyAccessedAPICategoryUserDefaults` (CA92.1): language, seen orders
  - `NSPrivacyAccessedAPICategorySystemBootTime` (35F9.1): `elapsedRealtimeMillis` uses the uptime
  - `NSPrivacyAccessedAPICategoryFileTimestamp` (C617.1), if Ktor or the session file reads it

  Also list the collected data types: precise location, user ID, phone number, crash data.
  The Firebase pods ship their own manifests.

## 9. App Store submission
- [ ] Review notes: drivers share their location only while online, for dispatch and delivery
      tracking (Guideline 2.5.4). Add a demo driver account that can go online.
- [ ] TestFlight with a few drivers first.

## 10. Test on a real device
These don't work fully on the simulator:
- [ ] Go online, lock the phone, and move for 15 minutes. Firestore `online_drivers` must keep
      updating, and the blue location pill must show.
- [ ] Send the push payload to the app while it's killed, in the background, in the foreground,
      with the silent switch on, and in a Focus mode. Check the sound and that tapping opens
      the order.
- [ ] Check the in-app alarm loops on Home, and run through login, orders, photos, wallet,
      language and logout.
- [ ] Tap each call button (order card sender and receiver, task card, order details): iOS must
      ask "Call <number>?" with the right number, and Cancel must leave the app as it was.
