# HOME STOCK

اپ اندروید موجودی خانه. نقش‌ها از اسکلت تیم فلاح تایر آمده و برای این اپ بومی شده است.

| نقش | کار در این ریپو | خروجی |
|---|---|---|
| `designer` | رابط فارسی RTL، چیدمان موبایل، متن صفحه | `app/src/main/java/com/homestock/app/ui/`, `design/` |
| `backend` | Room، موجودی، بچ، لیست خرید، گزارش، اعلان | `app/src/main/java/com/homestock/app/data/`, `notifications/` |
| `browser` | نصب APK و کلیک فلوها روی دستگاه یا امولاتور | گزارش در چت |
| `image-generator` | آیکون اپ، فقط وقتی مالک شکل را تأیید کند | `app/src/main/res/` |

نقش‌های فروشگاه، هاست وردپرس، حقوقی و سئو برای این اپ محلی موضوعیت ندارند.

## قانون اسکیل

قبل از کار UI این‌ها با هم خوانده می‌شوند: `emil-design-eng`، `mobile-native`، `vibe-ui-suite`، `kashi-design`، `antislop`، `antislop-layoutmobile`. کامپوننت تازه `kashi-new-component` را هم لازم دارد. متن اسکیل‌ها در `skills/` است.

کار منطق، اگر اسکیل همان حوزه نباشد، نقش `backend` را اجرا می‌کند و گزارش نام نقش را می‌نویسد.

گزارش باید بگوید کدام اسکیل اعمال شد.
