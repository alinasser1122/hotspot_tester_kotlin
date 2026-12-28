# Hotspot Card Tester — Kotlin / Jetpack Compose

نسخة أندرويد أصلية (Kotlin + Jetpack Compose) من تصميم تطبيق Flutter الموجود في `../hotspot_tester`
(الشاشتان: «إعدادات الاتصال» و«سجل العمليات»)، مع تنفيذ دورة اختبار حقيقية عبر HTTP.

## التشغيل
```bash
# من مجلد hotspot_tester_kotlin
./gradlew assembleDebug          # يبني APK للتطوير
./gradlew installDebug           # يثبّت على جهاز/محاكي متصل
```
أو افتح المجلد في Android Studio (Gradle Sync ثم Run).

- JDK 17+ (تم البناء بـ JDK 21) و Android SDK (compileSdk 35).
- AGP 8.7.3، Kotlin 2.0.21 (مع Compose Compiler Plugin)، Compose BOM 2024.12.01، Material 3،
  activity-compose 1.10.1، lifecycle 2.8.7، `minSdk 26`.

## البنية
```
app/src/main/java/com/hotspot/cardtester/
  MainActivity.kt                 نقطة الدخول (enableEdgeToEdge + setContent)
  model/LogModels.kt              ResultKind, LiveLogEntry, OperationEntry
  state/LabController.kt          الحالة المشتركة + مولّد أرقام الكروت + منفّذ دورة الاختبار
  net/HttpEngine.kt               عميل HTTP (HttpURLConnection): مهلة، بدون تتبّع تحويلات، كوكيز بالذاكرة فقط
  util/Placeholder.kt             استبدال المتغير @CARD@ (وأيضًا /CARD/) داخل الرابط
  ui/AppRoot.kt                   RTL + الثيم + التنقل بين الشاشتين (fade + slide 4%)
  ui/theme/                       Color, Spacing, Type (خطوط مضمّنة), Motion, Theme
  ui/components/Common.kt         SectionCard, AppTextField, LabeledField, StatusPill, SolidButton
  ui/screens/
    ConnectionSettingsScreen.kt   إعدادات الاتصال + السجل المباشر + الشريط السفلي
    OperationsLogScreen.kt        سجل العمليات (بحث/فلاتر/فرز/توسيع الصفوف)
app/src/main/res/font/            Alexandria، IBM Plex Sans Arabic، Source Code Pro
```

## السلوك الفعلي

### 1) الروابط والمتغير
- حقل **Login URL** وحقل **Logout URL** (يدعم `http` و`https`).
- يُستبدل موضع المتغير في الرابط بالقيمة الحالية. الصيغة الأساسية `@CARD@`، وتُقبل أيضًا `/CARD/`
  (مثال: `http://192.168.88.1/login?username=@CARD@&password=/CARD/` → يُستبدل الموضعان بالقيمة).
- الاستبدال يُطبَّق على رابط الدخول ورابط الخروج (إن وُجد متغير في رابط الخروج).
- عند الضغط على «ابدأ» يتحقق التطبيق من صحة الرابطين ووجود المتغير، وعرض رسالة عند الخطأ.

### 2) توليد أرقام الكروت
- **طول رقم الكرت** (6–16): الطول الكلي للقيمة.
- **بداية الكرت (Prefix)**: نص البادئة (يُحوَّل تلقائيًا لأحرف كبيرة).
- **عدد خانات البادئة** (2 أو 3): الحد الأدنى لعدد الخانات الرقمية (2 → 5 خانات، 3 → 6 خانات).
- عرض الجزء الرقمي = `max(الحد الأدنى، طول الكرت − طول البادئة − 1)`، والصيغة `PREFIX-000123`.
- **عدد الكروت المطلوبة** (1–10000).
- **منع التكرار**: عند تفعيله يكمل الترقيم بعد آخر رقم تم اختباره فعليًا (محفوظ محليًا)، فلا تتكرر
  الأرقام بين الدورات؛ وعند إيقافه يبدأ الترقيم من 1 في كل مرة.

### 3) دورة الاختبار
1. قراءة القيمة التالية من مجموعة الاختبار المولّدة.
2. استبدال موضع المتغير في رابط الدخول بالقيمة.
3. إرسال طلب الدخول (GET) مع الالتزام بسرعة «طلب/ثانية» (فاصل بين كل طلبين).
4. تحليل الاستجابة: HTTP 2xx/3xx = نجاح الدخول، غير ذلك فشل، وانقطاع/مهلة = خطأ اتصال.
5. عند نجاح الدخول: إرسال طلب تسجيل الخروج (GET) مع كوكي الجلسة المُستلم من استجابة الدخول
   (يبقى في الذاكرة فقط لهذه الدورة ولا يُسجَّل في السجل).
6. تسجيل النتيجة (القيمة، نتيجة الدخول/الخروج، رمز HTTP، الزمن، الوقت، التفصيل) والانتقال للقيمة التالية.
7. عند فشل الدخول: تُسجَّل النتيجة «فاشلة» دون تنفيذ خروج، ثم الانتقال للقيمة التالية.
8. تستمر الدورة حتى انتهاء المجموعة أو الضغط على «إيقاف الاختبار» (يُلغي الطلب الجاري فورًا).

- تفاصيل العملية في السجل: `GET http://host/login • Card: LAB-000001 • Login: HTTP 200 (4ms) → Logout: HTTP 200 (4ms)`
  (رابط الدخول يُسجَّل بدون معاملات الاستعلام حتى لا تظهر كلمات المرور في السجل).
- سجل مباشر بآخر 5 عمليات في شاشة الإعدادات + شاشة «سجل العمليات» الكاملة (بحث، فلاتر، فرز، توسيع).
- رسائل النجاح/الخطأ (مثل «اكتمل الاختبار: 5 عملية» أو «تم إيقاف الاختبار يدوياً») تظهر كإشعار Snackbar.

## جدول التحويل (Flutter → Kotlin)
| Flutter | Kotlin / Compose |
|---|---|
| `ChangeNotifier` + `provider` | `AndroidViewModel` مع `mutableStateOf` / `mutableStateListOf` |
| `Timer.periodic` | حلقة `suspend` على `viewModelScope` مع `delay` وفاصل السرعة |
| `AppPalette extends ThemeExtension` | `AppPalette` + `LocalPalette` (`staticCompositionLocalOf`) |
| `ThemeMode.system` | `isSystemInDarkTheme()` + `ColorScheme` |
| `Directionality(rtl)` | `CompositionLocalProvider(LocalLayoutDirection provides Rtl)` |
| `google_fonts` | TTF مضمّنة في `res/font` مع `FontVariation` |
| `AnimatedSize` / `AnimatedContainer` / `AnimatedScale` | `AnimatedVisibility` / `animateColorAsState` / `animateFloatAsState` |
| `PageRouteBuilder` (fade + slide) | `AnimatedVisibility` بنفس المدد والمنحنيات |
| `TextField` + `InputDecoration` | `BasicTextField` + `decorationBox` مخصص |
| `Icons.*` | `Icons.Filled.*` من `material-icons-extended` |
