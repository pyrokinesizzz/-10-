# Обратное проектирование (шаг 7)

Модель [reverse.vpp](reverse.vpp) — проект Visual Paradigm 18.1, восстановленный
по исходному коду в `src/main/java/ru/vsu/uis`. Внутри проекта есть диаграмма
классов **Reverse Class Diagram**; её предпросмотр —
[reverse-class-diagram.png](reverse-class-diagram.png).

## Состав модели

- 10 доменных классов: `Employee`, `AdministrativeStaff`, `ResearchStaff`,
  `Lecturer`, `University`, `Faculty`, `Institute`, `Course`, `Project`,
  `ProjectParticipation`;
- перечисление `ProjectStatus`;
- контроллер прецедентов `UniversityService`;
- атрибуты, конструкторы, геттеры/сеттеры, бизнес-методы, пакетные и private
  вспомогательные методы, `equals/hashCode/toString` там, где они определены в
  коде;
- обобщения `AdministrativeStaff → Employee`, `ResearchStaff → Employee`,
  `Lecturer → ResearchStaff`;
- ассоциации, агрегации и композиции, восстановленные по полям и коллекциям
  классов;
- ассоциативный класс `ProjectParticipation` для связи научного сотрудника с
  проектом.

Пакет модели — `ru.vsu.uis`. В проекте одна диаграмма классов —
`Reverse Class Diagram`.

## Чем reverse-модель отличается от основной модели

Основная диаграмма [02-class.puml](diagrams/02-class.puml) показывает
бизнес-уровень классов и основные методы. Reverse-модель подробнее:

- добавлены конструкторы всех классов, включая `protected` и package-private;
- добавлены геттеры/сеттеры, `toString`, `equals`, `hashCode`;
- показаны package-private и private вспомогательные методы
  (`requireText`, `addParticipation`, `addStaff`, `addLecturer`,
  `requireUniqueSsn`);
- `UniversityService` связан с `University` как с полем контроллера;
- `ProjectStatus` показан как перечисление с литералами и методами;
- связи восстановлены по фактическим полям и коллекциям кода.

При этом множество классов, их пакет, имена и семантика связей согласованы с
основной моделью и исходным кодом. В reverse-модели нет посторонних классов и
источников, отсутствующих в проекте.

## Как открыть

1. Открыть `docs/reverse.vpp` в Visual Paradigm 18.1 или новее.
2. В Model Explorer раскрыть проект и выбрать диаграмму
   **Reverse Class Diagram**.
3. При необходимости обновить диаграмму: Visual Paradigm хранит модель и
   геометрию диаграммы в одном `.vpp`-файле.

PNG-файл `reverse-class-diagram.png` — предпросмотр диаграммы, построенный по
геометрии `reverse.vpp`; для публикации из Visual Paradigm можно дополнительно
сделать штатный экспорт PNG/SVG.
