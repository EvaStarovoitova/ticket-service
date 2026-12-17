pipeline {
    agent any

    environment {
        DEPLOY_DIR = 'D:\\JenkinsDeploy\\TicketService'
    }

    parameters {
        choice(
            name: 'APP_ENV',
            choices: ['dev', 'test'],
            description: 'Окружение для запуска'
        )
    }

    tools {
        maven 'Maven3'
        jdk 'Java21'
    }

    stages {
        stage('Build') {
            steps {
                bat 'call mvn compile'
            }
        }

        stage('Static Analysis') {
            steps {
                bat 'call mvn checkstyle:check'
            }
        }

        stage('Test') {
            steps {
                bat 'call mvn test -DforkCount=0'
            }
        }

        stage('Package') {
            steps {
                bat 'call mvn package -DskipTests'
            }
        }

        stage('Deploy') {
            steps {
                bat """
                    if not exist "target\\application.jar" exit /b 1
                    if not exist "%DEPLOY_DIR%\\backup" mkdir "%DEPLOY_DIR%\\backup"
                    if exist "%DEPLOY_DIR%\\application.jar" copy /Y "%DEPLOY_DIR%\\application.jar" "%DEPLOY_DIR%\\backup\\previous-application.jar" >nul
                    copy /Y "target\\application.jar" "%DEPLOY_DIR%\\application.jar" >nul
                    xcopy /Y /I "config\\*.properties" "%DEPLOY_DIR%\\config\\" >nul
                """
            }
        }

        stage('Run and Verify') {
                    steps {
                        withCredentials([string(credentialsId: 'admin-cancel-token', variable: 'ADMIN_CANCEL_TOKEN')]) {
                            bat """
                                java "-Dfile.encoding=UTF-8" "-Dsun.stdout.encoding=UTF-8" "-Dapp.config=%DEPLOY_DIR%\\config\\%APP_ENV%.properties" -jar "%DEPLOY_DIR%\\application.jar" > "%DEPLOY_DIR%\\last-run.log" 2>&1
                                set "EXIT=%ERRORLEVEL%"
                                type "%DEPLOY_DIR%\\last-run.log"
                                if not "%EXIT%"=="0" goto :rollback
                                findstr /C:"env=%APP_ENV%" "%DEPLOY_DIR%\\last-run.log" >nul || goto :rollback
                                exit /b 0
                                :rollback
                                if exist "%DEPLOY_DIR%\\backup\\previous-application.jar" copy /Y "%DEPLOY_DIR%\\backup\\previous-application.jar" "%DEPLOY_DIR%\\application.jar" >nul
                                exit /b 1
                            """
                        }
                    }
                }


    }
}