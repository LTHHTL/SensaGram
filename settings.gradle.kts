// 说明：pluginManagement / dependencyResolutionManagement 块是独立编译且优先执行的阶段块，
// 不能引用 settings 脚本的顶层变量，因此环境判断必须在各块内部就地声明。
// GitHub Actions 等云端 CI 直接使用官方源：国内镜像偶发 5xx 时 Gradle 会直接终止插件解析
// （Gradle 仅对 404 回退下一个仓库）；本地构建仍优先走阿里云镜像加速，官方源兜底。

pluginManagement {
    val onGitHubActions = System.getenv("GITHUB_ACTIONS") == "true"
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
    val onGitHubActions = System.getenv("GITHUB_ACTIONS") == "true"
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
