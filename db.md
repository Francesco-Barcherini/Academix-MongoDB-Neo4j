## Functional Requirements

### GUEST

- The system must allow all users to do a keyword-based search for papers and authors (Più specifico?)
- The system should allow all users to filter the search results by date or venue and choose between different ordering criteria
- The system must allow all users to see the details of a publication such as title, authors, abstract, cited papers, papers citing it, ...
- The system must allow all users to see the details of an author such as full name, affiliation, short biography (if present), papers published and citations indexes
- The system should allow all users to list an author most common co-authors and compute the collaboration distance between two given authors
- The system must allow all users to see a list of all papers published on a given venue
- The system must allow all users to see a list of all authors affiliated with an institution
- The system should allow all users to see an institution's number of pubblications for each venue and the number of collaborations with other institutions
- The system should allow all users to see the number of pubblications on a venue for each institution
- The system should allow all users to see a list of institutions or authors ranked by publications and citations in a given research field (and time interval)
 (Qualcos'altro con le statistiche???)

### USER

- The system must allow users to register an account and edit its settings
- The system must allow registered users to follow authors
- The system must allow registered users to see new publications by followed authors
- The system should give registered users recommendations for related authors and papers prioritizing followed authors and their publications
- The system should allow registered users who are also authors to link their profile to the author page
- The system should allow registered users linked to an author to modify its biography and affiliation and add papers published by them

### ADMIN

- The system must allow administrators to manage users (troppo vago?)
- The system must allow administrators to add new authors, papers, institutions and venues and edit or delete existing ones

## Non-Functional Requirements

(Fanno schifissimo)

- The system must use both a DocumentDB and a GraphDB
- (Qualcosa sulle repliche?)

(RUBATI:)

- The system must be a website application.
- The system must encrypt users' passwords.  
- The system must communicate with any user by using a secure communication channel (HTTPS).
- The system must be developed by using an OOP language (i.e.: Java, Python, etc.)
- The system should be available 24 * 7.
- The system should ensure eventual consistency.
- The system must be intuitive to use for users without any specific training.
- The system must be able to run on at least the following main browsers: Google Chrome, Mozilla Firefox and Edge.

## Queries

### DocumentDB Queries (at least 3 using aggregation)

 CRUD (vanno elencate?)

 Search author (given a string)
 Search author + filter (given a string and a "filter")
 Search paper (given a string)
 Search paper + filter (given a string and a "filter")

 ~CRUD: All about an author (given an author id) - NOTE: indexes or the data to compute them must be returned (optional imput date for indexes of the last n years)
 CRUD: All about a paper (given a paper id)

 (Ordered) Number of pubblications on each venue (given an institution) - Forse su graph è più rapido...
 (Ordered) Number of collaborations with all other institutions (given an institution) - Forse su graph è più rapido...
 (Ordered) Number of pubblications by each institution (given a venue) - Forse su graph è più rapido...

 Ranked (based on publications and citations?) list of all institutions (given a research field) - Optional: Input also a time intereval to consider
 Ranked (based on publications and citations?) list of all authors (given a research field) - Optional: Input also a time intereval to consider

 (Qualcos'altro con le statistiche???)

 CRUD: User creation, edit, deletion
 CRUD: Account linking
 CRUD: Author creation, edit, deletion
 CRUD: Paper creation, edit, deletion
 Other administration functions

### GraphDB Queries

 CRUD (vanno elencate?)

 Incoming citations (given a paper id)
 Outgoing citations (given a paper id)
 Co-authors ordered by most collaborations (given an author id) - Optional: priority to followed authors
 Collaboration distance (given two author ids) - Optional: show min. distance path
 List of all papers published on a given venue (given a venue name)
 List of all authors affiliated with an institution (given an institution)

 CRUD: User creation, edit, deletion
 CRUD: Follow and unfollow
 Pubblications by followed authors since last visit (given a user id and a timestamp)
 Reccomendations
 CRUD: Author creation, edit, deletion
 CRUD: Paper creation, edit, deletion
 Other administration functions

# Collections

## DocumentDB

### Paper

```json
{
 id,
 doi,
 title,
 abstract,
 pubDate,
 numPages,
 keyWords, // Deve essere una singola stringa con tutto concatenato
 topics: [string], // macroareas
 authors: [
  {
   authorId, 
   name, 
   affiliations: [string], // Se usiamo l'oggetto institution dobbiamo salvare anche l'id...
  }
 ],
 numCitations,
 venue: {
  id,
  name,
 },
 link,
}
```

#### Queries

- Create a paper (admin or User)
- Update, Delete a paper (admin or Author-linked User of this paper)
- Simple search paper (given a string)
  - searches text in title, abstract, authors, affiliations, keywords, venue name
    - **title more relevant? How to do it?**
  - filter by pubDate, numPages, topics
- Top 3 venues for each institution in a time interval ranked by number of papers published
- Show the number of publications for each venue/institution in a time interval or per topic
- Rank universities for each topic or in a time interval, based on number of citations and publications​

*institution? citation?* -> ha senso creare queste collection per

1. allargare il DB
2. aumentare le ridondanze per le query aggregate su citazioni e institutions/venue

oppure no?

### Author

```json
{
 id,
 orcid,
 name,
 // Se abbiamo le date di inizio e fine:
 affiliations: [
  {
   institutionId,
   name,
   startDate,
   endDate,
  }
 ],
 // Se non abbiamo le date di inizio e fine:
 currentAffiliations: [
  {
   institutionId,
   name
  }
 ],
 pastAffiliations: [
  {
   institutionId,
   name
  }
 ],
 // --
 biography,
 papers: [
  {
   paperId, 
   title,
   pubDate,
   numCitations,
  }
 ], 
}
```

#### Queries

- Create an author (Admin or User)
- Update, Delete an author (given an id, Admin or Author-linked User)
- Simple search author (given a string)
  - searches text in name, biography, nationality, affiliations, papers.title, papers.venue
    - name more relevant? How to do it?
  - filter by nationality, birthDate
- Compute the authors’ h-index and i10-index​ (given the id)
- Ranked (based on publications and citations) list of all authors - Optional: Input also a time interval to consider or a topic

### User

```json
{
 id,
 username,
 passwordHash
 email,
 authorId,
 isAdmin,
 registrationDate,
 settings: {
  bgColor,
  textColor,
  fontFamily,
 }, 
}
```

- CRUD: User creation, edit, deletion (Admin, User)
- link User to Author (given User id and Author id)
- login/registration related queries
- trend of account creations in a time interval

### Venue

```json
{
 id,
 title,
 type,
 // Book
 publisher, // ??

 // Journal
 e-issn,
 issn,
 publisher,

 // Conference
 year, // Stessa conferenza anni diversi sono venue diverse?
 description,

}
```

- CRUD

### Institution

```json
{
 id,
 name,
 description,
 type???
}
```

- CRUD

## GraphDB

### Paper

- id
- title
- pubDate

### Author

- id
- name

### User

- id
- username
- lastNewsCheckDate

### Venue

- id
- name

### Institution

- id
- name

### Paper-CITES->Paper (FATTO)

### Author-WROTE->Paper (FATTO)

### Author-AFFILIATED_TO->Institution (FATTO)

- current (true/false)

### User-FOLLOWS->Author (DA CREARE USER)

### Venue-PUBLISHED->Paper (FATTO)

- CRUD
- (Ordered) Number of pubblications on each venue (given an institution)
- (Ordered) Number of pubblications by each institution (given a venue)
- (Ordered) Number of collaborations with all other institutions (given an institution)
- recommended papers and authors ordered by ???
  - given a paper
  - given an author
- distance between two authors?

## Neo4j indexes

```cypher
CREATE INDEX author_id_index FOR (n:Author) ON (n.id)
CREATE INDEX institution_id_index FOR (n:Institution) ON (n.id)
CREATE INDEX paper_id_index FOR (n:Paper) ON (n.id)
CREATE INDEX venue_id_index FOR (n:Venue) ON (n.id)
```
