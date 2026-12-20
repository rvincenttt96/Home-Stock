# HOME STOCK

دفتر انبار خانه برای اندروید. موجودی، تاریخ انقضای هر نوبت خرید، لیست خرید و گزارش تغییر موجودی روی خود گوشی نگه داشته می‌شود.

توضیح کامل فارسی در [README_FA.md](README_FA.md) است.

## اجرا

به JDK 17 و Android SDK Platform 35 نیاز است. مسیر SDK را در `local.properties` بنویس. این فایل داخل گیت نیست.

```bash
./gradlew assembleDebug
```

فایل نصب آماده در `releases/home-stock-1.0.0-debug.apk` است. همین فایل را روی گوشی نصب کن.

اگر خودت ساختی، خروجی در `app/build/outputs/apk/debug/app-debug.apk` است. برای اجرا، گوشی یا شبیه‌ساز را وصل کن و پروژه را از Android Studio باز کن.

شناسه برنامه: `com.homestock.app`
