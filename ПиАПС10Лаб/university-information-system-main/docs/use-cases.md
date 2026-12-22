# Прецеденты использования и трассировка

Моделируемая система — **«Университетская информационная система»**. На диаграмме
прецедентов есть ровно одна граница системы; все 15 прецедентов расположены внутри
неё. Диаграмма: [01-use-case.puml](diagrams/01-use-case.puml)
([PNG](diagrams/01-use-case.png), [SVG](diagrams/01-use-case.svg)).

## Акторы

| Актор | Представление в модели | Прецеденты |
|---|---|---|
| Сотрудник отдела кадров | административный сотрудник, выполняющий кадровые операции | UC1–UC11, UC13–UC15 |
| Научный сотрудник | `ResearchStaff` | UC14, UC15 |
| Декан | научный сотрудник — руководитель факультета | UC12, UC13; UC14–UC15 через обобщение с научным сотрудником |
| Преподаватель | `Lecturer` — научный сотрудник, ведущий курсы | UC12; UC14–UC15 через обобщение с научным сотрудником |

Обобщения акторов `Декан → Научный сотрудник` и `Преподаватель → Научный
сотрудник` согласованы с иерархией классов: `Lecturer` наследует
`ResearchStaff`, а деканом может быть только научный сотрудник.

Общее число сотрудников — производный метод
`University.getNumberOfEmployees()`, а не самостоятельный прецедент: оно
вычисляется по реестру и выводится в демонстрационном сценарии.

## Перечень прецедентов

| ID | Прецедент | Акторы | Основной результат | Реализация |
|---|---|---|---|---|
| UC1 | Создать факультет | Сотрудник отдела кадров | Факультет добавлен в реестр университета | `UniversityService.createFaculty` → `University.addFaculty` |
| UC2 | Открыть кафедру | Сотрудник отдела кадров | Кафедра добавлена в состав факультета | `createInstitute` → `Faculty.addInstitute` |
| UC3 | Принять научного сотрудника | Сотрудник отдела кадров | Сотрудник принят и прикреплён к кафедре; альтернативный поток — сразу преподаватель | `hireResearchStaff`; `hireLecturer`; оба добавляют сотрудника в `University` |
| UC4 | Принять административного сотрудника | Сотрудник отдела кадров | Административный сотрудник добавлен в реестр | `hireAdministrativeStaff` → `University.addEmployee` |
| UC5 | Назначить декана | Сотрудник отдела кадров | Научный сотрудник назначен руководителем факультета | `appointDean` → `Faculty.setDean` |
| UC6 | Прикрепить научного сотрудника к кафедре | Сотрудник отдела кадров | У сотрудника появилась ещё одна кафедра | `attachStaffToInstitute` → `ResearchStaff.attachTo` |
| UC7 | Создать проект | Сотрудник отдела кадров | Проект создан в состоянии `CREATED` | `createProject` → `University.addProject` |
| UC8 | Вовлечь научного сотрудника в проект | Сотрудник отдела кадров | Создана связь участия с часами; проект переходит в `RECRUITING` | `involveInProject` → `ResearchStaff.joinProject` → `Project.addParticipant` |
| UC9 | Управлять жизненным циклом проекта | Сотрудник отдела кадров | Проект переведён в допустимое состояние | `startProject`, `suspendProject`, `resumeProject`, `finishProject` |
| UC10 | Создать учебный курс | Сотрудник отдела кадров | Курс добавлен в реестр курсов | `createCourse` → `University.addCourse` |
| UC11 | Назначить преподавателя на курс | Сотрудник отдела кадров | Курс закреплён за преподавателем | `assignLecturerToCourse` → `Lecturer.teachCourse` |
| UC12 | Просмотреть учебную нагрузку | Преподаватель, Декан | Выведена сумма недельных часов всех курсов преподавателя | `getLecturerWeeklyLoad` → `Lecturer.getWeeklyLoad` |
| UC13 | Сформировать отчёт по кафедре | Сотрудник отдела кадров, Декан | Отчёт содержит декана, сотрудников, проекты, курсы и нагрузку | `buildInstituteReport` |
| UC14 | Получить сведения о сотруднике | Сотрудник отдела кадров, Научный сотрудник, Декан, Преподаватель | Карточка с ролью, кафедрами, проектами, курсами и нагрузкой | `buildStaffCard` |
| UC15 | Просмотреть реестры проектов и курсов | Сотрудник отдела кадров, Научный сотрудник, Декан, Преподаватель | Выведены текущие реестры проектов и курсов | `buildRegistryReport` → `getProjects`, `getCourses` |

### Потоки ключевых прецедентов

**UC3 «Принять научного сотрудника»**

1. Сотрудник отдела кадров вводит социальный код, имя, e-mail, область
   исследований, факультет и кафедру.
2. Система проверяет уникальность социального кода, находит кафедру и создаёт
   `ResearchStaff`.
3. Сотрудник добавляется в реестр университета и прикрепляется к кафедре.
4. Альтернативный поток: вместо `ResearchStaff` создаётся `Lecturer` методом
   `hireLecturer`. Это тот же прецедент «Принять научного сотрудника», так как
   преподаватель — разновидность научного сотрудника.

**UC8 «Вовлечь научного сотрудника в проект»**

