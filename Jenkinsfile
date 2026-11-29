pipeline {

    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven'
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
    }

    environment {

        TOMCAT_HOME = 'C:\\Program Files\\Apache Software Foundation\\Tomcat 9.0'

        PLATINUM_DB = credentials('platinum-mysql')

        PLATINUM_LOGIN = credentials('platinum-login')

        PLATINUM_DB_USER = "${PLATINUM_DB_USR}"

        PLATINUM_DB_PASSWORD = "${PLATINUM_DB_PSW}"

        PLATINUM_TEST_USER = "${PLATINUM_LOGIN_USR}"

        PLATINUM_TEST_PASSWORD = "${PLATINUM_LOGIN_PSW}"

        PLATINUM_URL = 'http://localhost:8086/CtaCorriente/login'
    }

    stages {

        stage('Preparar proyecto') {

            steps {

                echo 'Descargando proyecto Banco Platinum desde GitHub'

                checkout scm

                bat '''
                    @echo off
                    java -version
                    call mvn -version
                    git --version
                '''
            }
        }

        stage('Construir proyecto') {

            steps {

                echo 'Compilando proyecto mediante Maven'

                bat '''
                    @echo off
                    call mvn -B --no-transfer-progress clean package -DskipTests
                '''
            }
        }

        stage('Desplegar aplicacion') {

            steps {

                echo 'Preparando Tomcat de pruebas'

                powershell '''
                    $ErrorActionPreference = "Stop"

                    $homeTomcat = $env:TOMCAT_HOME
                    $baseTomcat = Join-Path $env:WORKSPACE "tomcat-ci"

                    if (!(Test-Path "$homeTomcat\\bin\\catalina.bat")) {
                        throw "No se encontro la instalacion de Tomcat"
                    }

                    $puertos = Get-NetTCPConnection `
                        -LocalPort 8086,8006 `
                        -State Listen `
                        -ErrorAction SilentlyContinue

                    if ($puertos) {
                        throw "Los puertos de Tomcat CI estan ocupados"
                    }

                    if (Test-Path $baseTomcat) {
                        Remove-Item $baseTomcat -Recurse -Force
                    }

                    $directorios = @(
                        "conf",
                        "logs",
                        "temp",
                        "webapps",
                        "work"
                    )

                    foreach ($directorio in $directorios) {

                        New-Item `
                            -ItemType Directory `
                            -Path "$baseTomcat\\$directorio" `
                            -Force | Out-Null
                    }

                    Copy-Item `
                        "$homeTomcat\\conf\\*" `
                        "$baseTomcat\\conf" `
                        -Recurse -Force

                    $archivo = "$baseTomcat\\conf\\server.xml"

                    [xml]$config = Get-Content $archivo -Raw

                    $config.Server.SetAttribute("port", "8006")

                    foreach ($servicio in $config.Server.Service) {

                        foreach ($conector in @($servicio.Connector)) {

                            $protocolo = $conector.GetAttribute("protocol")

                            if ($protocolo -match "AJP") {

                                $servicio.RemoveChild($conector) | Out-Null

                            } elseif ($conector.GetAttribute("port") -eq "8080") {

                                $conector.SetAttribute("port", "8086")
                                $conector.SetAttribute("address", "127.0.0.1")
                            }
                        }
                    }

                    $config.Save($archivo)

                    $war = Join-Path `
                        $env:WORKSPACE `
                        "target\\CtaCorriente.war"

                    if (!(Test-Path $war)) {
                        throw "No se encontro el archivo WAR"
                    }

                    Copy-Item `
                        $war `
                        "$baseTomcat\\webapps\\CtaCorriente.war" `
                        -Force

                    $env:CATALINA_HOME = $homeTomcat
                    $env:CATALINA_BASE = $baseTomcat

                    $proceso = Start-Process `
                        -FilePath "cmd.exe" `
                        -ArgumentList '/d /c ""%CATALINA_HOME%\\bin\\catalina.bat" run"' `
                        -RedirectStandardOutput "$baseTomcat\\logs\\ci-stdout.log" `
                        -RedirectStandardError "$baseTomcat\\logs\\ci-stderr.log" `
                        -WindowStyle Hidden `
                        -PassThru

                    $proceso.Id | Set-Content "$baseTomcat\\ci.pid"

                    $disponible = $false

                    for ($i = 0; $i -lt 60; $i++) {

                        try {

                            $respuesta = Invoke-WebRequest `
                                -Uri $env:PLATINUM_URL `
                                -UseBasicParsing `
                                -TimeoutSec 5

                            if ($respuesta.StatusCode -eq 200) {

                                $disponible = $true
                                break
                            }

                        } catch {

                            Start-Sleep -Seconds 2
                        }
                    }

                    if (!$disponible) {
                        throw "Banco Platinum no inicio correctamente"
                    }

                    Write-Host "Banco Platinum desplegado correctamente"
                    Write-Host $env:PLATINUM_URL
                '''
            }
        }

        stage('Ejecutar pruebas') {

            steps {

                echo 'Ejecutando JUnit, Cucumber y Selenium'

                bat '''
                    @echo off
                    call mvn -B --no-transfer-progress test -Dplatinum.headless=true -Dplatinum.url=%PLATINUM_URL%
                '''
            }

            post {

                always {

                    junit 'target/surefire-reports/TEST-*.xml'

                    archiveArtifacts(
                        artifacts: 'target/cucumber-reports/**',
                        allowEmptyArchive: true
                    )
                }
            }
        }

        stage('Archivar artefacto') {

            steps {

                echo 'Almacenando artefacto generado'

                archiveArtifacts(
                    artifacts: 'target/CtaCorriente.war',
                    fingerprint: true
                )
            }
        }
    }

    post {

        always {

            powershell '''
                $baseTomcat = Join-Path $env:WORKSPACE "tomcat-ci"

                if (Test-Path "$baseTomcat\\ci.pid") {

                    $env:CATALINA_HOME = $env:TOMCAT_HOME
                    $env:CATALINA_BASE = $baseTomcat

                    & "$env:TOMCAT_HOME\\bin\\shutdown.bat"

                    Start-Sleep -Seconds 5

                    $procesoId = Get-Content "$baseTomcat\\ci.pid"

                    if (Get-Process -Id $procesoId -ErrorAction SilentlyContinue) {

                        taskkill /PID $procesoId /T /F
                    }

                    Remove-Item "$baseTomcat\\ci.pid" -Force

                    Write-Host "Tomcat de pruebas detenido"
                }
            '''

            archiveArtifacts(
                artifacts: 'tomcat-ci/logs/*.log',
                allowEmptyArchive: true
            )
        }

        success {

            echo 'PIPELINE BANCO PLATINUM EJECUTADO CORRECTAMENTE'
        }

        failure {

            echo 'PIPELINE BANCO PLATINUM FINALIZADO CON ERRORES'
        }
    }
}