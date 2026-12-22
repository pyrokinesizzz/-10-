# Университетская информационная система

Учебный проект по UML-моделированию: единая система **«Университетская
информационная система»**, её объектная модель и консольная реализация на Java.

Лабораторная работа №10. Рассматривается только персонал университета;
студенты и процесс зачисления в предметную область не входят.

Java 17 · Maven · JUnit 5 · PlantUML · Visual Paradigm 18.1

## Содержание

- [Модель](#модель)
- [Обратное проектирование](#обратное-проектирование-шаг-7)
- [Прецеденты](#прецеденты)
- [Поведенческие диаграммы](#поведенческие-диаграммы)
- [Согласованность диаграмм](#согласованность-диаграмм)
- [Реализация и запуск](#реализация-и-запуск)
- [Структура проекта](#структура-проекта)
- [Инструменты моделирования](#инструменты-моделирования)

## Модель

На диаграмме прецедентов изображена **одна** система — «Университетская
информационная система». В ней 15 прецедентов; каждый соответствует
реализованному методу сервиса и описан в разделе [«Прецеденты»](#прецеденты).

<p align="center">
  <a href="docs/diagrams/01-use-case.png">
    <img src="docs/diagrams/01-use-case.png" width="620" alt="Диаграмма прецедентов">
  </a>
</p>

Диаграмма классов отражает реализацию: 10 доменных классов (включая
ассоциативный класс `ProjectParticipation`), перечисление `ProjectStatus` и
контроллер прецедентов `UniversityService`. Декан — роль научного сотрудника,
поэтому отдельного класса `Dean` нет.

<p align="center">
  <a href="docs/diagrams/02-class.png">
    <img src="docs/diagrams/02-class.png" width="900" alt="Диаграмма классов">
  </a>
</p>

| Артефакт | Исходник | PNG | SVG |
|---|---|---|---|
| Диаграмма прецедентов | [01-use-case.puml](docs/diagrams/01-use-case.puml) | [PNG](docs/diagrams/01-use-case.png) | [SVG](docs/diagrams/01-use-case.svg) |
| Диаграмма классов | [02-class.puml](docs/diagrams/02-class.puml) | [PNG](docs/diagrams/02-class.png) | [SVG](docs/diagrams/02-class.svg) |
| Диаграмма последовательностей (UC8) | [03-sequence-involve.puml](docs/diagrams/03-sequence-involve.puml) | [PNG](docs/diagrams/03-sequence-involve.png) | [SVG](docs/diagrams/03-sequence-involve.svg) |
| Диаграмма активностей (UC6) | [04-activity-attach.puml](docs/diagrams/04-activity-attach.puml) | [PNG](docs/diagrams/04-activity-attach.png) | [SVG](docs/diagrams/04-activity-attach.svg) |
| Диаграмма состояний (UC9) | [05-state-project.puml](docs/diagrams/05-state-project.puml) | [PNG](docs/diagrams/05-state-project.png) | [SVG](docs/diagrams/05-state-project.svg) |

Текстовый анализ (шаги 1–4: классы, атрибуты, отношения, методы) —
[docs/analysis.md](docs/analysis.md).

### Обратное проектирование (шаг 7)

<p align="center">
  <a href="docs/reverse-class-diagram.png">
    <img src="docs/reverse-class-diagram.png" width="1000" alt="Обратная диаграмма классов из Visual Paradigm">
  </a>
</p>

## Прецеденты

Акторы: **сотрудник отдела кадров**, **научный сотрудник**, **декан**,
**преподаватель**. Декан и преподаватель обобщают актора «Научный сотрудник»;
это соответствует иерархии классов `ResearchStaff ← Lecturer` и тому, что деканом
может быть только научный сотрудник.

| ID | Прецедент | Акторы | Реализация |
|---|---|---|---|
| UC1 | Создать факультет | Сотрудник отдела кадров | `createFaculty` |
| UC2 | Открыть кафедру | Сотрудник отдела кадров | `createInstitute` |
| UC3 | Принять научного сотрудника | Сотрудник отдела кадров | `hireResearchStaff`; альтернативный поток — `hireLecturer` |
| UC4 | Принять административного сотрудника | Сотрудник отдела кадров | `hireAdministrativeStaff` |
| UC5 | Назначить декана | Сотрудник отдела кадров | `appointDean` |
| UC6 | Прикрепить научного сотрудника к кафедре | Сотрудник отдела кадров | `attachStaffToInstitute` |
| UC7 | Создать проект | Сотрудник отдела кадров | `createProject` |
| UC8 | Вовлечь научного сотрудника в проект | Сотрудник отдела кадров | `involveInProject` |
| UC9 | Управлять жизненным циклом проекта | Сотрудник отдела кадров | `startProject`, `suspendProject`, `resumeProject`, `finishProject` |
| UC10 | Создать учебный курс | Сотрудник отдела кадров | `createCourse` |
| UC11 | Назначить преподавателя на курс | Сотрудник отдела кадров | `assignLecturerToCourse` |
| UC12 | Просмотреть учебную нагрузку | Преподаватель, Декан | `getLecturerWeeklyLoad` |
| UC13 | Сформировать отчёт по кафедре | Сотрудник отдела кадров, Декан | `buildInstituteReport` |
| UC14 | Получить сведения о сотруднике | Сотрудник отдела кадров, Научный сотрудник, Декан, Преподаватель | `buildStaffCard` |
| UC15 | Просмотреть реестры проектов и курсов | Сотрудник отдела кадров, Научный сотрудник, Декан, Преподаватель | `buildRegistryReport` |

Полные потоки, условия и трассировка — [docs/use-cases.md](docs/use-cases.md).

## Поведенческие диаграммы

Каждая поведенческая диаграмма относится к конкретному прецеденту:

| Прецедент | Диаграмма | Изображение |
|---|---|---|
| UC8 «Вовлечь научного сотрудника в проект» | последовательностей | [PNG](docs/diagrams/03-sequence-involve.png) |
| UC6 «Прикрепить научного сотрудника к кафедре» | активностей | [PNG](docs/diagrams/04-activity-attach.png) |
| UC9 «Управлять жизненным циклом проекта» | состояний | [PNG](docs/diagrams/05-state-project.png) |

<p align="center">
  <img src="docs/diagrams/03-sequence-involve.png" width="900" alt="Диаграмма последовательностей UC8">
</p>

<p align="center">
  <img src="docs/diagrams/04-activity-attach.png" width="520" alt="Диаграмма активностей UC6">
</p>

<p align="center">
  <img src="docs/diagrams/05-state-project.png" width="520" alt="Диаграмма состояний UC9">
</p>

## Согласованность диаграмм

- **Одна система.** Все прецеденты расположены внутри одной границы
  «Университетская информационная система»; дополнительных подсистем нет.
- **Прецеденты — не алгоритмы.** Это цели пользователя («создать проект»,
  «назначить преподавателя на курс», «сформировать отчёт» и т. п.), а не шаги
  внутреннего алгоритма.
- **Классы и код.** Имена классов, ключевые атрибуты, методы и кратности на
  диаграмме классов соответствуют `src/main/java/ru/vsu/uis`; все методы,
  используемые в поведенческих диаграммах, на ней показаны. Конструкторы
  доменных классов и служебные `toString/equals/hashCode` опущены в основной
  диаграмме и присутствуют в reverse-модели.
- **Последовательность и классы.** Объектные линии `:UniversityService`,
  `:University`, `:ResearchStaff`, `:Project`, `:ProjectParticipation` — это
  объекты классов диаграммы классов. Актор «Сотрудник отдела кадров» — внешняя
  роль, она явно отмечена на диаграмме.
- **Сообщения и методы.** Все сообщения соответствуют существующим методам:
  `involveInProject`, `findResearchStaff`, `findEmployee`, `findProject`,
  `joinProject`, `addParticipant`, конструктор `ProjectParticipation`,
  `addParticipation`.
- **Поведение и прецеденты.** Диаграмма последовательностей реализует UC8,
  диаграмма активностей — UC6, диаграмма состояний — UC9. Начальное состояние
  проекта создаётся прецедентом UC7 (`createProject`), а переход
  `CREATED → RECRUITING` — действием UC8 (`addParticipant`). Эти две связи с
  соседними прецедентами показаны для целостности жизненного цикла.
- **Жизненный цикл.** Состояния соответствуют `ProjectStatus`: `CREATED`,
  `RECRUITING`, `ACTIVE`, `SUSPENDED`, `FINISHED`; переходы выполняются
  методами `Project.start/suspend/resume/finish`.
- **Производные данные.** Число сотрудников — производный метод
  `University.getNumberOfEmployees()`, который выводится в демо. Отдельный
  прецедент для него не вводится: это атрибут модели, а не самостоятельная
  пользовательская цель.
- **Обратная модель.** `docs/reverse.vpp` и `docs/reverse-class-diagram.png`
  содержат диаграмму классов, восстановленную из кода: 12 классификаторов,
  11 ассоциаций, ассоциативный класс `ProjectParticipation` и 3 обобщения.
  Она согласована с основной моделью и показывает дополнительные детали
  реализации.

## Реализация и запуск

Требования: JDK 17+ и Maven 3.8+.

```bash
mvn clean test
mvn clean package
java -jar target/university-information-system.jar
```

Интерактивное меню:

```bash
java -jar target/university-information-system.jar --menu
```

Скрипты:

```bash
./scripts/build.sh
./scripts/run.sh
```

Для Windows предусмотрены `scripts\build.cmd` и `scripts\run.cmd`.

Демонстрационный сценарий покрывает все прецеденты и печатает результаты
выполнения. В проекте 17 модульных тестов JUnit 5; они проверяют иерархию
сотрудников, уникальность идентификаторов, назначение декана, прикрепление к
кафедрам, участие в проектах, жизненный цикл, отчёты и обработку ошибок.

<p align="center">
  <img src="docs/screenshots/run.png" width="760" alt="Скриншот выполнения программы">
</p>

<p align="center">
  <img src="docs/screenshots/tests.png" width="760" alt="Скриншот выполнения тестов">
</p>

Текстовый протокол запуска — [docs/screenshots/run-output.txt](docs/screenshots/run-output.txt).

## Структура проекта

```text
university-information-system/
├── pom.xml
├── README.md
├── docs/
│   ├── analysis.md                 # шаги 1–4: классы, атрибуты, отношения, методы
│   ├── use-cases.md                # прецеденты, потоки, трассировка
│   ├── reverse.vpp                 # Visual Paradigm 18.1: reverse-модель
│   ├── reverse-class-diagram.png   # предпросмотр reverse-диаграммы
│   ├── reverse.md                  # описание обратного проектирования
│   ├── diagrams/                   # PlantUML + PNG + SVG
│   └── screenshots/                # запуск и тесты
├── scripts/
│   ├── build.sh
│   ├── run.sh
│   └── render-diagrams.sh
└── src/
    ├── main/java/ru/vsu/uis/
    │   ├── app/                    # Main, DemoData
    │   ├── model/                  # доменные классы и ProjectStatus
    │   └── service/                # UniversityService — контроллер прецедентов
    └── test/java/ru/vsu/uis/service/UniversityServiceTest.java
```

## Инструменты моделирования

Основные диаграммы выполнены в **PlantUML** — редактируемом текстовом формате;
условие лабораторной допускает любое средство UML-моделирования. Исходники
`.puml` хранятся рядом с изображениями и пересобираются командой:

```bash
./scripts/render-diagrams.sh
# или:
java -jar plantuml.jar -tpng docs/diagrams/*.puml
```

`PlantUML` нужен только для повторной генерации изображений; готовые PNG и SVG
уже лежат в репозитории. Обратная модель выполнена в **Visual Paradigm 18.1**
(`docs/reverse.vpp`) и содержит диаграмму классов `Reverse Class Diagram`.
