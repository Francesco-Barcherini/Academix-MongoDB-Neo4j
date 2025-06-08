# Cluster configuration

- `10.1.1.39`
- `10.1.1.40`
- `10.1.1.42`

- `ssh root@10.1.1.39`
- `ssh root@10.1.1.40`
- `ssh root@10.1.1.42`

## Config servers

- `mongod --replSet lsmdb --dbpath ~/data_Academix/ --port 27017 --bind_ip localhost,10.1.1.39 --oplogSize 200`
- `mongod --replSet lsmdb --dbpath ~/data_Academix/ --port 27017 --bind_ip localhost,10.1.1.40 --oplogSize 200`
- `mongod --replSet lsmdb --dbpath ~/data_Academix/ --port 27017 --bind_ip localhost,10.1.1.42 --oplogSize 200`

Inside 39:

- `mongosh --port 27017`
- `rsconf = {_id: "lsmdb", members: [{_id: 0, host: "10.1.1.42", priority:1},{_id: 1, host: "10.1.1.40", priority:2},{_id: 2, host: "10.1.1.39", priority:5}]};`
- `rs.initiate(rsconf);`

To set:

- `w=majority`
- `j=true`
- `wtimeout 1000`
- `r=1`

Inside 39 mongosh:
```js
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

## Readpreferences nearest

`spring.data.mongodb.uri=mongodb://10.1.1.39:27017,10.1.1.40:27017,10.1.1.42:27017/Academix?replicaSet=lsmdb&retryWrites=true&readPreference=nearest`

## How this is implemented

`mongodbSH.sh` inside each server starts the replica server

`mongodbSH.sh` is run by `mongodb` service
`neo4j` is run by `neo4j` service in 42
