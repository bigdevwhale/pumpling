# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.19.1] - 2026-12-30

### Fixed
- **The young squirrel no longer floats (#53):** a stray piece of another drawing was left under its paws, so it stood above the floor.

<!-- tg
Белка больше не летает: подросшая белка снова стоит на полу, а не висит над ним.
-->

## [1.19.0] - 2026-12-23

### Added
- **Things at home and outside (#52):** a bought thing can stand in the gym, at home and outside, in several places at once and with nothing to pay again. Nine suit home (the plant, the poster, the mirror, the lights…), six suit outside; the big machines stay in the gym. Every backdrop has its own arrangement round the pets.
- **A female figure on the muscle map (#51):** choose it in Settings → Profile. It follows the strength standards until you pick one, and shows in workouts, exercises, stats and on the cards.

### Changed
- «The gym» keeps the scene at the top while you scroll, and shows the place you are furnishing.

<!-- tg
Купленные вещи теперь можно расставить не только в зале, но и дома и на улице – сразу в нескольких местах, платить второй раз не нужно.
На карте мышц появилась женская фигура: Настройки → Профиль.
На странице «Зал» сцена всегда на виду, пока выбираете вещи.
-->

## [1.18.0] - 2026-12-18

### Fixed
- **How long a routine takes (#49):** the estimate counts the work and real rests instead of 2.5 minutes a set – four stretches of 2 × 30 s are about 6 minutes, not 20. Weights rest 90 s, bodyweight sets 45 s, timed holds 30 s, stretches only a moment. «Morning routine» now honestly says a quarter of an hour.
- **Dark corners round the sheets:** a sheet opened from a tab covered only that tab, so the shade showed at its rounded corners while the title and the bar stayed bright. Sheets now open over the whole screen.

### Added
- **Overhead squat (#50),** with a picture and how to do it; «Clean and jerk» is also found as «взятие на грудь и толчок».
- **Stairs count floors (#50):** «Stair climbing» and «Stair climber» take floors and minutes instead of kilometres – «12 floors · 4:00».

<!-- tg
Время программы теперь считается честно: растяжка 4 × 2 по 30 секунд – около 6 минут, а не 20.
Добавлены приседания со штангой над головой, а подъём по лестнице и степпер считают этажи, а не километры.
Исправлены тёмные пятна по углам шторок.
-->

## [1.17.0] - 2026-12-12

### Added
- **Backdrops for plates (#30):** six new looks for the places – a loft and a mountain chalet for the gym, an attic and a bright living room for home, a stadium and a beach for outside. Tap one in «The gym» to try it on with the team and the things; buy it and the team moves there. The place's own look is one tap away.
- **Open a day from the calendar (#48):** tap a day to see its workout, or a list when there were several.

### Fixed
- **Two places on one day (#48):** a day trained both outside and in the gym is painted in both colours, and the legend counts every place, not only the main one of the day.

<!-- tg
Pumpling 1.17.0: шесть новых фонов за блины – лофт, шале, мансарда, гостиная, стадион и пляж.
Если за день были и улица, и зал, в календаре видны оба цвета.
День в календаре теперь открывается: нажмите и посмотрите, какая была тренировка.
-->

## [1.16.0] - 2026-12-08

### Added
- **The week card in colours (#47):** each training day is coloured by its load – strength, cardio, stretching – a mixed day in shares, with a legend below.
- **One-sided exercises start split (#43):** 17 one-arm and one-leg exercises (one-arm row, Bulgarian split squat, pigeon pose…) come with left and right sets the first time.

### Changed
- **Pilates counts as strength (#44):** it is core work now, not stretching.
- **A workout logged afterwards takes its length from the exercises (#42):** a «Run 30 min» makes the workout 30 minutes without typing it twice.
- **«Stretching» split into left and right (#46)** offers a timed pose in seconds instead: hamstring stretch or pigeon pose.

### Fixed
- **See-through pets (#45):** purple things were cut out with the background – the lynx's, owl's and hummingbird's headbands, the owl's dumbbells, the lynx's mat, the whole octopus and its exercise pictures, the yoga mat and kettlebells in the gym.

<!-- tg
Pumpling 1.16.0
Пропавшее фиолетовое вернулось: повязки рыси, совы и колибри, гантели совы и весь осьминог больше не прозрачные.
Пилатес считается силовой, упражнения на одну руку или ногу сразу делятся на левую и правую.
Карточка недели раскрашивает дни по виду нагрузки, а длительность тренировки задним числом берётся из упражнений.
-->

## [1.15.0] - 2026-12-04

### Added
- **What counts towards the week's goal (#39, #16):** Settings → Training → "What counts": only workouts in the places chosen (home, gym, outside, class) and of a length (20, 30, 45 or 60 minutes or more). The others still feed the pets but don't move the goal or the streak; on the home screen their days are pale, without a tick.
- **Muscles in the workout (#38):** a body figure under the exercises lights up the muscles worked so far. Tap a muscle to see what else trains it and add an exercise from there.
- **The screen stays on during a workout (#40):** on by default; Settings → Training turns it off.

### Fixed
- **"Go to a group class" counts a workout logged at «Class» (#41):** before, only a workout started as a class counted.
- **A search finds what's hidden by the chips:** if the section or equipment chosen has nothing for the words typed, the list shows what all exercises have.

<!-- tg
Pumpling 1.15.0: в настройках можно выбрать, какие тренировки идут в цель недели, – например, только зал от 45 минут. Остальные по-прежнему кормят питомцев.
На экране тренировки – человечек с проработанными мышцами: нажмите на мышцу, и он подскажет, чем её добить.
Экран больше не гаснет во время тренировки, а задание «Сходить на групповое занятие» засчитывает тренировки с местом «Группа».
-->

## [1.14.1] - 2026-11-29

### Fixed
- **The village from Google Play sees this app:** Lingvale installed from Google Play is signed with Google's key, and the bridge answered only the one from GitHub, so its house stood with "signed differently". Now both are answered.

<!-- tg
Lingvale из Google Play теперь видит это приложение: раньше дом в деревне стоял с пометкой «собран другим ключом».
-->

## [1.14.0] - 2026-11-29

### Added
- **Calories (#37):** finishing or editing any workout, write down the calories a watch or the machine showed. They show in the workout and in the journal, and go into the backup.
- **Where the team lives:** in the gym (tap the scene) choose the gym, home or outside. The home screen shows the team there between workouts; during one, wherever it was marked. Things bought stay in the gym.

<!-- tg
Теперь можно записать калории за любую тренировку – с часов или тренажёра, они видны в журнале
Можно выбрать, где живёт команда: в зале, дома или на улице – нажмите на зал на главном экране
-->

## [1.13.0] - 2026-11-26

### Added
- **Plan a workout for a day (#31):** it waits on the home screen that day, with the same exercises.
- **Helping muscles for your own exercises (#36):** blue on the figure, half a set in the stats.

### Changed
- **Two dumbbells count twice in «lifted» (#34):** write one dumbbell's weight.
- **No more «try 31 × 8» (#33):** you see how many workouts in a row the weight has stood.
- **Stretches explained (#35):** what to write for each; group stretching is easier to find.
- **Durations in hours and minutes (#31).**

<!-- tg
Тренировку можно запланировать на нужный день: в журнале откройте её → «Запланировать на день» – в этот день она будет ждать на главной с теми же упражнениями
Тоннаж теперь учитывает обе гантели – пишите вес одной; в упражнениях одной рукой и в подходах «левая/правая» считается одна
Вместо «попробуйте 31×8» – сколько тренировок подряд держится вес; у своих упражнений можно отметить вспомогательные мышцы, а у растяжек появились подсказки, что писать
-->

## [1.12.0] - 2026-11-24

### Added
- **Replace an exercise (#28):** in its menu – sets done stay, the rest move to the new one.
- **A rest that keeps counting (#27):** an option – when the rest is over, the timer turns red and counts on until «Next set».
- **Time by place (#26):** gym, home, outside and class under the time trained. Can be hidden.
- **Days in the colour of their place (#24):** home blue, outside green, class violet.

### Changed
- **«In the gym» is now «training» (#25):** the time counts every workout, wherever it was.

<!-- tg
Упражнение можно заменить прямо на тренировке: «⋯» → «Заменить упражнение»
Новая настройка «Считать отдых дальше»: после сигнала таймер краснеет и считает, сколько вы отдыхаете сверху
Время тренировок теперь делится по местам – зал, дом, улица, группа (можно скрыть в настройках «Вид»), а календарь красит дни: дом синим, улицу зелёным, группу фиолетовым
-->

## [1.11.0] - 2026-11-22

### Added
- **Back extension machine (#23):** a new exercise for the lower back, with how to do it and its own picture.
- **A past workout from the start sheet (#20):** «A past one» beside «Already done» – pick the day and time, then log the exercises as usual. «Already done» can be put on another day too. The journal's link says «+ a past workout».

<!-- tg
Новое упражнение «Разгибание спины в тренажёре»
Прошедшую тренировку теперь можно записать прямо из окна «Начать тренировку?» – чип «Прошедшая»: день, время и упражнения
«Уже сделано» тоже можно отметить вчерашним или любым другим днём
-->

## [1.10.0] - 2026-11-20

### Added
- **Already done (#22):** stretching, yoga, mobility, foam rolling or pilates logged in one go – pick what it was and how many minutes, no separate exercises and no timer. The pets eat and the minutes count towards the stretching quest, as with any workout.

<!-- tg
Растяжку теперь можно отметить одним разом: «Начать тренировку» → «Уже сделано», выбрать, что было, и сколько минут
Так же отмечаются йога, мобилити, ролл-массаж и пилатес – без отдельных упражнений и таймера
-->

## [1.9.0] - 2026-11-20

### Added
- **Pets of the places (#21):** a cat that likes workouts at home (×1.5, its egg after 15 home workouts), a fox for workouts outside (×1.5, after 15 outside) and a penguin for group classes (×1.7, after 10 classes).
- **A group class as a place:** aerobics, a dance class or functional training with a coach. The team trains in a bright studio with a long mirror.

<!-- tg
Новые питомцы мест: кошка любит тренировки дома, лис – на улице, а пингвин – групповые занятия
Появилось новое место тренировки – «Группа», со своей светлой студией
-->

## [1.8.0] - 2026-11-19

### Added
- **Weights planned before the gym (#18).** In a routine, «Set the weights beforehand» under an exercise opens a field for each set. A number fills the sets after it, so straight sets take one number and a pyramid a few. The next workout starts with them; after it the routine takes last time's weights again, as do sets left empty. It is all optional.

<!-- tg
Веса можно задать заранее: в программе под упражнением «+ Задать веса заранее» – своё поле на каждый подход.
Тренировка начнётся с этих весов, а после неё программа снова берёт веса из прошлого раза.
Можно ничего не задавать – всё работает как раньше.
-->

## [1.7.0] - 2026-11-18

### Added
- **Moving to a new phone through Lingvale:** Lingvale can now gather the backups of all our apps into one file and load them back on another phone. Pumpling hands it the same backup file the settings save, with the progress photos, and takes one back the same way. Only Lingvale signed with our key is answered, loading happens only after you confirm it in Lingvale, and nothing leaves the phone.

<!-- tg
Переезд на новый телефон через Lingvale: деревня собирает копии всех наших приложений в один файл и возвращает их на новом телефоне.
Pumpling отдаёт туда ту же копию, что сохраняют настройки, вместе с фото прогресса.
-->

## [1.6.0] - 2026-11-18

### Added
- **Places: home, the gym or outside (#13).** Pick it at the start of a workout («Where:» under the team) and change it when finishing or editing; the app suggests where the same routine was last time. The pets train there too: in the basement gym, in a cozy room at home or in a park outside, which darkens at night. The log can show the workouts of one place only, and the place is in the history and the backup file.

### Changed
- **Any time and any length for a past workout (#12).** The start is picked on a clock to the minute and the day in a calendar (or «today» / «yesterday»); the length is 15–90 minutes in a tap or any number typed in. Editing a finished workout uses the same.

<!-- tg
Новое: место тренировки – дом, зал или улица. Питомцы тренируются там же: в комнате, в зале или в парке, а в журнале есть фильтр по месту.
Прошедшую тренировку можно записать с любым временем начала и любой длительностью – хоть 16 минут.
-->

## [1.5.0] - 2026-11-16

### Added
- **Lingvale, the village of the pets from all our apps:** Pumpling now has a small read-only bridge, so in Lingvale you can build the basement gym and its residents move in with their days. The bridge answers only Lingvale signed with our key; it changes nothing and nothing leaves the phone.

<!-- tg
Питомцы Pumpling теперь могут жить в Lingvale – общей деревне наших приложений.
В Lingvale для них можно построить подвальный зал, и жильцы переедут туда сами вместе со своими днями.
Данные остаются в Pumpling: деревня их только читает.
-->

## [1.4.0] - 2026-11-14

### Added
- A backup file: Settings → More → «Backup» saves every workout, routine, pet, measurement with its photo and the settings into one file, and reads it back on this or a new phone.
- Supersets: «Superset with the next exercise» in an exercise's menu during a workout, and in a routine. The exercises go back to back and the rest timer starts only after the last one. Routines, «Do it again» and «Save as a routine» keep them.
- Achievements: 23 long-term ones with 108 tiers – workouts, weeks to plan, tonnage, records, distance, pull-ups, pets and more. Each tier pays plates. On the gym screen, in the stats and after a workout. Tiers already earned are paid when the app opens.
- 12 more weekly quests: three workouts, records in two exercises, 10 km, an hour of cardio, a superset, a group class and others.
- A workout reminder: pick the days and the time in Settings → Training. One notification, only if you haven't trained that day; quiet on sick leave.
- Health Connect: turn it on in Settings → Profile and finished workouts are written there as exercise sessions for your other health apps. Nothing is read.
- The rest timer can be turned off altogether, and rings when the rest is over (a switch beside it). Where Android holds exact alarms back, Settings offers to allow them, so the signal comes on time with the screen off.
- The weather in the gym window can be turned off: the window then shows only the time of day and the app doesn't go online.

### Fixed
- «Тяга к груди узким хватом» now finds the close-grip pulldown (#11).
- The end of a rest buzzed twice when the app was open.
- Finishing a workout is saved in one piece: a crash in the middle can no longer feed the pets twice.
- Pets grow and the week's quests change even if the app stayed open overnight.
- Deleting a workout marks the records after it again.

<!-- tg
Новое: суперсеты – в меню упражнения «Суперсет со следующим», таймер отдыха запустится только после последнего упражнения.
Достижения: 23 штуки со ступенями, за каждую дают блины. Плюс 12 новых заданий недели.
Резервная копия в файл (Настройки → Ещё), напоминание о тренировке по дням, запись тренировок в Health Connect.
Таймер отдыха теперь можно выключить совсем, а в конце отдыха он звонит. Погоду за окном зала тоже можно выключить.
-->

## [1.3.0] - 2026-11-13

### Added
- Group classes (#10): «Group class» in the start sheet – pilates, stretching, yoga, circuit, HIIT, tabata, dance, aqua aerobics, kickboxing, martial arts or anything else, with a name if you like. Only a timer runs; there's nothing to log as it goes. At the end you mark how hard it was (1–10), how it went and which muscles worked; exercises can still be logged with «Log exercises too». The pets eat by the minutes and the effort, the class counts for the week, the muscle map and recovery, and «Do it again» starts the same class.

<!-- tg
Новое: групповые занятия. Выбери пилатес, растяжку, йогу, круговую или что-то своё – пойдёт только таймер, записывать по ходу ничего не нужно. В конце отметь, насколько было тяжело и какие мышцы работали.
-->

## [1.2.1] - 2026-11-13

### Fixed
- «Lift 5 tonnes this week» counts the same kilos as «lifted» in the journal: own-weight exercises (push-ups, pull-ups, dips…) count too, not only barbells and dumbbells (#9). A quest this week's workouts already met is paid when the app opens.

<!-- tg
Исправлено: задание «Поднять 5 тонн за неделю» считает тот же вес, что и «поднято» в журнале, – вместе с отжиманиями, подтягиваниями и другими упражнениями со своим весом. Если на этой неделе уже набрано, задание засчитается при открытии приложения.
-->

## [1.2.0] - 2026-11-12

- How to do each exercise: every one of the 275 has a short description of the technique, on its page and on its card.
- Edit a past workout: change sets and exercises, the name, the note, the day, the start and how long it took. Records are worked out again; what the pets ate stays.
- Left and right apart: one-arm and one-leg exercises can be logged as L/R pairs; the next time and routines keep the pairs.
- Recovery on the gym screen shows resting and ready muscles together on one figure, with both lists under it.
- Fixed: «How to log it» gave pull-ups as the example for every bodyweight exercise; now the example names the exercise itself.

<!-- tg
Pumpling 1.2.0: у каждого упражнения появилось описание, как его выполнять. Оно есть на странице упражнения и в его карточке.
Прошедшую тренировку теперь можно изменить: подходы, упражнения, название, дату и длительность. Упражнения на одну руку или ногу можно записывать отдельно для левой и правой стороны.
В восстановлении уставшие и отдохнувшие мышцы показаны на одной схеме, а списки под ней.
Исправили подсказку «Как записывать»: раньше там у всех упражнений были подтягивания.
-->

## [1.1.0] - 2026-11-11

- 275 exercises instead of 140, each with a picture of a pet doing it; search understands other names and gym slang («разведение ног», «гравитрон»).
- Target muscles everywhere: tap any exercise picture – in a workout, a routine, a ready routine, the picker – for a card with the muscle map, how to log it and your best.
- Routines show what they work on one body, last time's sets for each exercise, how often you've done them, and a start button.
- A past workout reads like a story: the leading pet, plates and food earned, records in gold, the muscles worked, sets as chips.
- The journal: weeks as single cards with a day strip and a goal mark, older weeks folded, this month in three numbers.
- The gym: your leading pet comments on how training goes, and the next routine waits under «На сегодня»; recovery is always at hand.
- A new pet page: name and badges under the picture, poses, numbers, traits, what it ate, its place on the team.
- Fixed: eggs found while finishing a workout are dated by that workout.

<!-- tg
Pumpling 1.1.0: упражнений стало 275, и у каждого есть картинка. Поиск понимает другие названия, например «разведение ног» или «гравитрон».
Нажмите на картинку упражнения в любом месте, и откроется карточка с целевыми мышцами. В программах видно, что они тренируют, и что вы делали в прошлый раз.
Обновили журнал, страницы тренировки и питомца. В зале ведущий питомец подсказывает, как идут дела, а следующая программа ждёт в «На сегодня».
-->

## [1.0.0] - 2026-11-11

The first release of Pumpling.

- A workout log for weights, bodyweight, assisted, holds, cardio and timed activities: last time's sets with a nudge to beat them, records marked ahead, warm-up sets and RPE, a rest timer in the notification, a plate calculator, workouts logged afterwards.
- 140 exercises with search and filters, your own exercises and your own equipment.
- 33 ready routines for the gym, home and outdoors at three levels, with a look inside before taking one; your own routines; save any workout as a routine. A start always asks first.
- Twenty pets with abilities and natures: a team of three eats from every set and grows on rest days; eggs are found by how you train; grown pets take a build; rare colourings.
- A basement gym furnished with plates, its window showing the real time of day and weather in your town; weekly quests; sick leave.
- Stats by week, month, year and all time: highlights, muscles and balance, each exercise's progress, cardio and best efforts, records, strength standards and DOTS, weight and measurements with photos, a year in review.
- Fourteen kinds of share cards in feed and story sizes.
- An onboarding survey (where you train, your equipment, goals and level) that suggests the first routines; a reminder to weigh in and measure; first-visit hints on every screen.

<!-- tg
Pumpling – дневник тренировок с питомцами. Записывайте подходы, веса и кардио, а команда в маленьком зале тренируется вместе с вами и растёт в дни отдыха.
20 питомцев со своими способностями, яйца находятся в зависимости от того, как вы тренируетесь. 140 упражнений, свои упражнения и инвентарь, 33 готовые программы для зала, дома и улицы.
Много статистики: мышцы, прогресс каждого упражнения, рекорды, вес и замеры. 14 видов открыток для ленты и сторис.
-->
