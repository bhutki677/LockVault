# LockVault — Real APK Build Guide (हिंदी)

Ye guide batata hai ki **koi bhi** apne computer par LockVault ka **real .apk file** kaise banaye, jise wo aage kisi ko bhi **link se download + install** karwa sake.

> Play Store / App Store की ज़रूरत नहीं। बस एक बार APK बनाओ, upload करो, link शेयर करो।

---

## भाग 1 — अपने computer पर APK बनाना (केवल 1 बार)

### ज़रूरी चीज़ें
- Windows / Mac / Linux computer
- Internet connection

### Step 1 — Android Studio install करो (free)
1. Browser खोलो → **https://developer.android.com/studio**
2. **Download Android Studio** button दबाओ → अपने OS (Windows/Mac/Linux) के लिए download करो
3. Install करो (default options ठीक हैं)। Install में 5–10 मिनट लग सकते हैं।
4. पहली बार खोलो → Setup wizard चलेगा → सब **Next / Finish** दबाओ।

### Step 2 — LockVault project download करो
1. यह link खोलो: **https://github.com/bhutki677/LockVault**
2. हरे **Code** button पर click करो → **Download ZIP**
3. ZIP file को अपने Desktop / Documents पर **extract** (unzip) करो
   - नाम होगा जैसे: `LockVault-main` (याद रखो कहाँ है)

### Step 3 — Project Android Studio में खोलो
1. Android Studio खोलो
2. **Open** button दबाओ → वो `LockVault-main` folder चुनो
   - (जिस folder के अंदर `settings.gradle.kts` और `app` folder है — वो चुनो)
3. **OK** दबाओ
4. **Gradle sync** शुरू होगा (नीचे progress दिखेगा) → **पहली बार में 2–10 मिनट** लग सकते हैं (कुछ downloads होते हैं)। Wait करो, रुको मत।

### Step 4 — APK बनाओ
1. जब sync complete हो जाए (नीचे green ✓ / "Gradle sync finished")
2. ऊपर menu से **Build → Build Bundle(s) / APK(s) → Build APK(s)** दबाओ
3. नीचे notification आएगा: **"APK(s) generated successfully"** → उस पर click करो या **locate** दबाओ
4. File path दिखेगा जैसे:
   `LockVault-main\app\build\outputs\apk\debug\app-debug.apk`
5. इस **app-debug.apk** file को कहीं safe रखो (Desktop पर copy कर लो)

> 🎉 **बस! तुम्हारे पास real APK है।**

---

## भाग 2 — APK को link से शेयर करना

तुम्हारे पास कोई भी एक cloud service use करके **permanent download link** बनाओ:

### Option A — GitHub Release (सबसे अच्छा, permanent)
1. https://github.com/bhutki677/LockVault खोलो → **Releases** (right side) → **Draft a new release**
2. **Choose a tag** → create new tag (जैसे `v1.0`)
3. Title: `LockVault v1.0`
4. नीचे **attach binaries** → अपनी `app-debug.apk` file attach करो
5. **Publish release** दबाओ
6. अब हर किसी को **release link** भेजो — वहाँ से APK एक click में download

### Option B — Google Drive
1. https://drive.google.com → **New → File upload** → `app-debug.apk` upload करो
2. उस file पर right-click → **Share** → **Anyone with the link** → copy link

### Option C — MediaFire / Dropbox
1. www.mediafire.com (free) → upload `app-debug.apk` → link copy करो

---

## भाग 3 — जो download करेगा उसे कैसे install करना है

जब कोई आपका link खोलेगा और **app-debug.apk** download कर लेगा:

1. Phone (Android) पर downloaded `.apk` file पर **tap** करो
2. Android पूछेगा: **"Allow install from this source?"** (Chrome / Files) → **Allow** दबाओ
3. **Install** दबाओ
4. App install हो जाएगा → **Open** दबाओ
5. 📱 **LockVault** icon phone पर दिखेगा — बस!

> Note: यह सामान्य Android behaviour है ("Install unknown apps" permission)। कोई app जो App Store से नहीं है उसे यही कहते हैं।

---

## ज़रूरी / सावधानी
- **पहली बार install** हमेशा "unknown source" अनुमति माँगता है — यह normal है, app safe है।
- App open करते ही settings पूछेगा: **Usage Access** और **Draw over other apps** — दोनों allow करो, तभी app-locker काम करेगा।
- यह **real APK** है — कहीं भी बिना Google/Play Console के million लोगों को भेज सकते हो।

---

## अगर build में error आए तो
- **Gradle sync slow/fail:** इंटरनेट check करो, Android Studio update करो, फिर **File → Sync Project with Gradle Files**।
- **APK not found:** नीचे „Build" tab देखो — "APK(s) generated successfully" पर click।
- कोई भी error का **screenshot** ले कर team को भेजो — हम fix कर देंगे।
