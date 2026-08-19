<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0F2027,50:203A43,100:2C5364&height=180&section=header&text=TicketinApp%20Mobile&fontSize=40&fontColor=ffffff&animation=fadeIn&fontAlignY=36&desc=Kotlin%20%2F%20Jetpack%20Compose%20Client&descAlignY=54&descAlign=50" width="100%"/>

<div align="center">
  <a href="https://github.com/berat-erkul/TicketinApp"><img src="https://img.shields.io/badge/System_Overview-TicketinApp-2C5364?style=for-the-badge" /></a>
</div>

<p align="center">
A native Android client for a task/project ticketing system, built with Kotlin and Jetpack Compose. It talks to a set of Spring Boot microservices through an API gateway and authenticates users against Keycloak.
</p>

<p align="center">
This app is the mobile front end of a larger microservices system. The backend (config server, service discovery, gateway, and domain services) and a web UI counterpart live in separate repositories — see the main project: <a href="https://github.com/berat-erkul/TicketinApp">TicketinApp</a>.
</p>

<div align="center">

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-BOM_2024.09.00-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Material3](https://img.shields.io/badge/Material_3-757575?style=for-the-badge&logo=materialdesign&logoColor=white)
![Hilt](https://img.shields.io/badge/Hilt-2.59.2-34A853?style=for-the-badge&logo=dagger&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-2.9.0-48B983?style=for-the-badge)
![OkHttp](https://img.shields.io/badge/OkHttp-4.12.0-3E4348?style=for-the-badge)
![Coroutines](https://img.shields.io/badge/Coroutines-async-0F2027?style=for-the-badge&logo=kotlin&logoColor=white)
![Coil](https://img.shields.io/badge/Coil-image_loading-FF6F00?style=for-the-badge)
![Keycloak](https://img.shields.io/badge/Keycloak-OAuth2%2FOIDC-4D4D4D?style=for-the-badge&logo=keycloak&logoColor=white)
![Gemini](https://img.shields.io/badge/Google_Generative_AI-Gemini-8E75B2?style=for-the-badge&logo=google&logoColor=white)

</div>

## 🛠️ Tech Stack

- **Kotlin** 2.2.10, **Jetpack Compose** (BOM 2024.09.00), Material 3
- **Hilt** 2.59.2 for dependency injection
- **Retrofit** 2.9.0 + **OkHttp** 4.12.0 for networking, Gson for serialization
- **Coroutines** for async work
- **Jetpack Navigation Compose** for screen navigation
- **DataStore Preferences** for local token storage
- **Coil** for async image loading
- **Google Generative AI (Gemini)** client, used for AI-assisted image search queries
- **Keycloak** (OAuth2 / OpenID Connect, resource owner password flow) for authentication
- Min SDK 24, target/compile SDK 36

## ✨ Features

- 🔐 **Authentication**: login against Keycloak, access/refresh token handling via an `AuthInterceptor` and `TokenAuthenticator`, role-based home screen routing (Admin / Manager / other roles land on different start screens)
- ✅ **Task management**: create, view, update, and delete tasks, including a status update flow (`CreateTaskScreen`, `TaskDetailScreen`, `TaskListScreen`, `TaskListViewModel`, `TaskDetailViewModel`)
- 📁 **Project management**: create, view, and update projects, with AI-assisted cover image generation
- 👥 **User management (admin)**: create, view, update, and delete users, including role assignment (`CreateUserScreen`, `UserDetailScreen`, `UsersListScreen`)
- 🖼️ **Image generation**: `ImageGenerator` uses Gemini to turn a project name/description into an optimized search query, then fetches a matching photo from Pexels (with Freepik and a static fallback image as backups), cached locally via `ProjectImageStore`
- 🎨 **UI/UX polish**: consistent loading / error / empty states via a shared `UiState` sealed class, a role-aware `BottomNavBar`, and reusable Compose components (`TaskFlowComponents`)
- 🏗️ **Architecture**: MVVM with a repository layer (`data/repository`) sitting behind domain interfaces (`domain/repository`), Retrofit API definitions per resource (`UserApi`, `TaskApi`, `ProjectApi`, plus `PexelsApi`/`FreepikApi`), and Hilt modules for network and repository wiring

## 🚀 Running the Project

1. Open the project in Android Studio (Kotlin/Compose support required).
2. Copy `local.properties.example` to `local.properties` and fill in the required values (see Configuration below).
3. Make sure the backend is running: Keycloak, the discovery service, the config service, the API gateway, and the user/task/project services all need to be up and reachable at the URLs configured in `local.properties`. See [TicketinApp](https://github.com/berat-erkul/TicketinApp) for how to start the full stack.
4. Build and run on an emulator or device. The default URLs (`10.0.2.2`) target an emulator talking to services running on the host machine.

Standard Gradle build also works from the command line:

```bash
./gradlew assembleDebug
```

## ⚙️ Configuration

All environment-specific values are read from `local.properties` at build time (via `secret(...)` in `app/build.gradle.kts`) and exposed to the app through `BuildConfig`. This file is git-ignored and never committed. Use `local.properties.example` as a starting point:

| Key | Purpose |
| --- | --- |
| `keycloak.url` | Base URL of the Keycloak server |
| `gateway.url` | Base URL of the API gateway |
| `KEYCLOAK_CLIENT_SECRET` | Client secret for the Keycloak client used by the app |
| `PEXELS_API_KEY` | API key for Pexels (stock photo search) |
| `FREEPIK_API_KEY` | API key for Freepik (fallback image source) |
| `GEMINI_API_KEY` | API key for Google's Generative AI (query optimization for image search) |

None of these values are stored in source control; each developer supplies their own.

## 🔗 Related Services

This app is one part of a larger system. Backend and web components:

| Service | Description |
| --- | --- |
| [TicketinApp](https://github.com/berat-erkul/TicketinApp) | Main system repository |
| [config-service-LAB](https://github.com/berat-erkul/config-service-LAB) | Centralized configuration |
| [discovery-service-LAB](https://github.com/berat-erkul/discovery-service-LAB) | Service discovery (Eureka) |
| [gateway-service-LAB](https://github.com/berat-erkul/gateway-service-LAB) | API gateway |
| [user-service-LAB](https://github.com/berat-erkul/user-service-LAB) | User domain service |
| [task-service-LAB](https://github.com/berat-erkul/task-service-LAB) | Task domain service |
| [project-service-LAB](https://github.com/berat-erkul/project-service-LAB) | Project domain service |
| [web-ui-service-LAB](https://github.com/berat-erkul/web-ui-service-LAB) | Web front end counterpart to this app |

<div align="center">

<a href="https://github.com/berat-erkul/TicketinApp"><img src="https://img.shields.io/badge/⬅_Back_to-TicketinApp_Backend-0F2027?style=for-the-badge" /></a>

</div>
