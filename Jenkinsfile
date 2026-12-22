pipeline {
    agent any
    stages {
        stage('Build') {
            steps { sh 'mvn -B -DskipTests clean package' }
        }
        stage('Unit Tests') {
            steps { sh 'mvn -B test -Dtest=TransactionStoreTest' }
        }
        stage('BDD Tests (Cucumber)') {
            steps { sh 'mvn -B test -Dtest=RunCucumberTest' }
        }
        stage('Docker Build') {
            steps { sh 'docker build -t demo-app:${BUILD_NUMBER} .' }
        }
        stage('Deploy') {
            steps {
                sh '''
                  docker rm -f demo-app || true
                  docker run -d --name demo-app -p 8081:8080 demo-app:${BUILD_NUMBER}
                  sleep 3
                  curl -sf http://host.docker.internal:8081/transactions
                '''
            }
        }
    }
    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            archiveArtifacts artifacts: 'target/cucumber-report.html, target/cucumber.json', allowEmptyArchive: true
            script {
                if (fileExists('target/cucumber.json')) {
                    cucumber fileIncludePattern: '**/cucumber.json'
                }
            }
        }
    }
}