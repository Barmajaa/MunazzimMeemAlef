# Project Structure

This diagram summarizes the current project layout. Kotlin files are grouped by package and responsibility.

```mermaid
flowchart TD
    root["MunazzimMeemAlef/"]

    root --> projectFiles["Project and Gradle configuration"]
    projectFiles --> rootDocs["README.md · LICENSE · PROJECT_STRUCTURE.md · DATABASE_SCHEMA.md · CHANGELOG.md · ROADMAP.md"]
    projectFiles --> rootSettings["settings.gradle.kts · build.gradle.kts · gradle.properties"]
    projectFiles --> rootTools[".gitignore · MunazzimMeemAlef.iml · gradlew · gradlew.bat"]
    projectFiles --> gradleConfig["gradle/"]
    gradleConfig --> versionCatalog["libs.versions.toml · gradle-daemon-jvm.properties"]
    gradleConfig --> wrapper["wrapper/"]
    projectFiles --> buildSrc["buildSrc/build.gradle.kts"]

    root --> desktopApp["desktopApp/"]
    desktopApp --> desktopBuild["build.gradle.kts"]
    desktopApp --> desktopMain["src/main/kotlin/.../Main.kt · desktop entry point"]

    root --> shared["shared/ · Kotlin Multiplatform module"]
    shared --> sharedBuild["build.gradle.kts"]
    shared --> src["src/"]
    src --> commonMain["commonMain/ · shared app code"]
    src --> jvmMain["jvmMain/ · JVM-specific implementations"]
    src --> commonTest["commonTest/ · shared unit tests"]
    src --> jvmTest["jvmTest/ · JVM integration and UI tests"]
    commonTest --> commonTestPackages["application/ · domain/ · presentation/"]
    jvmTest --> jvmTestPackages["data/database/ · data/repository/ · platform/ · presentation/"]

    commonMain --> commonKotlin["kotlin/com/barmajaa/munazzimmeemalef/"]
    commonKotlin --> application["application/ · services, error handling, logging"]
    commonKotlin --> data["data/ · database manager and SQLDelight repositories"]
    commonKotlin --> domain["domain/ · models, repository contracts, use cases, errors"]
    commonKotlin --> platform["platform/ · platform contracts"]
    commonKotlin --> presentation["presentation/ · app UI, calendar, components, navigation, screens, theme"]
    commonMain --> sqlDelight["sqldelight/"]
    sqlDelight --> schema["com/.../data/database/AppDatabase.sq · schema and queries"]
    sqlDelight --> migrations["migrations/ · versioned .sqm files"]
    sqlDelight --> snapshots["databases/ · versioned schema snapshots"]
    commonMain --> composeResources["composeResources/"]
    composeResources --> resourceDrawable["drawable/ · app icon"]
    composeResources --> resourceFont["font/ · source font assets, excluded from JVM distribution artifacts"]
    composeResources --> resourceValues["values/strings.xml"]

    jvmMain --> jvmDatabase["data/database/ · SQLite JDBC driver"]
    jvmMain --> jvmPlatform["platform/ · JVM platform and data management"]
    jvmMain --> jvmCalendar["presentation/calendar/ · JVM calendar implementations"]

    root --> docs["docs/"]
    docs --> generalDocs["Conventions · Git workflow · project plan and management"]
    docs --> architectureDocs["architecture/ · architecture, layers, modules, data flow, decisions"]
    docs --> databaseDocs["database/DATABASE.md"]
    docs --> designDocs["design/DESIGN_SYSTEM.md"]

    root --> designs["designs/ · application icons"]
    root --> resources["resources/fonts/ · Thmanyah font source files; NOTICE.md links to the official online license; repository copies remain under review"]
    root --> localDatabase["munazzim.db · local database file"]
    root --> releases["releases/v1.0.0/ · draft release notes; unpublished"]
```