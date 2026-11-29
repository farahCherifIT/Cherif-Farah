pipeline {
    agent any

    tools {
        maven 'M2_HOME'
        jdk 'JAVA_HOME'
    }

    environment {
        LOCAL_IMAGE  = 'backend-app:latest'
        REMOTE_IMAGE = 'farahcherif16/backend-app:latest'
        NETWORK      = 'devops-net'
    }

    stages {

        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/farahCherifIT/Cherif-Farah.git',
                    credentialsId: 'github-creds'
            }
        }

        stage('Build & Test Maven') {
            steps {
                dir('backend') {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {
                    sh "docker build -t ${LOCAL_IMAGE} ."
                    sh "docker tag ${LOCAL_IMAGE} ${REMOTE_IMAGE}"
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                                  usernameVariable: 'DOCKER_USER',
                                                  passwordVariable: 'DOCKER_PASS')]) {
                    sh 'echo $DOCKER_PASS | docker login -u $DOCKER_USER --password-stdin'
                    sh "docker push ${REMOTE_IMAGE}"
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network create $NETWORK || true

                    if [ -z "$(docker ps -aq -f name=^mysql$)" ]; then
                        docker run -d --name mysql --network $NETWORK \
                            -e MYSQL_ROOT_PASSWORD=root \
                            -e MYSQL_DATABASE=test_db \
                            -p 3307:3306 \
                            mysql:8.0
                    else
                        docker start mysql || true
                    fi

                    echo "Waiting for MySQL..."
                    for i in $(seq 1 30); do
                        if docker exec mysql mysqladmin ping -h localhost -proot --silent; then
                            echo "MySQL is ready"; break
                        fi
                        sleep 3
                    done
                '''
            }
        }

        stage('Deploy backend-app') {
            steps {
                sh '''
                    docker stop backend-app || true
                    docker rm backend-app || true

                    docker pull $REMOTE_IMAGE

                    docker run -d --name backend-app --network $NETWORK \
                        -p 8081:8080 \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                        -e SPRING_DATASOURCE_USERNAME=root \
                        -e SPRING_DATASOURCE_PASSWORD=root \
                        $REMOTE_IMAGE
                '''
            }
        }

        stage('Verification') {
            steps {
                sh '''
                    sleep 30
                    docker ps
                    docker logs backend-app
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
    }
}
