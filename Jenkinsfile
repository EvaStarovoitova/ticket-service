pipeline {
    agent any

    parameters {
        choice(
            name: 'APP_ENV',
            choices: ['dev', 'test'],
            description: 'Окружение'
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

        stage('Run Check') {
            steps {
                withCredentials([string(credentialsId: 'admin-cancel-token', variable: 'ADMIN_CANCEL_TOKEN')]) {
                    bat """
                        if not exist "config\\${params.APP_ENV}.properties" exit /b 1
                        call mvn -q exec:java "-Dapp.config=config/${params.APP_ENV}.properties"
                    """
                }
            }
        }
    }
}