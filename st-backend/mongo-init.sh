#!/usr/bin/env bash
set -e

echo "→ Config-server RS initiate"
mongosh --host mongocfg1:27019 <<'EOF'
rs.initiate({
  _id: "cfgReplSet",
  configsvr: true,
  members: [
    { _id: 0, host: "mongocfg1:27019" },
    { _id: 1, host: "mongocfg2:27019" },
    { _id: 2, host: "mongocfg3:27019" }
  ]
})
EOF

echo "→ Shard 1 RS initiate"
mongosh --host shard1a:27018 <<'EOF'
rs.initiate({
  _id: "shard1RS",
  members: [
    { _id: 0, host: "shard1a:27018" },
    { _id: 1, host: "shard1b:27018" },
    { _id: 2, host: "shard1c:27018" }
  ]
})
EOF

echo "→ Shard 2 RS initiate"
mongosh --host shard2a:27018 <<'EOF'
rs.initiate({
  _id: "shard2RS",
  members: [
    { _id: 0, host: "shard2a:27018" },
    { _id: 1, host: "shard2b:27018" },
    { _id: 2, host: "shard2c:27018" }
  ]
})
EOF

sleep 10   # wait for primaries

echo "→ Add shards to cluster"
mongosh --host mongo:27017 <<'EOF'
sh.addShard("shard1RS/shard1a:27018,shard1b:27018,shard1c:27018")
sh.addShard("shard2RS/shard2a:27018,shard2b:27018,shard2c:27018")
sh.enableSharding("iot")
# Example: shard by hash on deviceId
# sh.shardCollection("iot.yourCollection", { deviceId: "hashed" })
EOF
echo "✓ Mongo cluster ready"
