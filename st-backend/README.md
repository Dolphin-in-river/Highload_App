# IoT Solution

Это готовый проект, демонстрирующий работу многоуровневого IoT-приложения:

- data-simulator: эмулятор устройств, генерирует данные и отправляет в IoT Controller
- iot-controller: принимает данные (REST), сохраняет в MongoDB и публикует сообщения в очередь RabbitMQ
- rule-engine: читает сообщения из очереди, проверяет правила, записывает алерты в MongoDB

Используется:
- MongoDB для хранения сообщений и алертов
- RabbitMQ для асинхронного взаимодействия
- Docker Compose для оркестрации

## Как запустить

1. Установите Docker и Docker Compose.
2. В корне проекта (где лежит docker-compose.yml) выполните:

   ```bash
   # Собрать все сервисы
   mvn clean package -DskipTests

   # Запустить docker-compose
   docker-compose up --build
