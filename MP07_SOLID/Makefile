compile:
	if not exist RPG\bin mkdir RPG\bin
	javac -d RPG\bin RPG\src\model\BaseCharacter.java
	javac -cp RPG\bin -d RPG\bin RPG\src\model\I*.java
	javac -cp RPG\bin -d RPG\bin RPG\src\model\Warrior.java RPG\src\model\Mage.java RPG\src\model\Archer.java
	javac -cp RPG\bin -d RPG\bin RPG\src\database\*.java
	javac -cp RPG\bin -d RPG\bin RPG\src\driver\Main.java

run: compile
	del /f /q RPG\rpg_characters.db 2>nul || exit 0
	java -cp "RPG\bin;RPG\lib\sqlite-jdbc-3.43.0.0.jar" driver.Main

clean:
	rmdir /s /q RPG\bin 2>nul || exit 0
	del /f /q RPG\rpg_characters.db 2>nul || exit 0

.PHONY: compile run clean
