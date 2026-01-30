@Library('COSM-Jenkins-libs') _

def WORKDIR = 'st-backend'

pipeline {
    agent none
    options { skipDefaultCheckout(true) }

    stages {
        stage('Preparation') {
            agent { node { label 'master' } }
            steps {
                step([$class: 'WsCleanup'])
                checkout scm
                sh 'git log -n1 --format=%h > currentVersion'
                stash name: 'workspace', includes: '**'
            }
        }

        stage('Build application') {
            agent {
                docker {
                    image 'docker-builder'
                    reuseNode true
                    args '-u root --net="main_bridge" -v /var/run/docker.sock:/var/run/docker.sock'
                }
            }
            steps {
                unstash 'workspace'
                sh '''
                    set -eu
                    TAG=$(cat currentVersion)
                    docker build -t iot-controller:${TAG}  -f st-backend/iot-controller/Dockerfile   st-backend/iot-controller
                    docker build -t rule-engine:${TAG}     -f st-backend/rule-engine/Dockerfile      st-backend/rule-engine
                    docker build -t data-simulator:${TAG}  -f st-backend/data-simulator/Dockerfile  st-backend/data-simulator
                '''
            }
        }

//         stage('Load testing application') {
//             agent {
//                 docker {
//                     image 'docker-builder'
//                     reuseNode true
//                     args '-u root --net="main_bridge" -v /var/run/docker.sock:/var/run/docker.sock'
//                 }
//             }
//             environment {
//                 SCENARIO = "${params.SCENARIO ?: 'scenario1.xml'}"
//             }
//             steps {
//                 unstash 'workspace'
//                 dir("${WORKDIR}") {
//                     sh '''
//                       set -eu
//                       TAG=$(cat ../currentVersion)
//
//                       echo "+++ run compose-stack"
//                       docker rm -f postgres || true
//
//                       # запускаем стэк и ждём, пока tsung завершится первым
//                       docker compose -f docker-compose-test.yml up --build --abort-on-container-exit
//
//                       # --- выясняем реальный exit-code tsung ---------
//                       TSUNG_CID=$(docker compose -f docker-compose-test.yml ps -q tsung)
//                       TSUNG_CODE=$(docker inspect "$TSUNG_CID" --format='{{.State.ExitCode}}')
//                       echo "Tsung exited with: $TSUNG_CODE"
//
//                       # --- собираем статистику, если всё ок ----------
//                       if [ "$TSUNG_CODE" = "0" ]; then
//                           LOGDIR=$(ls -td "$HOME"/.tsung/log/* | head -1)
//                           docker compose -f docker-compose-test.yml run --rm \
//                               --entrypoint /usr/local/lib/tsung/bin/tsung_stats.pl \
//                               tsung --stats "$LOGDIR/tsung.log"
//                       fi
//
//                       echo "$TSUNG_CODE" > ../tsung-exit-code
//                     '''
//                 }
//             }
//             post {
//                 success {
//                     script {
//                         // архивируем, если тест прошёл
//                         if (readFile('tsung-exit-code').trim() == '0') {
//                             archiveArtifacts artifacts: '**/*.html,**/*.png,**/*.xml', fingerprint: true
//                         } else {
//                             currentBuild.result = 'UNSTABLE'
//                         }
//                     }
//                 }
//                 always {
//                     dir("${WORKDIR}") {
//                         sh 'docker compose -f docker-compose-test.yml down -v --remove-orphans || true'
//                     }
//                 }
//             }
//         }
    }

    post {
        always {
            node('master') {
                script {
                    env.GIT_URL = env.GIT_URL_1
                    notifyRocketChat(
                        channelName: 'dummy',
                        minioCredentialsId: 'jenkins-minio-credentials',
                        minioHostUrl: 'https://minio.cloud.cosm-lab.science'
                    )
                    withCredentials([string(credentialsId: 'CloudRushTlg-token', variable: 'TLG_TOKEN')]) {
                        notifyTelegram(
                            minioHostUrl: 'https://minio.cloud.cosm-lab.science',
                            botIdAndToken: env.TLG_TOKEN,
                            chatId: '-1002474884172',
                            threadId: '2'
                        )
                    }
                }
            }
        }
    }
}
