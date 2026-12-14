[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/IY9augGa)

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
