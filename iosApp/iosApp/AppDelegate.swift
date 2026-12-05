import UIKit
import AudioToolbox
import os
import FirebaseCore
import FirebaseMessaging
import UserNotifications
import sharedKit

class AppDelegate: NSObject, UIApplicationDelegate {

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        // GoogleService-Info.plist comes from the Firebase console (iOS app com.ovasta.logisticsapp)
        // and is not committed, like androidApp/google-services.json
        let isFirebaseConfigured = Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil
        if isFirebaseConfigured {
            FirebaseApp.configure()
        } else {
            print("GoogleService-Info.plist is missing, so Firebase is not configured")
        }
        // After Firebase, before the first screen. Not in iOSApp.init(), which SwiftUI runs
        // before this method.
        KoinIosKt.doInitKoin()

        // Set before launch ends, so a tap that launched the app still reaches didReceive
        UNUserNotificationCenter.current().delegate = self
        if isFirebaseConfigured {
            // Messaging needs a configured FirebaseApp
            Messaging.messaging().delegate = self
            UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge]) { _, _ in }
            application.registerForRemoteNotifications()
        }
        return true
    }

    func application(
        _ application: UIApplication,
        didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data
    ) {
        Messaging.messaging().apnsToken = deviceToken
    }

    func application(
        _ application: UIApplication,
        didFailToRegisterForRemoteNotificationsWithError error: Error
    ) {
        print("Remote notifications unavailable: \(error)")
    }
}

extension AppDelegate: MessagingDelegate {
    // Called at every launch with the current token, and whenever it changes
    func messaging(_ messaging: Messaging, didReceiveRegistrationToken fcmToken: String?) {
        guard let token = fcmToken else { return }
        IosPush.shared.onFcmToken(token: token)
    }
}

extension AppDelegate: UNUserNotificationCenterDelegate {
    // A push while the app is open still shows, with its sound. A violation plays the violation
    // chime here, whatever sound its payload names; every other push keeps its own sound.
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        let type = notification.request.content.userInfo["type"] as? String
        if type == Self.violationType, let soundId = Self.violationSoundId {
            // Like a notification sound: plays with the ringer on, only vibrates on silent
            AudioServicesPlayAlertSound(soundId)
            Self.logPush("shown, app open", notification, note: "the app played violation_alert.caf")
            completionHandler([.banner, .list])
            return
        }
        Self.logPush("shown, app open", notification, note: "iOS plays aps.sound")
        completionHandler([.banner, .list, .sound])
    }

    private static let violationType = "violation"

    // violation_alert.caf in the app bundle, loaded once. In the background the push's
    // aps.sound ("violation_alert.caf", set by the backend) plays it instead.
    private static let violationSoundId: SystemSoundID? = {
        guard let url = Bundle.main.url(forResource: "violation_alert", withExtension: "caf") else { return nil }
        var soundId: SystemSoundID = 0
        let status = AudioServicesCreateSystemSoundID(url as CFURL, &soundId)
        return status == kAudioServicesNoError ? soundId : nil
    }()

    // A tap: the push's data says which screen to open (see PendingDeepLink)
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        // With the app closed nothing runs when a push arrives, so its payload is logged on the tap
        Self.logPush("tapped", response.notification, note: "if it arrived with the app closed or in the background, iOS played aps.sound")
        let data = response.notification.request.content.userInfo
        IosPush.shared.onNotificationTapped(
            type: data["type"] as? String,
            orderId: Self.stringValue(data["order_id"])
        )
        completionHandler()
    }

    private static let pushLogger = Logger(subsystem: "com.ovasta.logisticsapp", category: "PushLog")

    // Console lines (category PushLog, in Xcode or Console.app) to check what the backend sends
    // and which sound plays. aps.sound is a file name from the app bundle, "default" for the
    // phone's own sound, or absent for silence; a name the bundle lacks plays the default.
    private static func logPush(_ event: String, _ notification: UNNotification, note: String) {
        let userInfo = notification.request.content.userInfo
        let aps = userInfo["aps"] as? [String: Any]
        // A string, or a dictionary with "name" for critical alerts
        let sound = aps?["sound"] as? String ?? (aps?["sound"] as? [String: Any])?["name"] as? String
        let soundCheck: String
        switch sound {
        case nil: soundCheck = "none (silent)"
        case "default": soundCheck = "default (the phone's default sound)"
        case let name?:
            soundCheck = Bundle.main.path(forResource: name, ofType: nil) != nil
                ? "\(name) (in the app)"
                : "\(name) (MISSING from the app: the phone's default sound plays)"
        }
        let fields = userInfo.map { "\($0.key) = \($0.value)" }.sorted().joined(separator: "\n  ")
        pushLogger.notice("\(event, privacy: .public): aps.sound = \(soundCheck, privacy: .public); \(note, privacy: .public)\n  \(fields, privacy: .public)")
    }

    // FCM data values are strings, but a number is accepted too
    private static func stringValue(_ value: Any?) -> String? {
        if let string = value as? String { return string }
        if let number = value as? NSNumber { return number.stringValue }
        return nil
    }
}
