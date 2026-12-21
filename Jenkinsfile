pipeline {
    agent any

    triggers {
        pollSCM('H/2 * * * *')
    }

    options {
        timestamps()
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }

        stage('Docker Image') {
            steps {
                sh 'docker build -t shopcalc-137:${BUILD_NUMBER} .'
            }
        }

        stage('Approval') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    input message: 'Deploy build ${BUILD_NUMBER} to port 8137?'
                }
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    docker rm -f shopcalc-137 || true
                    docker run -d --name shopcalc-137 \
                        --restart unless-stopped \
                        -e REG_NO=FA23-BSE-137 \
                        -p 8137:8080 \
                        shopcalc-137:${BUILD_NUMBER}
                '''
            }
        }

        stage('Smoke Test') {
            steps {
                sh '''
                    sleep 5
                    for pair in "5:27" "10:47"; do
                        x=${pair%%:*}
                        want=${pair##*:}
                        got=$(curl -s "http://localhost:8137/score?x=$x")
                        echo "x=$x expected=$want got=$got"
                        [ "$got" = "$want" ] || exit 1
                    done
                '''
            }
        }
    }

    post {
        success {
            echo "SUCCESS: build ${BUILD_NUMBER} deployed and verified on port 8137"
        }
        failure {
            echo "FAILURE: build ${BUILD_NUMBER} failed, check the stage that turned red"
        }
        always {
            sh 'docker image prune -af || true'
        }
    }
}
