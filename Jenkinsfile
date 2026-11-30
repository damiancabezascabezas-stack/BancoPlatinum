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
        timeout(time: 20, unit: 'MINUTES')
    }

    environment {

        TOMCAT_HOME = 'C:/Program Files/Apache Software Foundation/Tomcat 9.0'

        TOMCAT_HTTP_PORT = '8095'

        TOMCAT_SHUTDOWN_PORT = '8096'

        PLATINUM_URL = 'http://127.0.0.1:8095/CtaCorriente/login'

        ARTIFACTORY_URL = 'http://localhost:8082/artifactory'

        ARTIFACTORY_REPO = 'bancoplatinum-snapshot'

        ARTIFACT_VERSION = '1.0-SNAPSHOT'
    }

    stages {

        // ETAPA 1: PREPARAR PROYECTO

        stage('Preparar proyecto') {

            steps {

                echo '========================================'
                echo 'PREPARANDO PROYECTO BANCO PLATINUM'
                echo '========================================'

                checkout scm

                bat '''
                    @echo off

                    java -version

                    call mvn -version

                    git --version
                '''
            }
        }

        // ETAPA 2: CONSTRUIR PROYECTO

        stage('Construir proyecto') {

            steps {

                echo '========================================'
                echo 'COMPILANDO PROYECTO MEDIANTE MAVEN'
                echo '========================================'

                bat '''
                    @echo off

                    call mvn -B --no-transfer-progress clean package -DskipTests
                '''

                script {

                    if (!fileExists('target/CtaCorriente.war')) {

                        error('No se genero el archivo WAR')
                    }
                }

                echo 'Archivo WAR generado correctamente'
            }
        }

        // ETAPA 3: DESPLEGAR Y EJECUTAR PRUEBAS

        stage('Desplegar y ejecutar pruebas') {

            steps {

                withCredentials([

                    usernamePassword(
                        credentialsId: 'platinum-mysql',
                        usernameVariable: 'PLATINUM_DB_USER',
                        passwordVariable: 'PLATINUM_DB_PASSWORD'
                    ),

                    usernamePassword(
                        credentialsId: 'platinum-login',
                        usernameVariable: 'PLATINUM_TEST_USER',
                        passwordVariable: 'PLATINUM_TEST_PASSWORD'
                    )

                ]) {

                    powershell '''

                        $ErrorActionPreference = "Stop"

                        $homeTomcat = $env:TOMCAT_HOME

                        $baseTomcat = Join-Path $env:WORKSPACE "tomcat-ci"

                        $puertoHttp = [int]$env:TOMCAT_HTTP_PORT

                        $puertoApagado = [int]$env:TOMCAT_SHUTDOWN_PORT

                        $proceso = $null

                        Write-Host "========================================"
                        Write-Host "ENTORNO DE PRUEBAS BANCO PLATINUM"
                        Write-Host "========================================"

                        Write-Host "Puerto HTTP: $puertoHttp"

                        Write-Host "Puerto apagado: $puertoApagado"

                        # Verificar instalacion de Tomcat

                        if (!(Test-Path "$homeTomcat/bin/bootstrap.jar")) {

                            throw "No se encontro la instalacion de Tomcat"
                        }

                        # Verificar puertos disponibles

                        $puertos = Get-NetTCPConnection `
                            -LocalPort $puertoHttp,$puertoApagado `
                            -State Listen `
                            -ErrorAction SilentlyContinue

                        if ($puertos) {

                            $puertos |
                                Select-Object LocalPort,OwningProcess |
                                Out-Host

                            throw "Los puertos de Tomcat CI estan ocupados"
                        }

                        Write-Host "Puertos disponibles"

                        # Limpiar entorno anterior

                        if (Test-Path $baseTomcat) {

                            Remove-Item `
                                $baseTomcat `
                                -Recurse `
                                -Force
                        }

                        # Crear estructura independiente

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
                                -Path "$baseTomcat/$directorio" `
                                -Force | Out-Null
                        }

                        # Copiar configuracion original

                        Copy-Item `
                            "$homeTomcat/conf/*" `
                            "$baseTomcat/conf" `
                            -Recurse `
                            -Force

                        # Configurar server.xml

                        $archivo = "$baseTomcat/conf/server.xml"

                        [xml]$config = Get-Content $archivo -Raw

                        $config.Server.SetAttribute(
                            "port",
                            "$puertoApagado"
                        )

                        $config.Server.SetAttribute(
                            "address",
                            "127.0.0.1"
                        )

                        $httpConfigurado = $false

                        foreach ($servicio in $config.Server.Service) {

                            foreach ($conector in @($servicio.Connector)) {

                                $protocolo = $conector.GetAttribute("protocol")

                                $ssl = $conector.GetAttribute("SSLEnabled")

                                $seguro = $conector.GetAttribute("secure")

                                if (
                                    !$httpConfigurado -and
                                    ($protocolo -eq "" -or $protocolo -match "HTTP|Http11") -and
                                    $ssl -ne "true" -and
                                    $seguro -ne "true"
                                ) {

                                    $conector.SetAttribute(
                                        "port",
                                        "$puertoHttp"
                                    )

                                    $conector.SetAttribute(
                                        "address",
                                        "127.0.0.1"
                                    )

                                    $httpConfigurado = $true

                                } else {

                                    $servicio.RemoveChild($conector) |
                                        Out-Null
                                }
                            }
                        }

                        if (!$httpConfigurado) {

                            throw "No se encontro un conector HTTP valido"
                        }

                        $config.Save($archivo)

                        Write-Host "Configuracion de Tomcat CI generada"

                        # Copiar artefacto WAR

                        $war = Join-Path `
                            $env:WORKSPACE `
                            "target/CtaCorriente.war"

                        if (!(Test-Path $war)) {

                            throw "No se encontro el archivo WAR"
                        }

                        Copy-Item `
                            $war `
                            "$baseTomcat/webapps/CtaCorriente.war" `
                            -Force

                        Write-Host "Archivo WAR copiado correctamente"

                        # Configurar entorno Java y Tomcat

                        $env:CATALINA_HOME = $homeTomcat

                        $env:CATALINA_BASE = $baseTomcat

                        $java = Join-Path $env:JAVA_HOME "bin/java.exe"

                        if (!(Test-Path $java)) {

                            throw "No se encontro Java en JAVA_HOME"
                        }

                        $classpath = "$homeTomcat/bin/bootstrap.jar;$homeTomcat/bin/tomcat-juli.jar"

                        $argumentos = @(

                            ('"-Dcatalina.home=' + $homeTomcat + '"'),

                            ('"-Dcatalina.base=' + $baseTomcat + '"'),

                            ('"-Djava.io.tmpdir=' + $baseTomcat + '/temp"'),

                            ('"-Djava.util.logging.config.file=' + $baseTomcat + '/conf/logging.properties"'),

                            "-Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager",

                            "--add-opens=java.base/java.lang=ALL-UNNAMED",

                            "--add-opens=java.base/java.io=ALL-UNNAMED",

                            "--add-opens=java.base/java.util=ALL-UNNAMED",

                            "--add-opens=java.base/java.util.concurrent=ALL-UNNAMED",

                            "--add-opens=java.rmi/sun.rmi.transport=ALL-UNNAMED",

                            "-classpath",

                            ('"' + $classpath + '"'),

                            "org.apache.catalina.startup.Bootstrap",

                            "start"
                        )

                        # Crear entrada independiente

                        New-Item `
                            -ItemType File `
                            -Path "$baseTomcat/entrada.txt" `
                            -Force | Out-Null

                        try {

                            # Iniciar Tomcat directamente con Java

                            Write-Host "========================================"
                            Write-Host "INICIANDO TOMCAT CI"
                            Write-Host "========================================"

                            $proceso = Start-Process `
                                -FilePath $java `
                                -ArgumentList $argumentos `
                                -RedirectStandardOutput "$baseTomcat/logs/ci-stdout.log" `
                                -RedirectStandardError "$baseTomcat/logs/ci-stderr.log" `
                                -RedirectStandardInput "$baseTomcat/entrada.txt" `
                                -WindowStyle Hidden `
                                -PassThru

                            Write-Host "PID Tomcat: $($proceso.Id)"

                            # Esperar disponibilidad de la aplicacion

                            $disponible = $false

                            for ($i = 1; $i -le 30; $i++) {

                                $proceso.Refresh()

                                if ($proceso.HasExited) {

                                    throw "Tomcat termino inesperadamente"
                                }

                                try {

                                    $respuesta = Invoke-WebRequest `
                                        -Uri $env:PLATINUM_URL `
                                        -UseBasicParsing `
                                        -TimeoutSec 3

                                    if ($respuesta.StatusCode -eq 200) {

                                        $disponible = $true

                                        break
                                    }

                                } catch {

                                    Write-Host "Esperando Tomcat. Intento $i de 30"

                                    Start-Sleep -Seconds 2
                                }
                            }

                            if (!$disponible) {

                                throw "Banco Platinum no inicio correctamente"
                            }

                            Write-Host "========================================"
                            Write-Host "BANCO PLATINUM DESPLEGADO CORRECTAMENTE"
                            Write-Host $env:PLATINUM_URL
                            Write-Host "========================================"

                            # Ejecutar pruebas automatizadas

                            Write-Host "========================================"
                            Write-Host "EJECUTANDO PRUEBAS AUTOMATIZADAS"
                            Write-Host "JUnit - Cucumber - Selenium"
                            Write-Host "========================================"

                            & mvn.cmd `
                                -B `
                                --no-transfer-progress `
                                test `
                                "-Dplatinum.headless=true" `
                                "-Dplatinum.url=$env:PLATINUM_URL"

                            $resultadoMaven = $LASTEXITCODE

                            if ($resultadoMaven -ne 0) {

                                throw "Las pruebas Maven finalizaron con errores"
                            }

                            Write-Host "========================================"
                            Write-Host "PRUEBAS FINALIZADAS CORRECTAMENTE"
                            Write-Host "========================================"

                        } catch {

                            Write-Host "ERROR DURANTE DESPLIEGUE O PRUEBAS"

                            if (Test-Path "$baseTomcat/logs/ci-stderr.log") {

                                Write-Host "REGISTRO DE ERRORES TOMCAT"

                                Get-Content `
                                    "$baseTomcat/logs/ci-stderr.log" `
                                    -Tail 60 |
                                    Out-Host
                            }

                            if (Test-Path "$baseTomcat/logs/ci-stdout.log") {

                                Write-Host "REGISTRO DE EJECUCION TOMCAT"

                                Get-Content `
                                    "$baseTomcat/logs/ci-stdout.log" `
                                    -Tail 40 |
                                    Out-Host
                            }

                            throw

                        } finally {

                            # Detener exclusivamente Tomcat CI

                            if ($null -ne $proceso) {

                                $proceso.Refresh()

                                if (!$proceso.HasExited) {

                                    Write-Host "Deteniendo Tomcat CI"

                                    try {

                                        $cliente = New-Object System.Net.Sockets.TcpClient

                                        try {

                                            $cliente.Connect(
                                                "127.0.0.1",
                                                $puertoApagado
                                            )

                                            $comando = $config.Server.GetAttribute("shutdown")

                                            $bytes = [System.Text.Encoding]::ASCII.GetBytes($comando)

                                            $flujo = $cliente.GetStream()

                                            $flujo.Write(
                                                $bytes,
                                                0,
                                                $bytes.Length
                                            )

                                            $flujo.Flush()

                                        } finally {

                                            $cliente.Close()
                                        }

                                    } catch {

                                        Write-Host "No fue posible realizar el apagado normal"
                                    }

                                    if (!$proceso.WaitForExit(10000)) {

                                        Stop-Process `
                                            -Id $proceso.Id `
                                            -Force

                                        $proceso.WaitForExit(5000) |
                                            Out-Null
                                    }
                                }

                                $proceso.Refresh()

                                if ($proceso.HasExited) {

                                    Write-Host "Tomcat CI detenido correctamente"

                                } else {

                                    throw "No se pudo detener Tomcat CI"
                                }
                            }
                        }
                    '''
                }
            }

            post {

                always {

                    junit(
                        testResults: 'target/surefire-reports/TEST-*.xml',
                        allowEmptyResults: true
                    )

                    archiveArtifacts(
                        artifacts: 'target/cucumber-reports/**',
                        allowEmptyArchive: true
                    )
                }
            }
        }

        // ETAPA 4: PUBLICAR RESULTADOS

        stage('Publicar resultados') {

            steps {

                echo '========================================'
                echo 'VERIFICANDO REPORTES DE PRUEBAS'
                echo '========================================'

                script {

                    if (!fileExists('target/cucumber-reports/cucumber.xml')) {

                        error('No se encontro el reporte XML de Cucumber')
                    }

                    if (!fileExists('target/surefire-reports')) {

                        error('No se encontraron los reportes JUnit')
                    }

                    if (currentBuild.currentResult != 'SUCCESS') {

                        error('Las pruebas no finalizaron correctamente')
                    }
                }

                echo 'Reportes XML generados correctamente'
            }
        }

        // ETAPA 5: ARCHIVAR ARTEFACTO

        stage('Archivar artefacto') {

            steps {

                echo '========================================'
                echo 'ALMACENANDO ARTEFACTO GENERADO'
                echo '========================================'

                archiveArtifacts(
                    artifacts: 'target/CtaCorriente.war',
                    fingerprint: true
                )

                echo 'Archivo CtaCorriente.war almacenado correctamente'
            }
        }

        // ETAPA 6: PUBLICAR EN ARTIFACTORY

        stage('Publicar en Artifactory') {

            steps {

                echo '========================================'
                echo 'PUBLICANDO ARTEFACTO EN JFROG ARTIFACTORY'
                echo '========================================'

                withCredentials([

                    string(
                        credentialsId: 'artifactory-token',
                        variable: 'ARTIFACTORY_TOKEN'
                    )

                ]) {

                    powershell '''

                        $ErrorActionPreference = "Stop"

                        # Verificar disponibilidad de Artifactory

                        $ping = Invoke-WebRequest `
                            -Uri "$env:ARTIFACTORY_URL/api/system/ping" `
                            -UseBasicParsing `
                            -TimeoutSec 15

                        if ($ping.StatusCode -ne 200) {

                            throw "Artifactory no se encuentra disponible"
                        }

                        Write-Host "Artifactory disponible correctamente"

                        # Verificar archivos

                        if (!(Test-Path "target/CtaCorriente.war")) {

                            throw "No se encontro el archivo WAR"
                        }

                        if (!(Test-Path "pom.xml")) {

                            throw "No se encontro el archivo POM"
                        }

                        $war = Get-Item "target/CtaCorriente.war"

                        $pom = Get-Item "pom.xml"

                        $version = $env:ARTIFACT_VERSION

                        $repositorio = $env:ARTIFACTORY_REPO

                        $urlBase = $env:ARTIFACTORY_URL

                        # Construir ruta Maven

                        $ruta = "$urlBase/$repositorio/com/platinum/CtaCorriente/$version"

                        $destinoWar = "$ruta/CtaCorriente-$version.war"

                        $destinoPom = "$ruta/CtaCorriente-$version.pom"

                        # Configurar autenticacion

                        $headers = @{

                            Authorization = "Bearer $env:ARTIFACTORY_TOKEN"
                        }

                        Write-Host "Repositorio: $repositorio"

                        Write-Host "Version: $version"

                        Write-Host "Artefacto: $($war.Name)"

                        Write-Host "Tamano: $($war.Length) bytes"

                        # Publicar archivo WAR

                        Write-Host "Publicando archivo WAR"

                        $respuestaWar = Invoke-WebRequest `
                            -Uri $destinoWar `
                            -Method Put `
                            -Headers $headers `
                            -InFile $war.FullName `
                            -ContentType "application/octet-stream" `
                            -UseBasicParsing `
                            -TimeoutSec 120

                        Write-Host "Estado HTTP WAR: $($respuestaWar.StatusCode)"

                        # Publicar archivo POM

                        Write-Host "Publicando archivo POM"

                        $respuestaPom = Invoke-WebRequest `
                            -Uri $destinoPom `
                            -Method Put `
                            -Headers $headers `
                            -InFile $pom.FullName `
                            -ContentType "application/xml" `
                            -UseBasicParsing `
                            -TimeoutSec 120

                        Write-Host "Estado HTTP POM: $($respuestaPom.StatusCode)"

                        Write-Host "========================================"
                        Write-Host "ARTEFACTOS PUBLICADOS CORRECTAMENTE"
                        Write-Host "========================================"

                        Write-Host "WAR: $destinoWar"

                        Write-Host "POM: $destinoPom"
                    '''
                }
            }
        }
    }

    // ACCIONES POSTERIORES A LA EJECUCION

    post {

        always {

            archiveArtifacts(
                artifacts: 'tomcat-ci/logs/*.log',
                allowEmptyArchive: true
            )
        }

        success {

            echo '========================================'
            echo 'PIPELINE BANCO PLATINUM'
            echo 'EJECUTADO CORRECTAMENTE'
            echo '========================================'

            echo 'Compilacion Maven exitosa'

            echo 'Pruebas automatizadas exitosas'

            echo 'Reportes XML generados'

            echo 'Artefacto WAR almacenado en Jenkins'

            echo 'Artefactos publicados en Artifactory'

            echo '========================================'
        }

        failure {

            echo '========================================'
            echo 'PIPELINE BANCO PLATINUM'
            echo 'FINALIZADO CON ERRORES'
            echo '========================================'
        }

        aborted {

            echo 'PIPELINE BANCO PLATINUM CANCELADO'
        }
    }
}