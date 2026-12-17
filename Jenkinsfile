pipeline {
    agent any

    parameters {
        choice(
            name: 'APP_ENV',
            choices: ['dev', 'test'],
            description: 'Окружение для запуска и проверки конфигурации'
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

        stage('Quality Check & Package') {
            steps {
                bat 'call mvn validate && call mvn package -DskipTests'
            }
        }

        stage('Config & Run Check') {
            steps {
                withCredentials([string(credentialsId: 'admin-cancel-token', variable: 'ADMIN_CANCEL_TOKEN')]) {
                    bat """
                        if not exist "config\\${params.APP_ENV}.properties" (
                            echo ERROR: Config file config\\${params.APP_ENV}.properties not found
                            exit /b 1
                        )
                        powershell -NoProfile -Command "& { mvn -q dependency:build-classpath -Dmdep.outputFile=target/cp.txt; \$cp = Get-Content target/cp.txt -Raw; java '-Dfile.encoding=UTF-8' '-Dsun.stdout.encoding=UTF-8' '-Dapp.config=config/${params.APP_ENV}.properties' -cp ('target/classes;' + \$cp) by.ipprpo.ticket.Application }" > target\\app-run.log 2>&1
                        powershell -NoProfile -Command "Get-Content target\\app-run.log -Tail 30"
                    """
                }
            }
        }
    }
}