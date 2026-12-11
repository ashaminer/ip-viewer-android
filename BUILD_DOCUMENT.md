# سند ساخت اپلیکیشن IP Viewer

## 1) معرفی
**IP Viewer** یک اپلیکیشن اندرویدی سبک است که برای مشاهده سریع IP عمومی کاربر از طریق وب‌سایت‌های معتبر طراحی شده است. اپ با یک رابط ساده مبتنی بر `WebView` اجرا می‌شود و هنگام باز شدن، صفحه پیش‌فرض بررسی IP را بارگذاری می‌کند.

- **نام اپ:** IP Viewer
- **پلتفرم:** Android
- **زبان پیاده‌سازی:** Java
- **رابط کاربری:** WebView + Bottom Navigation + SwipeRefresh
- **مخزن:** https://github.com/ashaminer/ip-viewer-android

---

## 2) هدف اپ
هدف این اپ فراهم کردن دسترسی سریع به چند سرویس معتبر نمایش IP در یک محیط واحد است، بدون نیاز به باز کردن مرورگر و تایپ آدرس‌ها به صورت دستی.

---

## 3) ویژگی‌های نسخه‌های منتشرشده

### نسخه 1 (منتشرشده)
**Commit:** `beda662`  
**عنوان:** `Initial Android app: load ip.me on launch`

ویژگی‌ها:
- اجرای اپ و بارگذاری خودکار `https://ip.me`
- نمایش نوار پیشرفت هنگام لود صفحه
- نمایش پیام خطا در صورت مشکل اتصال/بارگذاری
- پشتیبانی از دکمه Back برای ناوبری داخل WebView
- حفظ وضعیت WebView هنگام چرخش صفحه

### نسخه 2 (منتشرشده)
**Commit:** `371213d`  
**عنوان:** `Fix bottom nav state restore and selection sync` (شامل تغییرات نسخه 2)

ویژگی‌ها:
- منوی پایین (Bottom Navigation) با 4 سرویس IP
- امکان رفرش صفحه با کشیدن انگشت از بالا به پایین (Pull-to-refresh)
- انتخاب مجدد تب فعال برای رفرش
- همگام‌سازی انتخاب تب با وضعیت صفحه

سایت‌های نسخه 2:
- `https://ip.me`
- `https://api.ipify.org`
- `https://ipinfo.io`
- `https://icanhazip.com`

### نسخه 3 (منتشرشده)
**Commit:** `88f7085`  
**عنوان:** `Add v3 menu: 3 IP sites and launchable installed apps`

ویژگی‌ها:
- جایگزینی تب‌های سایت IP با 3 سرویس درخواستی:
  - `https://whatismyipaddress.com/` (WhatIsMyIPAddress)
  - `https://www.whatismyip.com/` (WhatIsMyIP)
  - `https://ip.me`
- تب چهارم `Apps` با منوی کشویی عمودی
- امکان انتخاب اپ‌های نصب‌شده (لانچر) و افزودن آن‌ها به منو
- ذخیره اپ‌های اضافه‌شده برای استفاده‌های بعدی و اجرای سریع از همان منو
- حفظ قابلیت Pull-to-refresh و ناوبری Back داخل WebView

---

## 4) وضعیت فعلی توسعه
در حال حاضر تمام تغییرات درخواستی تا نسخه 3 منتشر شده‌اند و تغییر منتشرنشده‌ای در مخزن ثبت نشده است.

---

## 5) معماری و ساختار فنی

### ساختار اصلی پروژه
```text
app/
  src/main/
    AndroidManifest.xml
    java/com/example/ipviewer/MainActivity.java
    res/
      layout/activity_main.xml
      menu/bottom_nav_menu.xml
      color/nav_item_color.xml
      drawable/
      values/
.github/workflows/android.yml
```

