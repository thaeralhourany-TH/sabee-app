# تمارين العصب السابع — تطبيق أندرويد

## طريقة 1: Android Studio
1. نزّل Android Studio وافتح مجلد SabeeApp (File > Open).
2. استنى الـ Gradle Sync يخلص.
3. وصّل الموبايل (فعّل USB debugging) واكبس Run ▶، أو Build > Build APK(s).
4. ملف الـ APK بيطلع في: app/build/outputs/apk/debug/app-debug.apk

## طريقة 2: بدون Android Studio (GitHub)
ارفع المجلد على GitHub repo، بيشتغل Actions لحاله وبيطلعلك APK جاهز تحت Actions > Build APK > Artifacts.

## تعديل التمارين
كل التمارين والنصوص موجودة في app/src/main/assets/index.html (المصفوفة EX).

## نسخة الآيفون (iOS)
- المشروع في مجلد `ios/`. افتح `ios/PHYSIOBOSS.xcodeproj` على ماك بـ Xcode، اختار حساب Apple تبعك من Signing & Capabilities، ووصّل الآيفون واكبس Run.
- بدون ماك: GitHub بيبني ملف `PHYSIOBOSS-unsigned.ipa` تحت Actions > Build iOS > Artifacts، وبتنزّله على الآيفون من ويندوز ببرنامج Sideloadly باستعمال Apple ID (الحساب المجاني بيحتاج إعادة تثبيت كل 7 أيام).
