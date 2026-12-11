# IP Viewer (Android)

یک اپ اندروید ساده که به محض باز شدن، سایت `https://ip.me` را داخل WebView بارگذاری می‌کند.

## ویژگی‌ها
- بارگذاری خودکار `https://ip.me` هنگام اجرای برنامه
- نوار پیشرفت هنگام لود صفحه
- نمایش پیام خطا در صورت مشکل در اتصال/بارگذاری
- پشتیبانی از دکمه Back برای برگشت داخل WebView
- حفظ وضعیت WebView هنگام چرخش صفحه

## ساختار مهم پروژه
- `app/src/main/java/com/example/ipviewer/MainActivity.java` — منطق اصلی و بارگذاری سایت
- `app/src/main/res/layout/activity_main.xml` — رابط کاربری (WebView)
- `app/src/main/AndroidManifest.xml` — مجوز اینترنت و تنظیمات اپ

## اجرای پروژه
1. پروژه را در **Android Studio** باز کنید.
2. صبر کنید Gradle Sync انجام شود.
3. یک دستگاه/امولاتور اندروید انتخاب کنید و **Run** بزنید.

### ساخت از خط فرمان (اختیاری)
اگر Android SDK و JDK نصب دارید:

```bat
gradlew.bat assembleDebug
```

خروجی APK در مسیر زیر ساخته می‌شود:

`app/build/outputs/apk/debug/app-debug.apk`

## پیش‌نیازها
- Android Studio (پیشنهادی) یا Android SDK + JDK 17
- اینترنت برای دریافت وابستگی‌ها و همچنین لود شدن `ip.me`
