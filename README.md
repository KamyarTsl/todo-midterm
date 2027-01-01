# مدیریت کارهای روزانه

میان‌ترم عملی فردی درس اصول طراحی نرم‌افزار · کامیار توسلی · ۴۰۲۱۳۴۱۰

برنامهٔ جاوا با رابط خط فرمان فارسی و مخزن‌های درون‌حافظه‌ای است. با بستن برنامه، داده‌های همان نشست از حافظه پاک می‌شوند.

## اجرا

از ریشهٔ مخزن اجرا کنید. به JDK 17 یا جدیدتر نیاز است. ورودی تاریخ میلادی به قالب `YYYY-MM-DD` و شمارهٔ عملیات، شناسه و اولویت با ارقام انگلیسی وارد می‌شوند. برای نمونه، `1` ثبت‌نام، `2` ورود، `4` ساخت فهرست، `7` افزودن کار، `5` مشاهدهٔ فهرست‌ها و `0` پایان برنامه است.

### PowerShell

```powershell
$todoSources = Get-ChildItem src/main/java -Recurse -Filter *.java
New-Item -ItemType Directory -Force build/classes | Out-Null
javac --release 17 -encoding UTF-8 -d build/classes $todoSources.FullName
if ($LASTEXITCODE -eq 0) { java -cp build/classes ir.aut.todo.Main }
```

### Bash

```bash
mkdir -p build/classes
find src/main/java -name '*.java' -print > build/sources.txt
javac --release 17 -encoding UTF-8 -d build/classes @build/sources.txt &&
java -cp build/classes ir.aut.todo.Main
```

امروز از تاریخ محلی اجرای برنامه به دست می‌آید. در ویرایش، Enter مقدار قبلی را حفظ می‌کند. برای حذف مهلت، در ورودی مهلت خط تیره وارد کنید. برای تأیید حذف کار، `y` وارد کنید.

## ساختار

| مسیر | مسئولیت |
| --- | --- |
| `src/main/java/ir/aut/todo/Main.java` | نقطهٔ ورود و تزریق پیاده‌سازی‌ها |
| `src/main/java/ir/aut/todo/cli` | دریافت و تبدیل ورودی، تأیید حذف و نمایش نتیجه |
| `src/main/java/ir/aut/todo/service` | هماهنگی داستان‌ها، نشست، کنترل مالکیت و فراخوانی مخزن |
| `src/main/java/ir/aut/todo/model` | موجودیت‌ها، اشیای مقداری و قواعد دامنه |
| `src/main/java/ir/aut/todo/repository` | قراردادهای ذخیره‌سازی و پیاده‌سازی‌های درون‌حافظه‌ای |
| `src/test/java` | سناریوهای رفتار CLI و بررسی قرارداد مخزن |
| `docs/domain` | فایل‌های اصلی داستان‌های دامنه و مدل دامنه |
| `docs/uml` | فایل‌های اصلی نمودارهای کلاس، شیء، فعالیت، کامپوننت، استقرار و توالی |
| `docs/todo-midterm-report.pdf` | مستند تحلیل، طراحی و نتیجهٔ مقایسهٔ رفتار |

فایل‌های `.dot` با Graphviz و فایل `.svg` توالی در مرورگر قابل مشاهده‌اند. برای تبدیل یک فایل، مثلاً `dot -Tsvg docs/uml/component.dot -o build/component.svg` را اجرا کنید.

## آزمون رفتار

علاوه بر کد اصلی، فایل‌های `src/test/java` را هم در همان پوشهٔ خروجی کامپایل کنید. در PowerShell مقدار `$todoSources` را با `Get-ChildItem src -Recurse -Filter *.java` جایگزین کنید. در Bash به جای `src/main/java` در فرمان `find` از `src` استفاده کنید. سپس این دو کلاس را اجرا کنید.

```text
java -cp build/classes ir.aut.todo.AcceptanceTest
java -cp build/classes ir.aut.todo.RepositoryContractTest
```

`AcceptanceTest` در شاخهٔ `stage/initial` نیز وجود دارد. برای مقایسهٔ دوباره، خروجی آن را در دو checkout جداگانه از `stage/initial` و نسخهٔ نهایی بگیرید. آزمون قرارداد مخزن مربوط به نسخهٔ نهایی است.
