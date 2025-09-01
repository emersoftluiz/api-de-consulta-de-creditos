@echo off
echo Executando testes e gerando relatorio de cobertura...

rem Executa os testes com mvnd (Maven Daemon)
mvnd clean test

rem Caminho do relatório JaCoCo (ajuste se seu relatório estiver em outro lugar)
set REPORT_PATH=target\site\jacoco\index.html

rem Verifica se o arquivo do relatório existe e tenta abrir
if exist "%REPORT_PATH%" (
    echo Abrindo relatorio de cobertura...
    start "" "%REPORT_PATH%"
) else (
    echo Relatorio de cobertura nao encontrado.
)

echo Testes executados e relatorio gerado em %REPORT_PATH%
pause