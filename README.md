# Алматы: места (AlmatyPlaces)

Android-приложение на Jetpack Compose: каталог интересных мест Алматы. Места загружаются из REST API и сохраняются в Room, пользователь добавляет собственные места, отмечает избранное в облаке (Firebase) и определяет свой город по геолокации.

Итоговый проект курса Android Development (KBTU, осень 2026).

## Скриншоты

| Экран | Светлая тема | Тёмная тема |
|---|---|---|
| Список | ![](screenshots/list-light.png) | ![](screenshots/list-dark.png) |
| Детали | ![](screenshots/detail-light.png) | ![](screenshots/detail-dark.png) |
| Избранное | ![](screenshots/favorites-light.png) | ![](screenshots/favorites-dark.png) |
| Настройки | ![](screenshots/settings-light.png) | ![](screenshots/settings-dark.png) |
| Новое место | ![](screenshots/edit-light.png) | — |

Демо-видео основного сценария: [смотреть на Google Drive](https://drive.google.com/file/d/1mWzczzN2gEnSM8N91uezfg-cQazaf7Hf/view?usp=sharing)

Готовый debug APK: [GitHub Release v1.0](https://github.com/1-daniyar/AlmatyPlaces/releases/tag/v1.0)

## Возможности

- Регистрация, вход и выход (Firebase Auth), сессия сохраняется после перезапуска
- Список мест с поиском, фильтром по категории и сортировкой по названию
- Состояния Loading / Empty / Error с кнопкой «Повторить» на каждом экране с данными
- Кэш: места из API хранятся в Room и показываются без сети
- CRUD своих мест (Room): создание, просмотр, редактирование, удаление с подтверждением
- Избранное и отметка «Был здесь» в Firestore: `users/{uid}/favorites`
- Определение города по геолокации с runtime-разрешением (отказ показывает объяснение)
- Настройки в DataStore: тема (системная, светлая, тёмная) и сортировка
- Push-уведомления (Firebase Messaging) и аналитика экранов (Firebase Analytics)
- Своя тема Material 3 (светлая и тёмная), анимации переходов и элементов списка

## Архитектура

Clean Architecture с тремя слоями и общим DI-слоем. Зависимости идут только внутрь: `presentation` и `data` знают про `domain`, а `domain` не знает ни про Android, ни про Room, Retrofit или Firebase.

```mermaid
flowchart TD
    subgraph presentation["presentation (Compose, ViewModel, StateFlow)"]
        Route["Route (koinViewModel)"] --> Screen["Screen (stateless)"]
        Route --> VM["ViewModel: один на экран, StateFlow&lt;UiState&gt;"]
    end
    subgraph domain["domain (чистый Kotlin)"]
        UC["Use cases"]
        RI["Интерфейсы репозиториев"]
        M["Модели: Place, Favorite, AppSettings"]
    end
    subgraph data["data"]
        RImpl["Реализации репозиториев"]
        Room[("Room: places")]
        Api["Retrofit: PlacesApi"]
        FS[("Firestore: users/{uid}")]
        DS[("DataStore: settings")]
    end
    Screen -- "события" --> Route
    VM --> UC --> RI
    RImpl -. implements .-> RI
    RImpl --> Room & Api & FS & DS
    di["di: Koin-модули"] -. создаёт .-> VM & UC & RImpl
```

Поток данных односторонний: экран получает `UiState` и отправляет события вверх, ни один composable не обращается к репозиторию, DAO, API или Firebase. Room является единственным источником правды для мест: API только обновляет кэш.

### Дерево пакетов

```
com.example.almatyplaces
├── MainActivity.kt          единственная Activity: только setContent
├── MyApp.kt                 запуск Koin
├── PushService.kt           FirebaseMessagingService (зарегистрирован в манифесте)
├── presentation/
│   ├── app/                 AlmatyPlacesApp (тема + NavHost), AppViewModel
│   ├── navigation/          Routes, AppNavigation
│   ├── list/                ListScreen, ListViewModel, ListUiState, NearMeBanner
│   ├── detail/              DetailScreen, DetailViewModel, DetailUiState
│   ├── favorites/           FavoritesScreen, FavoritesViewModel, FavoritesUiState
│   ├── edit/                EditPlaceScreen, EditPlaceViewModel, EditPlaceUiState
│   ├── login/               LoginScreen, LoginViewModel
│   ├── settings/            SettingsScreen, SettingsViewModel
│   ├── components/          общие компоненты (ItemCard, FormTextField, EmptyState, ...)
│   ├── theme/               Theme, Type, Spacing
│   └── preview/             данные для @Preview
├── domain/
│   ├── model/               Place, PlaceDraft, Favorite, AppSettings, Failures
│   ├── repository/          интерфейсы репозиториев
│   ├── usecase/             бизнес-логика (Observe/Refresh/Save/Delete place, Toggle favorite, SignIn, ...)
│   └── util/                suspendRunCatching
├── data/
│   ├── local/               Room: AppDatabase, PlaceDao, PlaceEntity
│   ├── remote/              PlacesApi, PlaceDto, FavoriteDto
│   ├── mapper/              DTO и Entity -> модели domain
│   └── repository/          реализации репозиториев
└── di/                      Koin: network, database, firebase, data, domain, presentation
```

### Один тап через все слои: сердечко на карточке

1. `ItemCard` вызывает `onFavoriteClick` (`presentation/components/ItemCard.kt`).
2. `ListScreen` передаёт событие вверх, `ListRoute` связывает его с `ListViewModel::onFavoriteClick`.
3. `ListViewModel` вызывает `ToggleFavoriteUseCase` (`domain/usecase/FavoritesUseCases.kt`).
4. Use case обращается к интерфейсу `FavoritesRepository` и пишет событие в `AnalyticsRepository`.
5. `FavoritesRepositoryImpl` (`data/repository`) добавляет или удаляет документ `users/{uid}/favorites/{placeId}` в Firestore.
6. Firestore присылает новый снимок, `observe()` отдаёт `Flow`, `ListViewModel` объединяет его в `uiState` (`combine` + `stateIn`), экран перерисовывается.

## Запуск

1. Откройте проект в Android Studio и дождитесь Gradle Sync.
2. Firebase:
   - создайте проект в [Firebase Console](https://console.firebase.google.com) и добавьте Android-приложение с пакетом `com.example.almatyplaces`;
   - положите скачанный `google-services.json` в папку `app/`;
   - включите **Authentication → Sign-in method → Email/Password**;
   - создайте **Firestore Database** в production-режиме и опубликуйте правила из файла [`firestore.rules`](firestore.rules) (вкладка Rules). Тестовый режим не используется: каждый пользователь читает и пишет только `users/{uid}`.
3. API: места берутся с mock-сервера (`https://6ae970c41a7b15aaa510627d.mockapi.io/places`). Ключ не нужен. Адрес задан в `di/NetworkModule.kt`.
4. Запустите на эмуляторе или телефоне (minSdk 24).

Сборка debug APK: `./gradlew assembleDebug`, файл появится в `app/build/outputs/apk/debug/`.

Проверка: `./gradlew lint` и `./gradlew test`.

## Библиотеки

| Назначение | Библиотека |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation Compose, Coil |
| DI | Koin |
| Сеть | Retrofit + Gson |
| Локальные данные | Room (KSP), DataStore Preferences |
| Firebase | Auth, Firestore, Cloud Messaging, Analytics |
| Геолокация | Google Play Services Location |
| Асинхронность | Kotlin Coroutines, Flow |

## Таблица навыков: требование и файл

| Требование | Где реализовано |
|---|---|
| AR-1 слои | пакеты `presentation/`, `domain/`, `data/`, `di/` |
| AR-2 чистый domain | `domain/` (нет импортов `android.*`, Room, Retrofit, Firebase) |
| AR-3 репозитории | интерфейсы `domain/repository/PlacesRepository.kt`, реализации `data/repository/PlacesRepositoryImpl.kt` |
| AR-4 use cases | `domain/usecase/*.kt` |
| AR-5 один ViewModel на экран | `presentation/*/…ViewModel.kt`, `StateFlow<UiState>`, `MutableStateFlow` приватный |
| AR-6 UDF | `…Route` создаёт ViewModel, `…Screen` без состояния и без обращений к данным |
| AR-7 DI | `di/*.kt`, `MyApp.kt` |
| AR-8 мапперы | `data/mapper/Mappers.kt` |
| AR-9 одна Activity | `MainActivity.kt` |
| AR-10 Service | `PushService.kt`, `AndroidManifest.xml` |
| FN-2 CRUD | `domain/usecase/PlacesUseCases.kt`, `data/repository/PlacesRepositoryImpl.kt`, `presentation/edit/` |
| FN-3 навигация с аргументом | `presentation/navigation/AppNavigation.kt` (`detail/{placeId}`, `edit?placeId=`) |
| FN-4 Retrofit | `data/remote/PlacesApi.kt`, `di/NetworkModule.kt` |
| FN-5 Loading / Empty / Error | `presentation/components/StateViews.kt`, `EmptyState.kt`, экраны списка, деталей, избранного |
| FN-6 Room | `data/local/PlaceDao.kt` (возвращает `Flow`), `PlaceEntity.kt`, `AppDatabase.kt` |
| FN-7 DataStore | `data/repository/SettingsRepositoryImpl.kt`, `presentation/settings/` |
| FN-8 кэш | `PlacesRepositoryImpl.refresh()` пишет в Room, список читает только Room |
| FN-9 поворот | состояние во ViewModel, поля форм через `rememberSaveable` |
| FN-10 корутины | `viewModelScope`, `withContext(Dispatchers.IO)` в `PlacesRepositoryImpl` |
| FN-11 Flow | `stateIn` и `catch` во всех ViewModel |
| FN-12 разрешение | `presentation/list/ListScreen.kt` (запрос), `NearMeBanner.kt` (объяснение), `LocationRepositoryImpl.kt` |
| FN-13 Auth | `data/repository/AuthRepositoryImpl.kt`, `presentation/login/` |
| FN-14 Firestore | `FavoritesRepositoryImpl.kt` (`users/{uid}/favorites`), правила `firestore.rules` |
| UI-3 тема | `presentation/theme/Theme.kt`, `Type.kt` |
| UI-10 state hoisting | `…Screen` получают состояние и лямбды |
| CQ-1…CQ-4 | `domain/util/SuspendRunCatching.kt`, `res/values/strings.xml` |

## Автор

Данияр Оспанов, KBTU, Android Development, осень 2026.
