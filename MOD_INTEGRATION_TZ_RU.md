# ТЗ по интеграции новых настроек

Новые настройки уже добавлены в `maledictom_difficulty` и готовы к привязке:

- `ATLAS_ENABLED`
- `CURSED_RING_DOUBLE_DAMAGE`
- `CURSED_RING_ETERNAL_FIRE`
- `CURSED_RING_ENDER_CHEST`
- `ACCESSORY_ZOOM`
- `CURSED_RING_NEUTRAL_AGGRO`

Также напоминание по уже существующей настройке:

- `HEART_DROPS` / `"Осколки души"`
  - summary: `Настраивает выпадение "осколков души" после смерти игрока.`
  - tooltip: `При достижении определенного уровня персонажа, после смерти игрок начнёт терять "осколки души" - сердечки.`
  - `ON`: выпадают с 0 уровня
  - `SEMI`: выпадают с 30 уровня
  - `OFF`: не выпадают

## Antique Atlas

Мод: `antique-atlas-3.1.2+1.20.jar`

Цель:

- сделать работу атласа опциональной даже после создания мира
- `ATLAS_ENABLED = ON`: атлас работает по бинду как сейчас
- `ATLAS_ENABLED = OFF`: атлас не открывается и не должен выполнять полезных действий

Точные точки:

- `folk.sisby.antique_atlas.AntiqueAtlasKeybindings.onClientTick`
  - сейчас при нажатии бинда вызывает `AntiqueAtlas.openAtlasScreen()`
- `folk.sisby.antique_atlas.AntiqueAtlas.openAtlasScreen`
  - это основная точка открытия экрана атласа

Что сделать:

- добавить зависимость на `maledictom_difficulty` jar
- перед открытием атласа проверить `ATLAS_ENABLED`
- если настройка выключена:
  - не открывать `AtlasScreen`
  - метод должен просто завершаться без побочного эффекта

Важно:

- проверка должна стоять именно в логике открытия, а не только в keybind-обработчике
- это нужно для того, чтобы атлас не открылся через альтернативный путь, если такой появится позже

## Enigmatic Legacy

Мод: `EnigmaticLegacy-2.30.1.jar`

Нужные настройки:

- `HEART_DROPS`
- `CURSED_RING_DOUBLE_DAMAGE`
- `CURSED_RING_ETERNAL_FIRE`
- `CURSED_RING_ENDER_CHEST`
- `CURSED_RING_NEUTRAL_AGGRO`

### Осколки души

Что сделать:

- привязать текущую механику потери `Soul Crystal` / `"осколков души"` к нашей настройке `HEART_DROPS`
- `ON`: механика работает с порогом `0`
- `SEMI`: механика работает с порогом `30`
- `OFF`: механика полностью отключена

### Двойной входящий урон от Кольца Семи проклятий

Точка:

- `com.aizistral.enigmaticlegacy.items.CursedRing`
  - в нём уже есть конфиг-параметр `painMultiplier`

Что сделать:

- если `CURSED_RING_DOUBLE_DAMAGE = OFF`, эффект увеличенного входящего урона от `CursedRing` не должен применяться
- ванильный/обычный урон должен проходить без дополнительного множителя кольца
- если `ON`, оставить текущее поведение

### Вечный огонь от Кольца Семи проклятий

Признаки механики:

- в моде есть `assets/enigmaticlegacy/textures/gui/firebar.png`
- в моде есть `MoltenHeartEffect`, но нужный нам функционал относится именно к проклятию кольца

Что сделать:

- найти код, который удерживает игрока в горении из-за `CursedRing`
- если `CURSED_RING_ETERNAL_FIRE = OFF`, убрать именно бесконечное/принудительно поддерживаемое горение от кольца
- обычное ванильное горение должно остаться
- если `ON`, оставить текущее поведение

Важно:

- нужно отключать только проклятый перманентный огонь от кольца
- нельзя ломать обычный огонь, лаву, фаерболы и т.д.

### Эндер-сундук от Кольца Семи проклятий

Точные точки:

- `com.aizistral.enigmaticlegacy.handlers.EnigmaticKeybindHandler.onKeyInput`
  - по бинду шлёт `PacketEnderRingKey`
- `com.aizistral.enigmaticlegacy.packets.server.PacketEnderRingKey.handle`
  - сейчас открывает эндер-сундук, если у игрока есть либо `ENDER_RING`, либо `CURSED_RING`

Что сделать:

- если `CURSED_RING_ENDER_CHEST = OFF`:
  - `CURSED_RING` не должен давать доступ к эндер-сундуку
  - `ENDER_RING` должен продолжать работать
- если `ON`, поведение оставить как сейчас

Технически:

- в `PacketEnderRingKey.handle` разделить проверку `ENDER_RING` и `CURSED_RING`
- допуск по `CURSED_RING` завязать на `maledictom_difficulty`

### Агр нейтральных мобов от Кольца Семи проклятий

Точка:

- `com.aizistral.enigmaticlegacy.items.CursedRing`
  - уже есть параметры `neutralAngerRange`, `neutralXRayRange`, `neutralAngerBlacklist`

Режимы:

- `ON`: агрятся все нейтральные мобы
- `SEMI`: агрятся все, кроме эндерменов
- `OFF`: дополнительный агр нейтралов от кольца отключён

Что сделать:

- найти логику, которая инициирует агр нейтральных мобов из-за `CursedRing`
- завязать её на `CURSED_RING_NEUTRAL_AGGRO`
- в `SEMI` исключить именно эндерменов из этого дополнительного агра

Важно:

- в `SEMI` эндермены всё ещё должны агриться на взгляд в глаза или удар
- то есть нужно убрать только искусственный агр от кольца, а не ванильное поведение эндерменов

## Chloride

Мод в сборке: `chloride-FORGE-mc1.20.1-v1.7.5.jar`

Нужная настройка:

- `ACCESSORY_ZOOM`

Точные точки:

- `me.srrapero720.chloride.impl.Zoom.getZoomState`
  - сейчас выбирает состояние зума в зависимости от трубы и/или `enigmaticlegacy:enigmatic_eye`
- `me.srrapero720.chloride.impl.Zoom.hasSpyglass`
- `me.srrapero720.chloride.impl.Zoom.isMatchingEnigmaticEye`
- внешние точки применения:
  - `Zoom.onMouseScrolling`
  - `Zoom.onGetFovEvent`

Текущее поведение по коду:

- только труба: зум `3x`, max `45x`, скролл есть
- только Око: зум `5x`, max `5x`, скролла нет
- труба + Око: зум `3x`, max `50x`, скролл есть
- без предметов: зума нет

Что сделать:

- если `ACCESSORY_ZOOM = ON`, оставить текущее поведение как есть
- если `ACCESSORY_ZOOM = OFF`, вернуть старую логику свободного зума без обязательной трубы/Ока

Технически:

- удобнее всего добавить раннюю проверку в `Zoom.getZoomState`
- при `OFF` возвращать состояние старого свободного зума
- при этом не должно показываться сообщение `chloride.zoom.no_accessory`

Важно:

- это клиентская механика
- если доступ к состоянию мира/настройки идёт не напрямую, нужен отдельный sync этой настройки в клиент
