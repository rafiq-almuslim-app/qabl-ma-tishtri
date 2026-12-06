# قبل ما تشتري — Qabl Ma Tishtri

تطبيق أندرويد: تكتب ميزانيتك بالجنيه، يطلعلك أحسن موبايل تقدر تشتريه بأسعار السوق المصري الحقيقية.

- **النسخة الحالية:** 2.0 (versionCode 5)
- **الحزمة:** `com.moazy.qablamma`
- **الملف الجاهز:** `dist/qabl-ma-tishtri.apk` (موقّع، يتثبت على أي أندرويد 5.0+)
- **بيانات الأسعار:** 51 موبايل، 9 ماركات، بتاريخ 2026-12-05

## الشاشات
1. **الرئيسية** — خانة الميزانية، اختصارات سريعة (6 آلاف لـ 60 ألف)، اختيار اللي يهمك (متوازن / أداء وسرعة / مساحة كبيرة / 5G)، وزرار «اعرض أحسن اختيار»، وقائمة المفضلة.
2. **النتائج** — أحسن اختيار في كارت كبير + بدائل في نفس الميزانية، وترتيب حسب الأفضل / الأرخص / الأقوى / أكبر مساحة.
3. **التفاصيل** — صورة الموبايل، السعر وأرخص متجر، المواصفات، تقييمنا من 10، ومصدر السعر وتاريخه.

## الملفات اللي التطبيق بيقراها من النت
- `prices.json` في جذر الريبو (فرع `main`) — قائمة الأسعار. التطبيق بينزّلها أول ما يفتح، بيتحقق منها، بيخزّنها، ولو النت قطع بيرجع للنسخة اللي جوه الحزمة.
- `version.json` في جذر الريبو — آخر نسخة. لو `versionCode` فيها أكبر من اللي متثبت، التطبيق بيظهر شريط «فيه نسخة جديدة» بزرار تحميل.

اللينكات ثابتة في `Store.java`:
`https://raw.githubusercontent.com/rafiq-almuslim-app/qabl-ma-tishtri/main/prices.json`
`https://raw.githubusercontent.com/rafiq-almuslim-app/qabl-ma-tishtri/main/version.json`

## تحديث الأسعار (من غير APK جديد)
عدّل `prices.json` (`asof` = التاريخ، و`phones[]`: brand, model, ram, storage, price, net, q, src)
واعمل commit على `main`. كل تطبيق متثبت بياخد التحديث أول ما يتفتح.

## بناء نسخة جديدة
1. زوّد `android:versionCode` في `app/AndroidManifest.xml` و`VERSION_CODE` في `app/src/com/moazy/qablamma/Store.java`.
2. زوّد `versionCode` في `version.json`.
3. نزّل مفتاح التوقيع من الريبو الخاص `qabl-ma-tishtri-key` إلى `signing/ks.jks`.
4. `KS_PASS=... KEY_PASS=... JAVA_HOME=/path/to/jdk17 ANDROID_SDK=/path/to/android-sdk ./build.sh`
5. ارفع `dist/qabl-ma-tishtri.apk` في GitHub Release باسم الأصل `qabl-ma-tishtri.apk` عشان لينك
   `releases/latest/download/qabl-ma-tishtri.apk` يفضل دايماً على آخر نسخة.

## التوقيع
مفتاح التوقيع **مش** في الريبو العام، والباسورد كمان مش هنا. الاتنين في الريبو الخاص
`rafiq-almuslim-app/qabl-ma-tishtri-key` (`ks.jks` + `NOTES.md`). أي بناء جديد لازم يتوقّع بنفس المفتاح،
وإلا مش هيتثبت فوق النسخة اللي على التليفون.

## الصور
الصور كلها مرسومة جوه التطبيق نفسه (`app/assets/phones/*.png` + `hero.png` + `icon-512.png`)،
فالتطبيق بيشتغل من غير نت ومن غير ما يحمّل صور من أي مكان.
