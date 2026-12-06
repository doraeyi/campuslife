allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val newBuildDir: Directory =
    rootProject.layout.buildDirectory
        .dir("../../build")
        .get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
}
// 部分外掛（例如 file_picker 8.x）還用 compileSdk 34 編譯，但它依賴的
// flutter_plugin_android_lifecycle 要求 36 以上，release 編譯會在 AAR 檢查失敗。
// 這裡把所有 Android library 外掛的 compileSdk 拉到至少 36；只影響編譯，不改 minSdk／targetSdk。
// 根目錄的 build script 拿不到 AGP 的型別，所以用反射呼叫 setCompileSdk。
subprojects {
    val raiseCompileSdk = {
        val android = extensions.findByName("android")
        if (android != null && plugins.hasPlugin("com.android.library")) {
            val current = android.javaClass.getMethod("getCompileSdk").invoke(android) as Int?
            if (current == null || current < 36) {
                android.javaClass
                    .getMethod("setCompileSdk", Int::class.javaObjectType)
                    .invoke(android, 36)
            }
        }
    }
    if (state.executed) raiseCompileSdk() else afterEvaluate { raiseCompileSdk() }
}
subprojects {
    project.evaluationDependsOn(":app")
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
