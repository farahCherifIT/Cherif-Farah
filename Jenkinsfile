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

        SPRING_DATASOURCE_URL      = 'jdbc:mysql://localhost:3307/test_db?createDatabaseIfNotExist=true'
        SPRING_DATASOURCE_USERNAME = 'root'
        SPRING_DATASOURCE_PASSWORD = 'root'
    }

    stages {

        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/farahCherifIT/Cherif-Farah.git',
                    credentialsId: 'github-creds'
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

        stage('Build') {
            steps {
                dir('backend') {
                    sh 'mvn clean compile'
                }
            }
        }

        stage('Tests') {
            steps {
                dir('backend') {
                    sh 'mvn test'
                }
            }
        }

        stage('SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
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

        stage('Push Other Images') {
            steps {
                sh '''
                    docker build -t farahcherif16/frontend-app:latest ./frontend
                    docker push farahcherif16/frontend-app:latest

                    docker pull mysql:8.0
                    docker tag mysql:8.0 farahcherif16/mysql:8.0
                    docker push farahcherif16/mysql:8.0

                    docker pull sonarqube:lts-community
                    docker tag sonarqube:lts-community farahcherif16/sonarqube:lts-community
                    docker push farahcherif16/sonarqube:lts-community
                '''
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                sh '''
                    BACKEND=farahcherif16/backend-app:$BUILD_NUMBER
                    FRONTEND=farahcherif16/frontend-app:$BUILD_NUMBER

                    docker tag farahcherif16/backend-app:latest $BACKEND
                    docker tag farahcherif16/frontend-app:latest $FRONTEND
                    docker push $BACKEND
                    docker push $FRONTEND

                    kubectl apply -f k8s-app/namespace.yaml
                    kubectl apply -f k8s-app/mysql/
                    kubectl rollout status deployment/mysql -n devops --timeout=300s

                    kubectl apply -f k8s-app/backend/configmap.yaml -f k8s-app/backend/service.yaml
                    sed "s#image: spring-backend:1.0#image: $BACKEND#" k8s-app/backend/deployment.yaml | kubectl apply -f -
                    kubectl rollout status deployment/spring-backend -n devops --timeout=300s

                    kubectl apply -f k8s-app/frontend/service.yaml
                    sed "s#image: angular-frontend:1.0#image: $FRONTEND#" k8s-app/frontend/deployment.yaml | kubectl apply -f -
                    kubectl rollout status deployment/frontend -n devops --timeout=600s
                '''
            }
        }

        stage('Verification') {
            steps {
                sh '''
                    kubectl get all -n devops -o wide
                    kubectl logs deployment/spring-backend -n devops --tail=20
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
