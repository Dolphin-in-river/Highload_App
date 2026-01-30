#!/bin/bash

# Ждём, пока все инстансы поднимутся
sleep 10

echo "Инициализация конфигурационного репликсета..."
mongosh --host mongo-config:27019 <<EOF
rs.initiate({
  _id: "configReplSet",
  configsvr: true,
  members: [{ _id: 0, host: "mongo-config:27019" }]
})
EOF

sleep 5

echo "Инициализация shard1..."
mongosh --host mongo-shard1-primary:27018 <<EOF
rs.initiate({
  _id: "shard1",
  members: [
    { _id: 0, host: "mongo-shard1-primary:27018" },
    { _id: 1, host: "mongo-shard1-secondary:27028" }
  ]
})
EOF

echo "Инициализация shard2..."
mongosh --host mongo-shard2-primary:27038 <<EOF
rs.initiate({
  _id: "shard2",
  members: [
    { _id: 0, host: "mongo-shard2-primary:27038" },
    { _id: 1, host: "mongo-shard2-secondary:27048" }
  ]
})
EOF

sleep 10

echo "Добавление шардов в mongos..."
mongosh --host mongos:27017 <<EOF
sh.addShard("shard1/mongo-shard1-primary:27018,mongo-shard1-secondary:27028")
sh.addShard("shard2/mongo-shard2-primary:27038,mongo-shard2-secondary:27048")

sh.enableSharding("iot")
sh.shardCollection("iot.operations", { stockId: "hashed" })
EOF

echo "Инициализация завершена!"
