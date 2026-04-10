# 📰 Pro-News Discovery App

A production-ready Android news application built with **Kotlin**, **Jetpack Compose**, and **Clean Architecture**.

---

## 📸 Features

| Feature | Details |
|---|---|
| Home Screen | Paginated news list, infinite scroll, pull-to-refresh |
| Search Screen | Real-time debounced search (500 ms) with pagination |
| Detail Screen | Full article view, share, open in browser |
| Offline Support | Room DB caching, offline banner, stale data display |
| Error Handling | Loading / Success / Error / Empty states + shimmer |
| Security | API key via `local.properties` → `BuildConfig` → OkHttp Interceptor |

---

## 🏗 Architecture

```
Clean Architecture (3 layers)
├── data/
│   ├── remote/          Retrofit + OkHttp + ApiKeyInterceptor
│   ├── local/           Room DB + DAO + Entities
│   ├── repository/      NewsRepositoryImpl (network-first + cache fallback)
│   └── mapper/          DTO ↔ Entity ↔ Domain mappers
├── domain/
│   ├── model/           NewsArticle, Source, Resource<T>
│   ├── repository/      NewsRepository (interface)
│   └── usecase/         GetNewsUseCase, SearchNewsUseCase
└── ui/
    ├── navigation/      NavGraph (type-safe Compose Navigation)
    ├── screens/         HomeScreen, SearchScreen, DetailScreen
    ├── viewmodel/       HomeViewModel, SearchViewModel, DetailViewModel
    ├── components/      NewsCard, ShimmerCard, ErrorView, EmptyView, …
    └── theme/           Color, Type, Theme (Material 3)
```

---

## 🚀 Quick Start

### 1. Clone the repo

```bash
git clone https://github.com/youruser/ProNewsDiscoveryApp.git
cd ProNewsDiscoveryApp
```

### 2. Add your API key

Open (or create) `local.properties` in the **project root** and add:

```properties
NEWS_API_KEY=your_actual_api_key_here
```

> 🔑 Get a free key at **https://newsapi.org/register**
> ⚠️  `local.properties` is in `.gitignore` — it will never be committed.

### 3. Build & Run

Open in **Android Studio Hedgehog** (or newer) and click ▶ Run.

---

## 🔧 Tech Stack

| Layer | Library |
|---|---|
| UI | Jetpack Compose + Material 3 |
| DI | Hilt (Dagger-Hilt) |
| Network | Retrofit 2 + OkHttp 4 |
| Image loading | Coil 2 |
| Local DB | Room 2 |
| Navigation | Navigation Compose |
| Async | Coroutines + Flow + StateFlow |
| Logging | Timber |

---

## 🔐 Security

The API key is **never** hardcoded in source files.

Flow:
```
local.properties
    └─► app/build.gradle.kts  (BuildConfig field)
            └─► ApiKeyInterceptor  (attached to every OkHttp request)
                    └─► NewsApiService  (Retrofit interface — no key visible)
```

---

## 📄 API

- **Base URL**: `https://newsapi.org/v2/`
- **Endpoint**: `GET /everything`
- **Params**: `q`, `from`, `sortBy`, `page`, `pageSize`, `language`
- **Default query**: `tesla`
- **Page size**: 20 articles per page

---

## 📦 Module Structure

```
app/src/main/java/com/pronews/app/
├── ProNewsApplication.kt          @HiltAndroidApp
├── MainActivity.kt                @AndroidEntryPoint
├── data/
│   ├── remote/
│   │   ├── NewsApiService.kt      Retrofit interface
│   │   ├── dto/
│   │   │   └── NewsResponseDto.kt ArticleDto, SourceDto
│   │   └── interceptor/
│   │       └── ApiKeyInterceptor.kt OkHttp Interceptor
│   ├── local/
│   │   ├── NewsDatabase.kt        Room @Database
│   │   ├── NewsDao.kt             @Dao queries
│   │   └── entity/
│   │       └── ArticleEntity.kt   @Entity
│   ├── mapper/
│   │   └── ArticleMapper.kt       DTO ↔ Entity ↔ Domain
│   └── repository/
│       └── NewsRepositoryImpl.kt  Network-first + cache fallback
├── domain/
│   ├── model/
│   │   ├── NewsArticle.kt
│   │   ├── Source.kt
│   │   └── Resource.kt            Sealed class (Loading/Success/Error)
│   ├── repository/
│   │   └── NewsRepository.kt      Interface
│   └── usecase/
│       ├── GetNewsUseCase.kt
│       └── SearchNewsUseCase.kt
├── ui/
│   ├── navigation/
│   │   └── NavGraph.kt
│   ├── screens/
│   │   ├── home/HomeScreen.kt
│   │   ├── search/SearchScreen.kt
│   │   └── detail/DetailScreen.kt
│   ├── viewmodel/
│   │   ├── HomeViewModel.kt       Infinite scroll, pagination
│   │   ├── SearchViewModel.kt     500 ms debounce
│   │   └── DetailViewModel.kt     SavedStateHandle nav args
│   ├── components/
│   │   ├── NewsCard.kt
│   │   └── UiComponents.kt        Shimmer, Error, Empty, Pagination
│   └── theme/
│       ├── Color.kt
│       ├── Type.kt
│       └── Theme.kt
└── di/
    ├── AppModule.kt               Binds Repository
    ├── NetworkModule.kt           Retrofit, OkHttp, Interceptors
    └── DatabaseModule.kt          Room DB + DAO
```

---

## 🧪 Testing

Unit and integration test stubs are scaffolded. To add tests:

```kotlin
// Example: use-case unit test
@Test
fun `getNews emits loading then success`() = runTest {
    val fakeRepo = FakeNewsRepository()
    val useCase  = GetNewsUseCase(fakeRepo)
    useCase("tesla").test {
        assertIs<Resource.Loading<*>>(awaitItem())
        assertIs<Resource.Success<*>>(awaitItem())
        awaitComplete()
    }
}
```

---

## 📝 License

MIT © 2026 Pro News Discovery App
