# Test RESTful APIs
- OK -> tastato sulle VM
- OK_Avena -> testato su antocio

## GuestController
- POST user                     OK
- GET venue/id                  OK
- GET venue/institutions        OK_Avena (Papers.affiliation != isCurrent), LIMIT?
- GET suggestion/paper          OK_Avena
- GET search/paper              Problema date
- GET search/author             OK_Avena
- GET rainking/topics           OK_Avena (Timeout, LIMIT?)
- GET ranking/institutions      OK_Avena (LIMIT?)
- GET paper/id                  OK_Avena
- GET paper/id/citations        OK_Avena
- GET paper/id/authors          Aggiungere campi ridondanti
- GET institution/id            OK_Avena
- GET institution/venues        OK_Avena
- GET institution/collaborations OK_Avena
- GET author                    Indici sbagliati?
- GET author/id/affiliations    OK_Avena
- GET author/distance           OK_Avena (solo :WROTE?)