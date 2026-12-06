# Lock Screen Widget

A tiny 1×1 Android home-screen widget that **turns the screen off** (exactly like pressing the power button). You can then **unlock with your fingerprint** as usual.

Built for a Pixel 10a on Android 17, but it works on any device running Android 9 or newer.

## Why does fingerprint unlock still work?

Many "lock screen" apps use the *device administrator* API (`DevicePolicyManager.lockNow()`). That forces a PIN/pattern/password on the next unlock and disables fingerprint.

This app instead uses an **accessibility service** that performs `GLOBAL_ACTION_LOCK_SCREEN`, which is the same as pressing the power button, so fingerprint unlock keeps working.

## Why does Android say it can "view and control the screen"?

When you enable **any** accessibility service, Android shows the same generic warning ("View and control screen" / "View and perform actions"). The system cannot tell what an individual app actually does, so the warning is always the same.

What this app really does:

- It **cannot read the screen**: the service is configured with `canRetrieveWindowContent="false"`.
- It **does not listen to anything**: `onAccessibilityEvent()` is empty.
- Its **only action** is calling `GLOBAL_ACTION_LOCK_SCREEN` when you tap the widget.
- It has **no Internet permission**, so it couldn't send data anywhere even if it wanted to.

The whole service is [`LockAccessibilityService.java`](app/src/main/java/com/perefv/lockscreenwidget/LockAccessibilityService.java), about 50 lines. Feel free to review it.

---

## 1. Get the APK

The APK is built by **GitHub Actions**. You don't need Android Studio or anything installed on your computer.

### Option A: download the latest build from this repo

1. Open the **[Actions](../../actions)** tab of this repository.
2. Open the latest successful (✅) run of the **Build APK** workflow.
3. At the bottom, under **Artifacts**, download `lock-screen-widget-apk` (you must be signed in to GitHub).
4. Unzip it: inside is `lock-screen-widget.apk`.

If there is a version in **[Releases](../../releases)**, you can download the `.apk` directly from there instead, with no zip and no sign-in.

### Option B: build it in your own GitHub account

1. Click **Fork** (top right) to copy the repo to your account.
2. In your fork, open **Actions** and, if asked, click *"I understand my workflows, go ahead and enable them"*.
3. Select the **Build APK** workflow → **Run workflow** → **Run workflow**.
4. When it finishes (about 1–3 minutes), download the artifact as in Option A.

### Option C: build it locally (optional)

You need JDK 17, the Android SDK and Gradle 8.14:

```bash
git clone https://github.com/perefv/lock-screen-widget.git
cd lock-screen-widget
gradle assembleDebug
# The APK ends up in app/build/outputs/apk/debug/app-debug.apk
```

### Publishing a release with the APK (repo owner)

```bash
git tag v0.1.0
git push origin v0.1.0
```

The workflow builds the app and attaches `lock-screen-widget.apk` to a new GitHub release.

---

## 2. Install the APK on your phone

1. Copy `lock-screen-widget.apk` to your phone (or download it directly with the phone's browser).
2. Open it from the **Files by Google** app and tap **Install**. Installing from *Files* tends to be less restricted than installing straight from Chrome.
3. If asked, allow **Install unknown apps** for that app (Files / Chrome).

### If the installation is blocked

Try these in order.

**a) Google Play Protect warning**

Tap **More details** (sometimes a small arrow) → **Install anyway**.

**b) No "Install anyway" option: temporarily turn off Play Protect**

1. Open the **Play Store** → tap your profile picture (top right) → **Play Protect**.
2. Tap the **gear icon** and turn off **Scan apps with Play Protect**.
3. Install the APK.
4. **Turn Play Protect back on** afterwards.

**c) You can't allow "Install unknown apps" at all: Advanced Protection**

If **Advanced Protection** is on, Android blocks installing apps from outside the Play Store. Check **Settings → Security & privacy → Advanced Protection** and turn it off to install this app. It also needs to stay off for the accessibility service (step 3) to work.

**d) The warning mentions an "unverified developer"**

Android is starting to require verified developers for sideloaded apps. To allow apps from unverified developers:

1. Go to **Settings → About phone** and tap **Build number** 7 times to enable Developer options.
2. Go to **Settings → System → Developer options → Apps from unverified developers** and turn on **Allow apps from unverified developers**.
3. Android asks you to restart, confirm with your fingerprint/PIN and **wait 24 hours**. The wait only happens once.

**e) Install over USB with ADB (bypasses all of the above)**

1. Enable **Developer options** (see step d.1) and turn on **USB debugging** inside them.
2. Install [Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools) on your computer.
3. Connect the phone by USB, accept the "Allow USB debugging?" prompt on the phone, and run:

```bash
adb install lock-screen-widget.apk
```

---

## 3. Enable the accessibility service

1. Open the **Lock Screen Widget** app and tap the button that opens the accessibility settings.
2. Go to **Downloaded apps** → **Lock Screen Widget** and turn it on.
3. Accept the system warning (see [why Android says it can view the screen](#why-does-android-say-it-can-view-and-control-the-screen)).
4. Go back to the app: it should say the service is enabled. You can test it with the "lock now" button.

### If the switch is greyed out ("Restricted setting")

Android restricts accessibility for apps installed from outside the Play Store. To lift the restriction:

1. First **try to enable the service once** in **Settings → Accessibility → Downloaded apps → Lock Screen Widget** and dismiss the *Restricted setting* dialog. This attempt is required, otherwise the option below doesn't appear.
2. Go to **Settings → Apps → See all apps → Lock Screen Widget**.
3. Tap the **⋮** menu (top right) → **Allow restricted settings** and confirm with your fingerprint/PIN.
4. Go back to **Settings → Accessibility → Lock Screen Widget** and turn it on.

### If the ⋮ menu or the option doesn't appear

- Check that **Advanced Protection** is off (**Settings → Security & privacy → Advanced Protection**). With it on, Android blocks accessibility services from apps that aren't accessibility tools.
- If you installed the APK from Chrome, uninstall it and reinstall it from the **Files by Google** app, then try again.

### Last resort: allow it over USB with ADB

With USB debugging enabled and the phone connected (see 2.e):

```bash
adb shell appops set com.perefv.lockscreenwidget ACCESS_RESTRICTED_SETTINGS allow
```

Then enable the service normally in **Settings → Accessibility**.

If that still doesn't work, this command enables the service directly:

```bash
adb shell settings put secure enabled_accessibility_services com.perefv.lockscreenwidget/.LockAccessibilityService
```

> ⚠️ This second command **replaces** any other accessibility services you have enabled. Only use it if you don't use any other ones.

---

## 4. Add the widget

1. Long-press an empty spot on your home screen → **Widgets**.
2. Find **Lock Screen Widget** and drag the lock button wherever you like.
3. Tap it: the screen turns off. Unlock with your fingerprint. 🎉

If tapping it shows a message asking you to enable the service in Accessibility settings, repeat step 3. Android sometimes disables the service after the app is updated.

---

## Updating to a new version

Every GitHub Actions build is signed with a different debug key, so to install a new version you must **uninstall the old one first**, then repeat steps 2–4.

## Uninstalling

**Settings → Apps → Lock Screen Widget → Uninstall**.

## Project structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/perefv/lockscreenwidget/
│   ├── LockWidgetProvider.java        # The widget: asks to lock when tapped
│   ├── LockAccessibilityService.java  # Performs GLOBAL_ACTION_LOCK_SCREEN
│   └── MainActivity.java              # Screen with instructions and status
└── res/                                # Layouts, icons and strings
.github/workflows/build.yml             # GitHub Actions build
```
