import SwiftUI

private enum VaultColors {
    static let background = Color(red: 0.075, green: 0.067, blue: 0.102)
    static let surface = Color(red: 0.125, green: 0.110, blue: 0.165)
    static let raised = Color(red: 0.185, green: 0.165, blue: 0.235)
    static let accent = Color(red: 0.850, green: 1.000, blue: 0.290)
    static let muted = Color.white.opacity(0.64)
}

private enum VaultTab: Hashable {
    case home, search, library, downloads, settings

    var title: String {
        switch self {
        case .home: return "Главная"
        case .search: return "Поиск"
        case .library: return "Библиотека"
        case .downloads: return "Загрузки"
        case .settings: return "Настройки"
        }
    }

    var symbol: String {
        switch self {
        case .home: return "house.fill"
        case .search: return "magnifyingglass"
        case .library: return "books.vertical.fill"
        case .downloads: return "arrow.down.circle.fill"
        case .settings: return "gearshape.fill"
        }
    }
}

struct ContentView: View {
    @State private var selectedTab: VaultTab = .home

    var body: some View {
        TabView(selection: $selectedTab) {
            HomeScreen()
                .tabItem { Label(VaultTab.home.title, systemImage: VaultTab.home.symbol) }
                .tag(VaultTab.home)

            SearchScreen()
                .tabItem { Label(VaultTab.search.title, systemImage: VaultTab.search.symbol) }
                .tag(VaultTab.search)

            PlaceholderScreen(
                title: "Библиотека",
                symbol: "books.vertical",
                message: "Личная медиатека, списки и история просмотра появятся после переноса хранилища."
            )
            .tabItem { Label(VaultTab.library.title, systemImage: VaultTab.library.symbol) }
            .tag(VaultTab.library)

            PlaceholderScreen(
                title: "Загрузки",
                symbol: "arrow.down.circle",
                message: "Очередь загрузок и офлайн-воспроизведение будут реализованы отдельным этапом."
            )
            .tabItem { Label(VaultTab.downloads.title, systemImage: VaultTab.downloads.symbol) }
            .tag(VaultTab.downloads)

            SettingsScreen()
                .tabItem { Label(VaultTab.settings.title, systemImage: VaultTab.settings.symbol) }
                .tag(VaultTab.settings)
        }
        .tint(VaultColors.accent)
        .toolbarBackground(VaultColors.surface, for: .tabBar)
        .toolbarBackground(.visible, for: .tabBar)
        .preferredColorScheme(.dark)
    }
}

private struct HomeScreen: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                HStack(spacing: 12) {
                    Image(systemName: "square.stack.3d.up.fill")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundStyle(VaultColors.background)
                        .frame(width: 42, height: 42)
                        .background(VaultColors.accent, in: RoundedRectangle(cornerRadius: 13))

                    VStack(alignment: .leading, spacing: 2) {
                        Text("ANIMEVAULT")
                            .font(.system(size: 16, weight: .black, design: .rounded))
                            .tracking(1.8)
                            .foregroundStyle(.white)
                        Text("ВАША КОЛЛЕКЦИЯ. ВАШ РИТМ.")
                            .font(.system(size: 9, weight: .semibold))
                            .tracking(1.1)
                            .foregroundStyle(VaultColors.muted)
                    }

                    Spacer()

                    Text("iOS PREVIEW")
                        .font(.system(size: 9, weight: .bold))
                        .tracking(0.8)
                        .foregroundStyle(VaultColors.accent)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 7)
                        .background(VaultColors.accent.opacity(0.12), in: Capsule())
                }

                VStack(alignment: .leading, spacing: 15) {
                    Text("Новая глава AnimeVault")
                        .font(.system(size: 29, weight: .bold, design: .rounded))
                        .foregroundStyle(.white)
                        .fixedSize(horizontal: false, vertical: true)

                    Text("Начинаем перенос приложения на iPhone. Знакомая эстетика Vault остаётся, а функции будут появляться по мере нативной реализации.")
                        .font(.system(size: 15))
                        .lineSpacing(4)
                        .foregroundStyle(VaultColors.muted)

                    HStack(spacing: 8) {
                        Image(systemName: "hammer.fill")
                        Text("Первый этап разработки")
                    }
                    .font(.system(size: 12, weight: .bold))
                    .foregroundStyle(VaultColors.background)
                    .padding(.horizontal, 13)
                    .padding(.vertical, 9)
                    .background(VaultColors.accent, in: Capsule())
                }
                .padding(23)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(
                    LinearGradient(
                        colors: [VaultColors.raised, VaultColors.surface],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    ),
                    in: RoundedRectangle(cornerRadius: 27)
                )
                .overlay(alignment: .topTrailing) {
                    Circle()
                        .stroke(.white.opacity(0.06), lineWidth: 1)
                        .frame(width: 170, height: 170)
                        .offset(x: 55, y: -70)
                        .clipped()
                }

                VStack(alignment: .leading, spacing: 14) {
                    Text("ЧТО ПЕРЕНОСИМ")
                        .font(.system(size: 11, weight: .heavy))
                        .tracking(1.5)
                        .foregroundStyle(VaultColors.muted)

                    VStack(spacing: 0) {
                        FeatureRow(
                            symbol: "sparkles.tv",
                            title: "Онлайн-каталог",
                            detail: "Поиск и подключённые аниме-источники"
                        )
                        Divider().overlay(.white.opacity(0.07))
                        FeatureRow(
                            symbol: "play.rectangle.fill",
                            title: "Видеоплеер",
                            detail: "Просмотр, субтитры и продолжение серии"
                        )
                        Divider().overlay(.white.opacity(0.07))
                        FeatureRow(
                            symbol: "arrow.down.to.line",
                            title: "Офлайн-доступ",
                            detail: "Загрузки и локальная медиатека"
                        )
                        Divider().overlay(.white.opacity(0.07))
                        FeatureRow(
                            symbol: "person.crop.circle",
                            title: "Синхронизация",
                            detail: "Профиль, списки и прогресс просмотра"
                        )
                    }
                    .padding(.horizontal, 15)
                    .background(VaultColors.surface, in: RoundedRectangle(cornerRadius: 22))
                }

                Text("Сейчас это установочный preview-каркас. Онлайн-поиск, авторизация, загрузки и воспроизведение ещё не подключены.")
                    .font(.system(size: 12))
                    .lineSpacing(3)
                    .foregroundStyle(VaultColors.muted)
                    .padding(.horizontal, 2)
            }
            .padding(.horizontal, 20)
            .padding(.top, 16)
            .padding(.bottom, 30)
        }
        .background(VaultColors.background.ignoresSafeArea())
    }
}

