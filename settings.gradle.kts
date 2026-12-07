// GitHub Actions 等云端 CI 直接使用官方源：国内镜像偶发 5xx/同步延迟时，
// Gradle 插件解析会直接失败（Gradle 仅对 404 回退下一个仓库，5xx/连接错误会终止构建）。
// 本地构建仍优先走阿里云镜像加速，官方源兜底。
val onGitHubActions = providers.environmentVariable("GITHUB_ACTIONS").isPresent

pluginManagement {
    repositories {
        if (onGitHubActions) {
            google()
            mavenCentral()
            gradlePluginPortal()
        } else {
            maven("https://maven.aliyun.com/repository/google")
            maven("https://maven.aliyun.com/repository/central")
            maven("https://maven.aliyun.com/repository/gradle-plugin")
            google()
            mavenCentral()
            gradlePluginPortal()
        }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        if (onGitHubActions) {
            google()
            mavenCentral()
        } else {
            maven("https://maven.aliyun.com/repository/google")
            maven("https://maven.aliyun.com/repository/central")
            google()
            mavenCentral()
        }
    }
}


rootProject.name = "Sensa Gram"
include(":app")
