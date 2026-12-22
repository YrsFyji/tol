=============================================================
  TOLERANTCRAFT (Fabric 1.20.1) — Сборка в .JAR за 2 минуты
=============================================================

1. Создай новый репозиторий на GitHub (например, TolerantCraft).
2. Распакуй архив и залей ВСЕ файлы и папки внутрь через "uploading an existing file".
3. Если GitHub пропустил скрытую папку .github:
   Открой Actions -> "set up a workflow yourself" -> вставь содержимое
   файла .github/workflows/build.yml из архива -> Commit changes.
4. Дождись зелёной галочки в Actions -> скачай артефакт tolerantcraft-1.0.0-jar
   -> достань tolerantcraft-1.0.0.jar и кинь в mods (Fabric 1.20.1 + Fabric API).

КОМАНДЫ ДЛЯ ТЕСТА И СЪЁМКИ:
/tolerant kit
/tolerant spawn <eco_activist|hr_inspector|cancel_mob|pride_float|soy_golem>
/tolerant event <название> (24 события с автодополнением Tab!)
/tolerant order
/tolerant phase <0|1|2|3>
/tolerant stats <углерод> <отмена>
/tolerant reset
