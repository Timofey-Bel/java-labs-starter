# Лабораторная работа 7: Лямбды и Stream API

Условие: [`assignments/lab07-stream-api.md`](../assignments/lab07-stream-api.md).

Из корня репозитория запустите:

```bash
./mvnw -pl lab07 test
```

Windows PowerShell: `.\\mvnw.cmd -pl lab07 test`.

Основной код размещайте в `src/main/java/edu/course/lab07/`, тесты — в `src/test/java/edu/course/lab07/`. В начале каждого Java-файла укажите `package edu.course.lab07;`.

Модуль независим от остальных лабораторных. Если нужны модели из предыдущей работы, перенесите и при необходимости адаптируйте только нужные классы в этот модуль. Начальная успешная сборка не является выполнением задания: создайте реализацию и собственные тесты по условию.

## Вариант

Программная инженерия: `DataAnalytics` для списка `ProjectTask`.

## Решение

- `filterByStatus` — `filter` + `toList`, порядок как во входном списке.
- `sortedCategories` — категории через `trim().toLowerCase()`, `distinct`, `sorted`.
- `countByCategory` — `groupingBy` по нормализованной категории + `counting`.
- `mostExpensive` — `max` по часам, возвращает `Optional` (пустой для пустого списка).
- `sortedByHoursDescThenTitle` — сначала больше часов, при равенстве по названию.

Обычных циклов, `forEach` с добавлением во внешний список и `parallelStream` нет. Результаты собираются терминальными операциями `toList`, `collect`, `max`.
