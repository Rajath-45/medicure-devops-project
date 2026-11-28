pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        IMAGE_NAME = 'medicure-app'
        SSH_KEY = '/var/lib/jenkins/.ssh/rajath_ec2'
        MASTER_IP = '172.31.37.181'
        WORKER_IP = '172.31.0.49'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and Test') {
            steps {
                sh 'mvn clean verify'
            }
            post {
                always {
                    junit testResults: '**/surefire-reports/*.xml, **/failsafe-reports/*.xml',
                          allowEmptyResults: false
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                sh '''
                    docker build -t ${IMAGE_NAME}:${BUILD_NUMBER} .
                    docker images ${IMAGE_NAME}
                '''
            }
        }

        stage('Transfer Image to Kubernetes Nodes') {
            steps {
                sh '''
                    docker save -o medicure-app-${BUILD_NUMBER}.tar \
                        ${IMAGE_NAME}:${BUILD_NUMBER}

                    for NODE in ${MASTER_IP} ${WORKER_IP}; do
                        echo "Transferring image to ${NODE}"

                        scp -i ${SSH_KEY} \
                            medicure-app-${BUILD_NUMBER}.tar \
                            ubuntu@${NODE}:/home/ubuntu/

                        ssh -i ${SSH_KEY} ubuntu@${NODE} \
                            "sudo ctr -n k8s.io images import /home/ubuntu/medicure-app-${BUILD_NUMBER}.tar && sudo rm -f /home/ubuntu/medicure-app-${BUILD_NUMBER}.tar"
                    done

                    rm -f medicure-app-${BUILD_NUMBER}.tar
                '''
            }
        }

        stage('Deploy to TEST') {
            steps {
                sh '''
                    kubectl apply -f k8s/medicure-test-deployment.yaml
                    kubectl apply -f k8s/medicure-test-service.yaml

                    kubectl set image deployment/medicure-deployment \
                        medicure=${IMAGE_NAME}:${BUILD_NUMBER} \
                        -n test

                    kubectl rollout status deployment/medicure-deployment \
                        -n test --timeout=180s

                    kubectl get pods -n test
                '''
            }
        }

        stage('TEST API Verification') {
            steps {
                sh '''
                    echo "Testing Medicure TEST environment"

                    for i in $(seq 1 12); do
                        RESPONSE=$(curl -fsS \
                            http://${WORKER_IP}:30082/searchDoctor/Rajesh || true)

                        if echo "$RESPONSE" | grep -q DOC101; then
                            echo "TEST API verification successful"
                            echo "$RESPONSE"
                            exit 0
                        fi

                        echo "Waiting for TEST application..."
                        sleep 10
                    done

                    echo "TEST API verification failed"
                    exit 1
                '''
            }
        }

        stage('Deploy to PROD') {
            steps {
                sh '''
                    kubectl apply -f k8s/medicure-prod-deployment.yaml
                    kubectl apply -f k8s/medicure-prod-service.yaml

                    kubectl set image deployment/medicure-deployment \
                        medicure=${IMAGE_NAME}:${BUILD_NUMBER} \
                        -n prod

                    kubectl rollout status deployment/medicure-deployment \
                        -n prod --timeout=180s

                    kubectl get pods -n prod
                '''
            }
        }

        stage('PROD API Verification') {
            steps {
                sh '''
                    echo "Testing Medicure PROD environment"

                    for i in $(seq 1 12); do
                        RESPONSE=$(curl -fsS \
                            http://${WORKER_IP}:30083/searchDoctor/Rajesh || true)

                        if echo "$RESPONSE" | grep -q DOC101; then
                            echo "PROD API verification successful"
                            echo "$RESPONSE"
                            exit 0
                        fi

                        echo "Waiting for PROD application..."
                        sleep 10
                    done

                    echo "PROD API verification failed"
                    exit 1
                '''
            }
        }
    }

    post {
        success {
            echo 'Medicure CI/CD pipeline completed successfully!'
        }

        failure {
            echo 'Medicure CI/CD pipeline failed. Check the stage logs.'
        }

        always {
            sh 'rm -f medicure-app-*.tar'
        }
    }
}
