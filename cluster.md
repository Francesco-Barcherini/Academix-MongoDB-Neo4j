# Cluster configuration

- `10.1.1.39`
- `10.1.1.40`
- `10.1.1.42`

- `ssh root@10.1.1.39`
- `ssh root@10.1.1.40`
- `ssh root@10.1.1.42`

## Config servers

- `mongod --replSet lsmdb_conf --dbpath ~/data_conf_Academix/ --port 27019 --bind_ip localhost,10.1.1.39 --oplogSize 200 --configsvr`
- `mongod --replSet lsmdb_conf --dbpath ~/data_conf_Academix/ --port 27019 --bind_ip localhost,10.1.1.40 --oplogSize 200 --configsvr`
- `mongod --replSet lsmdb_conf --dbpath ~/data_conf_Academix/ --port 27019 --bind_ip localhost,10.1.1.42 --oplogSize 200 --configsvr`

Inside 39:

- `mongosh --port 27019`
- `rsconf = {_id: "lsmdb_conf", configsvr: true, members: [{_id: 0, host: "10.1.1.42:27019", priority:1},{_id: 1, host: "10.1.1.40:27019", priority:2},{_id: 2, host: "10.1.1.39:27019", priority:5}]};`
- `rs.initiate(rsconf);`

To set:

- `w=majority`
- `j=true`
- `wtimeout 1000`
- `r=1`

```
db.adminCommand({
  setDefaultRWConcern: 1,
  defaultWriteConcern: {
    w: "majority",
    wtimeout: 1000,
    j: true
  },
  defaultReadConcern: {
    level: "local"
  }
})
```

## Shard servers

- `mongod --replSet lsmdb_shard --dbpath ~/data_shard_Academix/ --port 27018 --bind_ip localhost,10.1.1.39 --oplogSize 200 --shardsvr`
- `mongod --replSet lsmdb_shard --dbpath ~/data_shard_Academix/ --port 27018 --bind_ip localhost,10.1.1.40 --oplogSize 200 --shardsvr`
- `mongod --replSet lsmdb_shard --dbpath ~/data_shard_Academix/ --port 27018 --bind_ip localhost,10.1.1.42 --oplogSize 200 --shardsvr`

Inside 39:

- `mongosh --port 27018`
- `rsconf = {_id: "lsmdb_shard", members: [{_id: 0, host: "10.1.1.42:27018", priority:1},{_id: 1, host: "10.1.1.40:27018", priority:2},{_id: 2, host: "10.1.1.39:27018", priority:5}]};`
- `rs.initiate(rsconf);`

## Sharding

Inside 39:

- `mongos --configdb lsmdb_conf/10.1.1.39:27019,10.1.1.40:27019,10.1.1.42:27019 --bind_ip localhost,10.1.1.39 --port 27017`
- `mongosh --port 27017`
- `sh.addShard( "lsmdb_shard/10.1.1.39:27018,10.1.1.40:27018,10.1.1.42:27018")`
- `sh.shardCollection("Academix.Users", {_id:"hashed"})`

## Readpreferences nearest

`spring.data.mongodb.uri=mongodb://10.1.1.39:27017,10.1.1.40:27017,10.1.1.42:27017/Academix?replicaSet=lsmdb&retryWrites=true&readPreference=nearest`

## How this is implemented

`mongodbSH.sh` inside each server starts the config and shard server

`mongos.sh` inside 39 starts mongos

`mongodbSH.sh` is run by `mongodb` service
`mongos.sh` is run by `mongos` service in 39
`neo4j` is run by `neo4j` service in 42