private struct FeatureRow: View {
    let symbol: String
    let title: String
    let detail: String

    var body: some View {
        HStack(spacing: 13) {
            Image(systemName: symbol)
                .font(.system(size: 17, weight: .semibold))
                .foregroundStyle(VaultColors.accent)
                .frame(width: 38, height: 38)
                .background(VaultColors.accent.opacity(0.10), in: RoundedRectangle(cornerRadius: 12))

            VStack(alignment: .leading, spacing: 4) {
                Text(title)
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(.white)
                Text(detail)
                    .font(.system(size: 11))
                    .foregroundStyle(VaultColors.muted)
                    .fixedSize(horizontal: false, vertical: true)
            }

            Spacer(minLength: 4)

            Circle()
                .fill(VaultColors.accent.opacity(0.8))
                .frame(width: 6, height: 6)
        }
        .padding(.vertical, 13)
    }
}

private struct SearchScreen: View {
    @State private var query = ""

    var body: some View {
        VStack(alignment: .leading, spacing: 22) {
            Text("Поиск")
                .font(.system(size: 32, weight: .bold, design: .rounded))
                .foregroundStyle(.white)

            HStack(spacing: 11) {
                Image(systemName: "magnifyingglass")
                    .foregroundStyle(VaultColors.muted)
                TextField("Название аниме", text: $query)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .foregroundStyle(.white)
            }
            .padding(15)
            .background(VaultColors.surface, in: RoundedRectangle(cornerRadius: 16))

            Spacer()

            PlaceholderContent(
                symbol: "magnifyingglass",
                title: query.isEmpty ? "Что будем смотреть?" : "Поиск ещё не подключён",
                message: query.isEmpty
                    ? "Здесь появится поиск по каталогам AnimeVault."
                    : "Подключение AniLiberty, AnimeVost и остальных источников — следующий этап."
            )

            Spacer()
        }
        .padding(20)
        .background(VaultColors.background.ignoresSafeArea())
    }
}

private struct SettingsScreen: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                Text("Настройки")
                    .font(.system(size: 32, weight: .bold, design: .rounded))
                    .foregroundStyle(.white)

                VStack(spacing: 0) {
                    SettingsRow(title: "Приложение", value: "AnimeVault iOS")
                    Divider().overlay(.white.opacity(0.07))
                    SettingsRow(title: "Версия", value: "0.1.0 · Preview")
                    Divider().overlay(.white.opacity(0.07))
                    SettingsRow(title: "Платформа", value: "iOS 17 и новее")
                    Divider().overlay(.white.opacity(0.07))
                    SettingsRow(title: "Сборка", value: "Unsigned IPA")
                }
                .padding(.horizontal, 16)
                .background(VaultColors.surface, in: RoundedRectangle(cornerRadius: 20))

                Text("Эта сборка нужна для проверки установки и базовой оболочки. Она пока не заменяет Android-версию и не содержит её полного набора функций.")
                    .font(.system(size: 13))
                    .lineSpacing(4)
                    .foregroundStyle(VaultColors.muted)
            }
            .padding(20)
        }
        .background(VaultColors.background.ignoresSafeArea())
    }
}

private struct SettingsRow: View {
    let title: String
    let value: String

    var body: some View {
        HStack {
            Text(title)
                .font(.system(size: 14, weight: .medium))
                .foregroundStyle(.white)
            Spacer()
            Text(value)
                .font(.system(size: 13))
                .foregroundStyle(VaultColors.muted)
        }
        .padding(.vertical, 15)
    }
}

private struct PlaceholderScreen: View {
    let title: String
    let symbol: String
    let message: String

    var body: some View {
        VStack(spacing: 20) {
            Text(title)
                .font(.system(size: 32, weight: .bold, design: .rounded))
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity, alignment: .leading)

            Spacer()

            PlaceholderContent(symbol: symbol, title: title, message: message)

            Spacer()
        }
        .padding(20)
        .background(VaultColors.background.ignoresSafeArea())
    }
}

private struct PlaceholderContent: View {
    let symbol: String
    let title: String
    let message: String

    var body: some View {
        VStack(spacing: 13) {
            Image(systemName: symbol)
                .font(.system(size: 31, weight: .medium))
                .foregroundStyle(VaultColors.accent)
                .frame(width: 74, height: 74)
                .background(VaultColors.accent.opacity(0.10), in: RoundedRectangle(cornerRadius: 24))

            Text(title)
                .font(.system(size: 19, weight: .bold, design: .rounded))
                .foregroundStyle(.white)
                .multilineTextAlignment(.center)

            Text(message)
                .font(.system(size: 14))
                .lineSpacing(4)
                .foregroundStyle(VaultColors.muted)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(24)
        .frame(maxWidth: .infinity)
        .background(VaultColors.surface, in: RoundedRectangle(cornerRadius: 24))
    }
}
