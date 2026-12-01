import UIKit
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
    // A push while the app is open still shows, with its sound
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .list, .sound])
    }

    // A tap: the push's data says which screen to open (see PendingDeepLink)
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        let data = response.notification.request.content.userInfo
        IosPush.shared.onNotificationTapped(
            type: data["type"] as? String,
            orderId: Self.stringValue(data["order_id"])
        )
        completionHandler()
    }

    // FCM data values are strings, but a number is accepted too
    private static func stringValue(_ value: Any?) -> String? {
        if let string = value as? String { return string }
        if let number = value as? NSNumber { return number.stringValue }
        return nil
    }
}
