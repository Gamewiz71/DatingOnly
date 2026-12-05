# Dating Only v1.2
Unofficial native Android companion, not affiliated with Meta. Facebook Dating remains in Facebook itself. Direct routing (fb://dating / https://www.facebook.com/dating) is experimental and has not been device-tested. The original Facebook notification's tap action is reused when available. No network permission, credential collection, server, or persistent message history.

## Build
Android Studio: open this directory, sync, and build APK. Or use installed Gradle 8.9, JDK 17, Android SDK 35: gradle :app:assembleDebug. The included GitHub Actions workflow builds an artifact named DatingOnly-v1.2.apk when pushed to a repository with Actions enabled. No Gradle wrapper binary included.

## Setup
Install APK and official Facebook app. Open Dating Only, enable notification access and alerts. Android may restrict notification access for sideloaded apps: in Android App info for Dating Only, use the overflow menu > Allow restricted settings if available, and then enable notification access again. This is a broad Android permission; the listener immediately ignores all packages except official Facebook. Test alert checks only this app's alert channel. A real Dating notification is needed to verify detection and tap routing. Enable direct launch if desired; long-press launcher icon for Settings.

Alerts are forwarded only for explicit Dating text or a Dating channel, or an exact user-supplied Facebook channel ID. Generic Facebook notifications may be missed; original notifications remain visible and may also sound. If Facebook notifications are disabled or Facebook never sends an event, the companion cannot retrieve it. No polling or separate dating UI.

## Version 1.1
Redesigned dashboard, new launcher icon, contextual permission controls, accessible switches and expandable advanced settings. Notification filtering is unchanged. Independent debug builds may use different signing keys; uninstall an older incompatible build before installing and regrant permissions.

## Version 1.2
Replaced launcher and round launcher icons with adaptive resources, added a themed monochrome layer for Android 13+, a legacy fallback, and a separate notification silhouette and Settings shortcut icon. The existing dashboard and notification forwarding behavior are unchanged. Samsung launcher rendering still requires on-device verification.
