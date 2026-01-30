# highload-2025

**SimpleTrade** – базовая система для учета инвестиций и автоматизации простых торговых операций на рынке акций.

### Акторы системы
- Инвестор:

  - Находить минимальное и максимальное значение цены акции за выбранный период
  - 

  - Просматривать историю сделок по акции. Находить минимум и максимум за выбранный период времени.
  
  - Находить акции с аномально высокой ценой. (Цена покупки или продажи которых на 30% выше, чем обычно.)

  - Находить покупку или продажу аномально большого кол-ва акций в одном пакете. (Более 1000 штук.)

- Торговый бот (автоматизированный агент):

  - Отправляет данные о проведенных сделках на бирже.
  ```
  {
  тип_сделки: продажа,
  тикет_акции: $SBER,
  стоимость_акции: 1899966
  количество: 3,
  id_пользователя: 121121
  }
  ```


### Архитектура
MongoDB: хранение данных (логов) о сделках, пользователях.

PostgreSQL: хранение конечных данных о сделках, пользователях, акциях.

RabbitMQ: передача данных от торговых ботов и биржевых шлюзов.

REST API (Node.js/Java): для взаимодействия с интерфейсом.

Redis: для хранения закэшированных результатов минимальной и мксимальной стоимости акции, текущей стоимости акции, общей стоимости портфеля.

ELK-стек: логирование операций и ошибок.

Метрики: Prometheus для сбора метрик сервисов, Grafana для визуализации при помощи дашбордов.

### Требования
#### 1. Масштаб

Поддержка 100 активных сессий для инвесторов.

Средняя нагрузка: 10 торговых-ботов отправляют данные каждую секунду.

Каждый торговый-бот отправляет от 10 до 100 сообщений в 1 секунду.

Максимальная средняя нагрузка: 1000 сообщений в секунду.

Активные инструменты: 25 акций (только основные и самые популярные акции на рынке IMOEX).

#### 2. Производительность
API-запросы (портфель, история сделок): до 500 мс.

MongoDB: выборка по индексу (20–100 мс).

Запись данных (сделки/котировки): до 1 сек.

REST API -> RABBITMQ → MongoDB (200–500 мс).

####  3. Ежедневный объем:

1 акция = 32.400 записей/день (каждые 1 сек, с 10:00 до 19:00).

100 акций → 3.240.000 записей/день → 97,2 млн/месяц.

Хранилище:

Размер записи: 100 байт → 9,3 ГБ/месяц.

Логи:

32.400 логов/день → 972.000 логов/месяц → ~150 МБ/месяц.

## Диаграмма прецедентов
![img.png](img/userCase.png)

## Диаграмма NoSQL
![img.png](img/nosql.png)

## Диаграмма компонентов
![img.png](img/component.jpg)


## Диаграмма размещения
![img.png](img/deployment.png)


## Поднятые контейнеры в Докер
![img.png](img/docker_containers.png)

## ELK
![img.png](img/elk.png)

## Prometheus
![img.png](img/prometheus.png)

## Grafana CPU_USAGE 
![img.png](img/grafana.png)

## Alerts in Grafana
![img.png](img/alerts.png)



## Нагрузочное тестирование при помощи Tsung

#### 1) Scenario-1 Отправка 1000 POST запросов на iot-controller. Каждые 10 секунд на протяжении 2 минут
## Scenario-1
![img.png](img/scenario1.png)
![img.png](img/scenario1_grafana.png)

#### 2) Scenario-2 Отправка 100 POST запросов на iot-controller. Каждую 1 секунду на протяжении 2 минут
![img.png](img/scenario2.png)
![img.png](img/scenario2_grafana.png)

#### 3) Scenario-3 Отправка 2000 POST запросов на iot-controller. Каждую 1 секунду на протяжении 2 минут
![img.png](img/scenario3.png)
![img.png](img/scenario3_grafana.png)



## Масштабирование

### Вертикальное масштабирование

Изначально было:
```yaml
  mem_limit: 512m
  cpus: 1
```
![img.png](img/VS_before.png)
![img.png](img/VS_before_grafana.png)

Стало:
```yaml
  mem_limit: 2g
  cpus: 2
```
![img.png](img/VS_after.png)
![img.png](img/VS_after_grafana.png)

Выводы:

Из-за роста производительности ускорились:
1) Загрузка страницы (0.45 сек (mean)	0.15 сек (mean))
2) Обработка запроса. (0.45 сек (mean)	0.15 сек (mean))
Однако вместе с этим увеличилась и нагрузка на CPU. (59.38%	72.58%)


### Горизонтальное масштабирование
![img.png](img/replcation_docker.png)
Использовали docker swarm

3 реплики

![img.png](img/HS_before.png)
![img.png](img/HS_before_grafana.png)

5 реплик

![img.png](img/HS_after.png)
![img.png](img/HS_after_grafana.png)

1) Страницы обрабатываются медленнее.
2) Пропускная способность ниже.
3) Нагрузка на CPU больше.
4) Деградация производительности.

Первый тест показывает более высокую производительность, меньшие задержки, больше обработанных запросов и трафика.
Это значит, что для нашей системы оптимальнее ограничится 3 репликами в случае горизонтального масштабирования.


### Балансировщик

Для равномерного распределения входящего трафика между несколькими экземплярами сервиса iot_controller был настроен
балансировщик нагрузки Nginx с использованием метода round-robin.
Этот метод последовательно перенаправляет каждый новый запрос на следующий сервер в списке.

