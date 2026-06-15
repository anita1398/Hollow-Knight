@echo off
setlocal
if not exist out mkdir out
javac -encoding UTF-8 -d out ^
  src\ir\sharif\hollowknight\Main.java ^
  src\ir\sharif\hollowknight\model\GameModel.java ^
  src\ir\sharif\hollowknight\view\GameView.java ^
  src\ir\sharif\hollowknight\controller\GameController.java ^
  src\ir\sharif\hollowknight\audio\AudioManager.java ^
  src\ir\sharif\hollowknight\persistence\SaveManager.java
if errorlevel 1 exit /b 1
echo Build completed successfully.
