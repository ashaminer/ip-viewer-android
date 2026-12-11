# خلاصه اپلیکیشن IP Viewer

## این اپ چیست؟
**IP Viewer** یک اپ اندرویدی ساده و سبک برای مشاهده سریع IP عمومی (Public IP) است. این اپ به جای مرورگر معمولی، چند سرویس معتبر نمایش IP را داخل یک WebView نمایش می‌دهد و کاربر می‌تواند بین آن‌ها سریع جابه‌جا شود.

## کاربرد اصلی
- مشاهده سریع آی‌پی اینترنت
- بررسی آی‌پی از طریق چند سایت معتبر بدون نیاز به تایپ آدرس
- استفاده سریع در زمان تست VPN/اینترنت/شبکه

## قابلیت‌های اصلی (نسخه فعلی)
- اجرای اپ و نمایش مستقیم صفحات بررسی IP
- منوی پایین برای دسترسی سریع به سایت‌ها
- سایت‌های موجود در منوی پایین:
  - `WhatIsMyIPAddress` (`https://whatismyipaddress.com/`)
  - `WhatIsMyIP` (`https://www.whatismyip.com/`)
  - `ip.me` (`https://ip.me`)
- تب چهارم **Apps** (منوی کشویی عمودی):
  - افزودن اپ‌های نصب‌شده گوشی به منو
  - ذخیره شدن اپ‌های اضافه‌شده
  - اجرای سریع اپ‌های ذخیره‌شده از داخل همین منو
- قابلیت **Pull-to-refresh** (رفرش با کشیدن صفحه به پایین)
- پشتیبانی از دکمه **Back** برای برگشت بین صفحات WebView
- نمایش پیام خطا در صورت مشکل اتصال/بارگذاری

## فناوری و ساختار
- پلتفرم: Android
- زبان: Java
- رابط کاربری: `WebView` + `BottomNavigationView` + `SwipeRefreshLayout`
- بیلد APK: از طریق GitHub Actions (Artifact با نام `app-debug-apk`)

## نسخه‌های منتشرشده (خلاصه)
- **v1 (`beda662`)**: نسخه اولیه با باز کردن `ip.me`
- **v2 (`371213d`)**: افزودن منوی پایین و Pull-to-refresh
- **v3 (`88f7085`)**: سه سایت درخواستی + منوی Apps برای افزودن/اجرای اپ‌های نصب‌شده

## لینک‌های مهم
- مخزن: https://github.com/ashaminer/ip-viewer-android
- سند ساخت: https://github.com/ashaminer/ip-viewer-android/blob/main/BUILD_DOCUMENT.md
- دانلود APK (آخرین اجرا): https://github.com/ashaminer/ip-viewer-android/actions/workflows/android.yml
