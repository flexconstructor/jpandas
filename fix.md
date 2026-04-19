Почему pandas пока не ставится
Сейчас Gradle-плагин GraalPy при ./gradlew run создаёт venv и запускает pip внутри “vfs” graalpy-launcher’а, и на macOS это часто ломается на сборке NumPy:

Failed running 'cython'
pip уходит в source build NumPy (tar.gz), вместо установки готового wheel’а
В документации GraalPy это описано как macOS Build System Issues (Meson/Cython), и рекомендованный фикс такой:

использовать graalpy launcher из скачанного GraalPy дистрибутива той же версии, через системное свойство graalpy.vfs.venvLauncher.
Я уже добавил в build.gradle поддержку этого свойства через:

Gradle property -PgraalpyVenvLauncher=...
или env var GRAALPY_VENV_LAUNCHER
Что тебе нужно сделать (1 раз)
1) Скачай GraalPy 25.0.1
   С релизов GraalPy (важно: версия должна совпадать с плагином/артефактами = 25.0.1).

После распаковки на macOS путь к launcher обычно вида:

.../Contents/Home/bin/graalpy
2) Запусти сборку/ран с указанием launcher
   Вариант A (через env var):

bash
GRAALPY_VENV_LAUNCHER="/absolute/path/to/graalpy/Contents/Home/bin/graalpy" ./gradlew run
Вариант B (через Gradle property):

bash
./gradlew run -PgraalpyVenvLauncher="/absolute/path/to/graalpy/Contents/Home/bin/graalpy"
После этого pip install pandas numpy должен начать ставить совместимые wheels, и твой Main (уже обновлённый под pandas) должен заработать.

Когда заработает — зафиксируй зависимости (рекомендую)
Чтобы дальше не ловить “сегодня поставилось, завтра нет”:

bash
./gradlew graalPyLockPackages -PgraalpyVenvLauncher="/absolute/path/to/graalpy/Contents/Home/bin/graalpy"
Появится graalpy.lock, его стоит коммитить.

Статус
Код примера с pandas в Main.java: готов
build.gradle: добавлены numpy, pandas и механизм graalpy.vfs.venvLauncher
Осталось от тебя: указать путь к скачанному graalpy и снова запустить ./gradlew run
Если скажешь, какая у тебя архитектура (Apple Silicon arm64 или Intel x86_64) и куда распаковал GraalPy, я подскажу точный ожидаемый путь до graalpy на твоей машине.