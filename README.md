# Как получить speedislife.jar через GitHub (с компьютера)

1. Распакуйте ZIP.
2. На github.com нажмите New repository, назовите speedislife, создайте.
3. На странице репозитория: uploading an existing file. Перетащите ВСЁ содержимое распакованной папки
   (src, .github, build.gradle, settings.gradle, gradle.properties) и нажмите Commit changes.
4. Проверьте, что в репозитории есть файл .github/workflows/build.yml.
   Если нет: Add file > Create new file, имя .github/workflows/build.yml, вставьте его содержимое, Commit.
5. Откройте вкладку Actions > Build mod и дождитесь результата (первый раз может занять около 10 минут).
6. Зелёная галочка: откройте запуск, внизу в Artifacts скачайте speedislife-jar.
   Это ZIP, внутри него speedislife-1.0.0.jar. Его и кладите в mods.
7. Красный крестик: откройте шаг Build и пришлите текст ошибки (начиная с первой строки error).
