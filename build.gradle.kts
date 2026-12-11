create("debugConfig") {
    storeFile = rootProject.file("debug.keystore")
    storeType = "PKCS12"
    storePassword = "android"
    keyAlias = "androiddebugkey"
    keyPassword = "android"
}