### اجزای کلیدی
- **MainActivity.java**: منطق اصلی بارگذاری صفحات، مدیریت WebView، Pull-to-refresh، منوی پایین، و (در نسخه‌های بعدی) منوی اپ‌ها.
- **activity_main.xml**: چیدمان صفحه شامل ProgressBar، SwipeRefreshLayout، WebView، BottomNavigationView.
- **AndroidManifest.xml**: مجوزهای شبکه و تعریف Activity اصلی.
- **android.yml**: گردش کار GitHub Actions برای ساخت APK.

---

## 6) مجوزها و تنظیمات اندروید
مجوزهای استفاده‌شده:
- `android.permission.INTERNET`
- `android.permission.ACCESS_NETWORK_STATE`

تنظیمات مهم:
- `minSdk = 24`
- `targetSdk = 34`
- `compileSdk = 34`
- `Java 17`
- `usesCleartextTraffic = true` (برای سازگاری بهتر با برخی سایت‌ها)

---

## 7) وابستگی‌ها (Dependencies)
وابستگی‌های اصلی پروژه:
- `androidx.appcompat:appcompat:1.7.0`
- `com.google.android.material:material:1.12.0`
- `androidx.constraintlayout:constraintlayout:2.1.4`
- `androidx.webkit:webkit:1.11.0`
- `androidx.swiperefreshlayout:swiperefreshlayout:1.1.0`

---

## 8) پیش‌نیازهای ساخت (Build)
برای ساخت محلی:
- **JDK 17**
- **Android SDK** (Platform 34)
- ابزار خط فرمان Gradle Wrapper (موجود در پروژه)

برای ساخت ابری:
- مخزن GitHub + GitHub Actions (بدون نیاز به نصب Android Studio روی سیستم محلی)

---

## 9) روش ساخت APK

### روش A: ساخت با GitHub Actions (پیشنهادی)
1. تغییرات را روی شاخه `main` پوش کنید.
2. وارد صفحه Actions مخزن شوید:
   - `https://github.com/ashaminer/ip-viewer-android/actions`
3. ورک‌فلو **Build Android APK** را باز کنید.
4. آخرین Run (جدیدترین اجرا) را باز کنید.
5. پس از موفقیت (علامت سبز)، فایل **`app-debug-apk`** را از بخش **Artifacts** دانلود کنید.
6. فایل ZIP را استخراج کنید؛ خروجی نهایی:
   - `app-debug.apk`

### روش B: ساخت محلی (در صورت نصب پیش‌نیازها)
در ریشه پروژه:

```bat
gradlew.bat assembleDebug
```

خروجی APK:
```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 10) گردش کار انتشار (Release Workflow)
1. اعمال تغییرات کد
2. Commit با پیام مشخص
3. Push به `main`
4. اجرای خودکار GitHub Actions
5. دانلود Artifact نسخه جدید

نمونه دستورات Git:
```powershell
git add .
git commit -m "توضیح تغییرات"
git push origin main
```

---

## 11) نکات تست و پذیرش
چک‌لیست پیشنهادی قبل از انتشار:
- اپ بدون crash اجرا شود
- صفحه پیش‌فرض IP درست لود شود
- تب‌ها بین سایت‌ها به‌درستی جابه‌جا شوند
- Pull-to-refresh کار کند
- دکمه Back در WebView درست کار کند
- در حالت قطع اینترنت پیام خطا نمایش داده شود
- APK از GitHub Actions با موفقیت تولید شود

---

## 12) شناسه نسخه‌ها (برای جلوگیری از اشتباه دانلود)
از آنجا که نام Artifact ثابت است (`app-debug-apk`)، نسخه را با **زمان Run** و **Commit Message** تشخیص دهید:

- **نسخه 1:** `beda662` — `Initial Android app: load ip.me on launch`
- **نسخه 2:** `371213d` — `Fix bottom nav state restore and selection sync`
- **نسخه 3:** `88f7085` — `Add v3 menu: 3 IP sites and launchable installed apps`

پیشنهاد نام‌گذاری محلی بعد از دانلود:
- `IPViewer-v1.apk`
- `IPViewer-v2.apk`
- `IPViewer-v3.apk`