![img.png](img/nginx.png)
![img.png](img/nginx_grafana.png)

Показатели с nginx ухудшились по сравнению с случаем с 5 репликами.

1) Уменьшение задержек при подключении. (16.53 мс	24.03 мс)
2) Страницы обрабатываются медленнее. (	0.24 сек	0.78 сек)
3) Пропускная способность ниже. (996.2 req/sec	746.2 req/sec)
4) Нагрузка на CPU больше. (92.62 %	95.65 %)
5) деградация производительности. (691.04 /sec	493.64 /sec)

```
events { }

http {
    upstream iot_controller_backend {
        server iot_controller:8082;
    }

    server {
        listen 80;

        location / {
            proxy_pass http://iot_controller_backend;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        }
    }
}

```


## Redis

Подключили сервис Redis для кэширования ответов на запрос.
Чтобы он кэшировал запросы, поступающие за одну минуту

![img.png](img/postman1.png)

![img.png](img/postman2.png)

Заметим, что время выполнения операций в postman уменьшилось с 8,27 сек до 40мс. Примерно на  98,5%. 


## Репликация

Сделали репликацию БД Postgres. Сравнили производительность без него, с синхронной и асинхронной репликацией.

##### До репликации:
![img.png](img/before_replication.png)
![img.png](img/before_replication_grafana.png)

Внедрили контейнеры postgres master-slave

```yaml
  postgres-master:
    container_name: postgres-master
    image: bitnami/postgresql:latest
    environment:
      - POSTGRESQL_REPLICATION_MODE=master
      - POSTGRESQL_REPLICATION_USER=replicator
      - POSTGRESQL_REPLICATION_PASSWORD=replica_pass
      - POSTGRESQL_USERNAME=postgres
      - POSTGRESQL_PASSWORD=postgres
      - POSTGRESQL_DATABASE=rules
    ports:
      - "5433:5432"
    volumes:
      - postgres_master_data:/bitnami/postgresql
    networks:
      - iot-network

  postgres-replica:
    container_name: postgres-replica
    image: bitnami/postgresql:latest
    depends_on:
      - postgres-master
    environment:
      - POSTGRESQL_REPLICATION_MODE=slave
      - POSTGRESQL_REPLICATION_USER=replicator
      - POSTGRESQL_REPLICATION_PASSWORD=replica_pass
      - POSTGRESQL_MASTER_HOST=postgres-master
      - POSTGRESQL_MASTER_PORT_NUMBER=5432
      - POSTGRESQL_PASSWORD=postgres
    ports:
      - "5434:5432"
    volumes:
      - postgres_replica_data:/bitnami/postgresql
    networks:
      - iot-network
```

![img.png](img/synch_replica.png)
![img.png](img/synch_replica_grafana.png)

Это синхронная репликация. Заметили большое падение производительности.
(С 2.38msec до 45.50msec, так же увеличились затраты на CPU 46% -> 73%)


Изменили тип репликации. Включили асинхронность.
```yaml
      - POSTGRESQL_SYNCHRONOUS_COMMIT=off
      - POSTGRESQL_WAL_LEVEL=replica
```

![img.png](img/asynch_replica.png)
![img.png](img/asynch_replica_grafana.png)

Производительность вернулась к изначальным параметрам. Но увеличили общую надежность системы.

```yaml
  # ======== Shard 1 =========
  mongo-shard1-primary:
    image: mongo:6.0
    container_name: mongo-shard1-primary
    command: mongod --shardsvr --replSet shard1 --port 27018 --bind_ip_all
    ports:
      - "27018:27018"
    volumes:
      - mongo_shard1_primary:/data/db
    networks:
      - iot-network
      - 
  mongo-shard1-secondary:
    image: mongo:6.0
    container_name: mongo-shard1-secondary
    command: mongod --shardsvr --replSet shard1 --port 27028 --bind_ip_all
    ports:
      - "27028:27028"
    volumes:
      - mongo_shard1_secondary:/data/db
    networks:
      - iot-network

  # ======== Shard 2 =========
  mongo-shard2-primary:
    image: mongo:6.0
    container_name: mongo-shard2-primary
    command: mongod --shardsvr --replSet shard2 --port 27038 --bind_ip_all
    ports:
      - "27038:27038"
    volumes:
      - mongo_shard2_primary:/data/db
    networks:
      - iot-network

  mongo-shard2-secondary:
    image: mongo:6.0
    container_name: mongo-shard2-secondary
    command: mongod --shardsvr --replSet shard2 --port 27048 --bind_ip_all
    ports:
      - "27048:27048"
    volumes:
      - mongo_shard2_secondary:/data/db
    networks:
      - iot-network
```

![img.png](img/mongo_docker.png)

Запустим нагрузочное тестирование.


docker-compose -f docker-compose-db-shard.yml exec tsung tsung -f /tsung/config/scenario3.xml start

![img.png](img/shard.png)
![img.png](img/shard_grafana.png)

В mongoCompass можем получить информацию из этих БД
![img.png](img/mongo.png)

Из-за возрастания сложности самого запроса, координации между шардами (высчитывания shardKey), уменьшилась производительность.
Также выросло CPU (С 46% до 81%)
При больших нагрузках это оправдано, так как добавляет большей надежности и устойчивости приложению.

### Выводы:
Репликация добавляет устойчивость — сбой одного узла не приводит к недоступности.

Шардинг обеспечивает горизонтальное масштабирование, но требует более сложной настройки.