1. Выбираются научный сотрудник и проект, вводится положительное количество
   часов.
2. Система находит сотрудника и проект.
3. `ResearchStaff.joinProject` вызывает `Project.addParticipant`.
4. Создаётся ассоциативный класс `ProjectParticipation` с часами.
5. Если проект был в `CREATED`, он переходит в `RECRUITING`.
6. Если сотрудник уже участвует в проекте или проект уже вышел из состояний
   `CREATED`/`RECRUITING`, операция отклоняется с понятной ошибкой.

**UC9 «Управлять жизненным циклом проекта»**

1. Созданный проект находится в `CREATED`.
2. После добавления первого участника — `RECRUITING`.
3. `start()` запускает проект (`ACTIVE`) только при наличии участников.
4. `suspend()` переводит `ACTIVE` в `SUSPENDED`, `resume()` возвращает обратно.
5. `finish()` завершает проект из `ACTIVE` или `SUSPENDED`; после этого
   добавлять участников нельзя.

## Соответствие поведенческих диаграмм прецедентам

| Прецедент | Поведенческая диаграмма | Файлы |
|---|---|---|
| UC6 «Прикрепить научного сотрудника к кафедре» | диаграмма активностей | [04-activity-attach.puml](diagrams/04-activity-attach.puml) ([PNG](diagrams/04-activity-attach.png)) |
| UC8 «Вовлечь научного сотрудника в проект» | диаграмма последовательностей | [03-sequence-involve.puml](diagrams/03-sequence-involve.puml) ([PNG](diagrams/03-sequence-involve.png)) |
| UC9 «Управлять жизненным циклом проекта» | диаграмма состояний | [05-state-project.puml](diagrams/05-state-project.puml) ([PNG](diagrams/05-state-project.png)) |

Диаграмма состояний описывает объект `Project` в рамках UC9. Начальное
состояние создаётся прецедентом UC7 (`createProject`), переход
`CREATED → RECRUITING` выполняется по действию UC8 (`addParticipant`). Эти две
связи с соседними прецедентами показаны для целостной картины жизненного цикла.

## Трассировка диаграммы последовательностей

Все объектные линии диаграммы — объекты классов диаграммы классов. Актор
«Сотрудник отдела кадров» — внешняя роль, а не объект модели; это явно указано
на диаграмме.

| Сообщение на диаграмме | Получатель | Метод в коде |
|---|---|---|
| `involveInProject(ssn, projectName, hours)` | `:UniversityService` | `UniversityService.involveInProject(String, String, int)` |
| `findResearchStaff(ssn)` | `:UniversityService` | `UniversityService.findResearchStaff(String)` |
| `findEmployee(ssn)` | `:UniversityService` | `UniversityService.findEmployee(String)` |
| `findEmployee(ssn)` | `:University` | `University.findEmployee(String)` |
| `findProject(projectName)` | `:UniversityService` | `UniversityService.findProject(String)` |
| `findProject(projectName)` | `:University` | `University.findProject(String)` |
| `joinProject(project, hours)` | `:ResearchStaff` | `ResearchStaff.joinProject(Project, int)` |
| `addParticipant(this, hours)` | `:Project` | `Project.addParticipant(ResearchStaff, int)` |
| `<<create>> ProjectParticipation(staff, this, hours)` | `:ProjectParticipation` | конструктор `ProjectParticipation(ResearchStaff, Project, int)` |
| `addParticipation(participation)` | `:ResearchStaff` | `ResearchStaff.addParticipation(ProjectParticipation)` |

## Трассировка диаграммы активностей

| Действие на диаграмме | Метод в коде |
|---|---|
| `attachStaffToInstitute(ssn, facultyName, instituteName)` | `UniversityService.attachStaffToInstitute` |
| `findResearchStaff(ssn)` | `UniversityService.findResearchStaff` |
| `findEmployee(ssn)` | `UniversityService.findEmployee` |
| `findInstitute(facultyName, instituteName)` | `UniversityService.findInstitute` |
| `findFaculty(facultyName)` | `UniversityService.findFaculty` |
| `staff.attachTo(institute)` | `ResearchStaff.attachTo` |
| `institute.addStaff(staff)` | `Institute.addStaff` (пакетный метод) |

## Трассировка диаграммы состояний

| Состояние / переход | Элемент кода |
|---|---|
| `CREATED`, `RECRUITING`, `ACTIVE`, `SUSPENDED`, `FINISHED` | перечисление `ProjectStatus` |
| `createProject(name, startDate, endDate)` | `UniversityService.createProject` |
| `addParticipant(staff, hours)` | `Project.addParticipant` |
| `start()` | `Project.start` |
| `suspend()` | `Project.suspend` |
| `resume()` | `Project.resume` |
| `finish()` | `Project.finish` |

## Инварианты, обеспечивающие согласованность

- социальный код сотрудника уникален в университете;
- номер учебного курса уникален;
- научный сотрудник создаётся прикреплённым минимум к одной кафедре;
- деканом может быть только научный сотрудник, и он возглавляет не более одного
  факультета;
- один сотрудник участвует в проекте не более одного раза;
- проект запускается только при наличии участников;
- добавлять участников можно только в `CREATED`/`RECRUITING`;
- завершённый проект нельзя приостановить, возобновить или дополнить
  участниками.
