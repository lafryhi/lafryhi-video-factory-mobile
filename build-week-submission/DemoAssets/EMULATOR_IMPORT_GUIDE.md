# دليل استيراد DemoAssets إلى المحاكي

هذا الملف يشرح كيف تنقل مواد العرض إلى **محاكي Android فقط** قبل تسجيل الفيديو.

## السكربت المستخدم

- الملف: `build-week-submission/DemoAssets/PUSH_TO_EMULATOR.ps1`

## طريقة التشغيل

افتح PowerShell من جذر المشروع ثم شغّل:

```powershell
.\build-week-submission\DemoAssets\PUSH_TO_EMULATOR.ps1
```

إذا لزم الأمر يمكنك أيضًا استخدام:

```powershell
powershell -ExecutionPolicy Bypass -File .\build-week-submission\DemoAssets\PUSH_TO_EMULATOR.ps1
```

## كيف أتحقق من الصور في Photos

1. افتح تطبيق **Photos** داخل المحاكي.
2. انتقل إلى **Recents** أو أحدث العناصر.
3. ستجد الصور المنسوخة داخل:
   - `Download/LAFRYHI-Demo/Images`
4. إذا لم تظهر مباشرة، أعد فتح Photos بعد انتهاء السكربت.

## أين أجد الصوت والموسيقى

- التعليق الصوتي:
  - `Download/LAFRYHI-Demo/Audio`
  - الملف: `demo-voice.mp3`
- الموسيقى:
  - `Download/LAFRYHI-Demo/Music`
  - الملف: `demo-music.wav`

## مسار التصدير

- المجلد داخل المحاكي:
  - `Download/LAFRYHI-Demo/Export`
- المجلد يُنشأ فارغًا بواسطة السكربت.

## إذا كان الهاتف الحقيقي والمحاكي متصلين معًا

- السكربت يختار فقط الأجهزة التي يبدأ serial الخاص بها بـ `emulator-`.
- الهاتف الحقيقي يتم تجاهله بالكامل.
- إذا كان هناك أكثر من محاكي متصل، سيستخدم السكربت أول محاكي يكتشفه ويطبع ذلك بوضوح.

