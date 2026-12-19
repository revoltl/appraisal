# Forge 1.20.1 本地编译依赖

使用 JDK 17 和仓库内的 Gradle Wrapper。把以下 Forge 版模组放入本目录，每种只放一个版本。这些文件只用于编译，不会打入发布包。

- `architectury-9.2.14-forge.jar`
- `curios-forge-5.14.1+1.20.1.jar`
- `ftb-library-forge-2001.2.12.jar`
- `ftb-ultimine-forge-2001.1.8.jar`
- `jei-1.20.1-forge-15.20.0.130.jar`

在项目根目录运行 `gradlew.bat build reobfJar`，使用 `build/libs/` 下的成品。不要发布 `build/devlibs/` 中的开发包。
