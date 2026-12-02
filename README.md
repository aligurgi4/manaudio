# MANAUDIO
<img width="1672" height="941" alt="MANAUDIO_ Minimal Music in Monochrome" src="https://github.com/user-attachments/assets/f1892706-a94f-4c3a-a32c-2b685b0744c8" />

**A minimal, customizable music player for Android.**  
**یک موزیک‌پلیر مینیمال و قابل‌شخصی‌سازی برای اندروید.**

MANAUDIO is a local music player project by **MANACODE**, built with Kotlin and Jetpack Compose. It aims to provide a clean listening experience with a monochrome interface, useful playback controls, and visual customization.

مان‌آدیو یک پروژه‌ی موزیک‌پلیر محلی از تیم **MANACODE** است که با Kotlin و Jetpack Compose توسعه داده می‌شود. هدف آن ارائه‌ی تجربه‌ای ساده و دلنشین برای گوش‌دادن به موسیقی، با رابط کاربری تک‌رنگ، کنترل‌های کاربردی و قابلیت‌های شخصی‌سازی بصری است.

> **Project status:** MANAUDIO is currently under active development. Features and behavior may change, and the project has not yet reached a stable release.
>
> **وضعیت پروژه:** MANAUDIO همچنان در حال توسعه است. ممکن است قابلیت‌ها و عملکرد برنامه تغییر کنند و پروژه هنوز به نسخه‌ی پایدار نرسیده است.

---

## Features | قابلیت‌ها

### English

- Local music playback
- Music library and playback controls
- Queue and favorites
- Mini player
- Cava-inspired audio visualizer
- Mini Cava visualizer toggle
- Equalizer and sleep timer
- Dark and light themes
- Personalization options for appearance and motion
- Customizable visualizer styles and accent colors
- English and Persian interface support

Some features may still be evolving as development continues.

### فارسی

- پخش موسیقی‌های محلی دستگاه
- کتابخانه‌ی موسیقی و کنترل‌های پخش
- صف پخش و علاقه‌مندی‌ها
- مینی‌پلیر
- ویژوالایزر صوتی الهام‌گرفته از Cava
- قابلیت فعال یا غیرفعال‌کردن Mini Cava
- اکولایزر و تایمر خواب
- پوسته‌ی تیره و روشن
- تنظیمات شخصی‌سازی ظاهر و انیمیشن‌ها
- قابلیت تغییر سبک ویژوالایزر و رنگ تأکیدی
- پشتیبانی از رابط کاربری فارسی و انگلیسی

برخی قابلیت‌ها ممکن است در جریان توسعه تغییر کنند یا تکمیل شوند.

---

## Screenshots | تصاویر برنامه

Screenshots will be added as the interface and release build are finalized.

با نهایی‌شدن رابط کاربری و نسخه‌ی انتشار، تصاویر برنامه در این بخش قرار خواهند گرفت.

---

## Building from source | ساخت از سورس

### Requirements | پیش‌نیازها

- Android SDK
- A compatible JDK
- Git

موارد موردنیاز:

- Android SDK
- نسخه‌ی سازگار از JDK
- Git

### Build a debug APK | ساخت نسخه‌ی دیباگ

Clone the repository:

مخزن را دریافت کنید:

```bash
git clone https://github.com/aligurgi4/manaudio.git
cd manaudio
```

Build the debug APK using the Gradle wrapper:

با استفاده از Gradle Wrapper نسخه‌ی دیباگ را بسازید:

```bash
./gradlew assembleDebug
```

The APK is normally generated at:

فایل APK معمولاً در مسیر زیر ساخته می‌شود:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Install it on a connected Android device:

برای نصب روی دستگاه اندرویدی متصل:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The first build may need to download Gradle and project dependencies.

در اولین بیلد ممکن است Gradle و وابستگی‌های پروژه دانلود شوند.

---

## Project status | وضعیت پروژه

### English

- MANAUDIO is free and open source.
- The project is still in development.
- There is currently no stable release.
- Release builds and distribution channels will be announced when ready.

### فارسی

- MANAUDIO یک پروژه‌ی رایگان و متن‌باز است.
- پروژه همچنان در حال توسعه است.
- در حال حاضر نسخه‌ی پایدار منتشر نشده است.
- نسخه‌های انتشار و روش‌های دریافت برنامه پس از آماده‌شدن اعلام خواهند شد.

---

## License | مجوز

MANAUDIO is licensed under the **Apache License 2.0**. See the [LICENSE](LICENSE) file for details.

MANAUDIO تحت مجوز **Apache License 2.0** منتشر می‌شود. برای جزئیات بیشتر، فایل [LICENSE](LICENSE) را مطالعه کنید.

---

## Contributing | مشارکت

Issues, suggestions, and contributions are welcome. Please open an issue to discuss a significant change before submitting a pull request.

از گزارش مشکلات، پیشنهادها و مشارکت در توسعه استقبال می‌کنیم. برای تغییرات مهم، بهتر است پیش از ارسال Pull Request یک Issue ایجاد کنید.

---

## About | درباره‌ی پروژه

Created by **MANACODE**.  
ساخته‌شده توسط تیم **MANACODE**.

Repository | مخزن پروژه:  
https://github.com/aligurgi4/manaudio
