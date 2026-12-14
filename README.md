Report at src/main/resouce/MethProg.pdf
JavaDocument at build/docs/index.html

Build .exe by
.\gradlew clean installDist

Remove-Item .\release -Recurse -Force -ErrorAction SilentlyContinue
jpackage `
  --input build/install/myGame/lib `
--name Dunogo `
  --main-jar myGame-1.jar `
--main-class core.Main `
  --type app-image `
--icon src/main/resources/menu/icon.ico `
--dest release `
  --java-options '--module-path=$APPDIR' `
--java-options '--add-modules=javafx.controls,javafx.fxml,javafx.graphics,javafx.media,javafx.web,javafx.swing' `
--java-options '--enable-native-access=javafx.graphics,javafx.media'
