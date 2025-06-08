# Test RESTful APIs
- OK -> tastato sulle VM
- OK_Avena -> testato su antocio

## GuestController
- POST user                     OK
- GET venue/id                  OK
- GET venue/institutions        OK
- GET suggestion/paper          OK
- GET search/paper              Problema date
- GET search/author             OK
- GET ranking/topics            OK
- GET ranking/institutions      OK
- GET paper/id                  OK
- GET paper/id/citations        OK
- GET paper/id/authors          OK
- GET institution/id            OK
- GET institution/venues        OK
- GET institution/collaborations OK
- GET author                    OK (Questione years se non ha autori)
- GET author/id/affiliations    OK
- GET author/distance           OK

## UserController
- GET id                        OK
- PUT id                        OK
- DELETE id                     OK
- GET id/follow                 OK
- POST id/follow                OK
- DELETE id/follow              OK
- GET id/linkAuthor             OK
- POST id/linkAuthor            OK
- PUT id/linkAuthor             OK
- DELETE id/linkAuthor          OK
- GET id/suggestion/paper       OK

## AuthorController
- PUT id                        OK
- DELETE id                     OK
- POST id/affiliation           OK
- PUT id/affiliation            OK
- DELETE id/affiliation         OK
- POST paper                    OK
- PUT paper/id                  OK
- DELETE paper/id               OK
- POST id/wrote                 OK
- DELETE id/wrote               OK
- POST paper/id/publisher       OK
- DELETE paper/id/publisher     OK
- POST paper/id/cites           OK
- DELETE paper/id/cites         OK

## AdminController
- POST institution              OK
- PUT institution/id            OK
- DELETE institution/id         OK
- 

TODO
- Numeri veri stats home.html
- Top rankings veri
- Metrics: last 5 e sempre