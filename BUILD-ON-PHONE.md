# بناء تطبيق Beity TV من الجوال

1. استخرج مجلد `BeityTV-Android` من ملف ZIP.
2. أنشئ مستودعًا جديدًا في GitHub باسم `BeityTV` واجعله Public أو Private.
3. ارفع **محتويات** مجلد `BeityTV-Android` إلى جذر المستودع (تأكد أن مجلد `.github` موجود وأن بداخله `workflows/build-apk.yml`).
4. افتح تبويب Actions في المستودع. إذا ظهرت رسالة تفعيل Actions ففعّلها.
5. افتح سير العمل `Build Beity TV APK` واضغط `Run workflow`، أو انتظر بدء البناء بعد رفع الملفات إلى الفرع `main`.
6. بعد نجاح البناء، افتح تشغيل Workflow الناجح، وانزل إلى Artifacts، ثم نزّل `BeityTV-debug-APK`.
7. فك ضغط ملف Artifact، وستجد `app-debug.apk`. افتحه على جهاز Android TV أو انقله إليه وثبّته.

ملاحظة: هذه نسخة Debug للتجربة، وليست إصدارًا منشورًا على Google Play. قد تحتاج إلى السماح بالتثبيت من هذا المصدر على جهازك.
