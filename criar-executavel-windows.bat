@echo off
setlocal

echo ============================================================
echo   GERANDO EXECUTAVEL COM INTERFACE - URNA ELETRONICA TSE
echo ============================================================

if exist "dist" rmdir /s /q "dist"
mkdir "dist"

echo [1/3] Compilando e empacotando JAR com Maven (inclui Firebase)...
call mvn -q clean package
if errorlevel 1 (
    echo [ERRO] Falha no Maven. Verifique se o JDK 17+ e o Maven estao instalados.
    pause
    exit /b 1
)

echo [2/3] Copiando JAR para a pasta dist...
copy /Y target\UrnaEletronicaTSE.jar dist\UrnaEletronicaTSE.jar >nul

echo [3/3] Gerando executavel nativo .EXE com icone via jpackage...
jpackage ^
  --type app-image ^
  --input dist ^
  --dest dist ^
  --name UrnaEletronicaTSE ^
  --main-jar UrnaEletronicaTSE.jar ^
  --main-class br.gov.justicaeleitoral.urna.AplicacaoUrnaEletronica ^
  --icon recursos\icone-urna.ico ^
  --app-version 2.0.0 ^
  --vendor "Justica Eleitoral Simulador"

if exist "fotos-candidatos" (
    xcopy /E /I /Y fotos-candidatos dist\fotos-candidatos >nul
    if exist "dist\UrnaEletronicaTSE" (
        xcopy /E /I /Y fotos-candidatos dist\UrnaEletronicaTSE\fotos-candidatos >nul
    )
)

if exist "firebase-chave.json" (
    copy /Y firebase-chave.json dist\firebase-chave.json >nul
    if exist "dist\UrnaEletronicaTSE" (
        copy /Y firebase-chave.json dist\UrnaEletronicaTSE\firebase-chave.json >nul
    )
) else (
    echo [AVISO] firebase-chave.json nao encontrado. Copie-o para dist\ antes de executar.
)

echo ============================================================
echo   PRONTO! EXECUTAVEIS GERADOS COM SUCESSO:
echo   1) Executavel .EXE:  dist\UrnaEletronicaTSE\UrnaEletronicaTSE.exe
echo   2) JAR Executavel:   dist\UrnaEletronicaTSE.jar
echo   O firebase-chave.json deve ficar na pasta de execucao.
echo ============================================================
pause
