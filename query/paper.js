// Rank universities for each topic or in a time interval, based on number of citations and publications​
db.papers.aggregate([
  {
    $match: {
      topics: "QUERY_PARAMETER",
      $expr: { $gte: [
          { $year: "$pubDate" }, 
          { $subtract: [ { $year: "$$NOW" }, 5 ] }
        ] 
      }
    }
  },
  {
    $set: {
      institutions: {
        $reduce: {
          input: {
            $map: {
              input: "$authors",
              as: "author",
              in: "$$author.affiliations"
            }
          },
          initialValue: [],
          in: { $setUnion: [ "$$value", "$$this" ] }
        }
      },
      numCitations: {
        $ifNull: ["$numCitations", 0]
      }
    }
  },
  {
    $unwind: {
      path: "$institutions",
      preserveNullAndEmptyArrays: false
    }
  },
  {
    $group: {
      _id: "$institutions._id",
      name: { $first: "$institutions.name" },
      totalCitations: { $sum: "$numCitations" },
      avgCitations: { $avg: "$numCitations" },
      publications: { $count: {} },
      citedPublications: {
        $sum: {
          $cond: {
            if: { $gte: [ "$numCitations", 1 ] },
            then: 1,
            else: 0
          }
        }
      },
      bigPublications: {
        $sum: {
          $cond: {
            if: { $gte: [ "$numCitations", 15 ] },
            then: 1,
            else: 0
          }
        }
      },
      hugePublications: {
        $sum: {
          $cond: {
            if: { $gte: [ "$numCitations", 100 ] },
            then: 1,
            else: 0
          }
        }
      }
    }
  },
  //Match Stage?
  {
    $project: {
      _id: 1,
      name: 1,
      totalCitations: 1,
      avgCitations: 1,
      publications: 1,
      score: {
        $add: [
          "$citedPublications",
          { $multiply: [ "$bigPublications", 2 ] },
          { $multiply: [ "$hugePublications", 7 ] }
        ]
      }
    }
  },
  {
    $sort: {
      score: -1,
      totalCitations: -1,
      publications: -1
    }
  }
])


//Rank topics for each institution in a time interval ranked by number of papers published
db.papers.aggregate([
  {
    $match: {
      $expr: { $gte: [
          { $year: "$pubDate" }, 
          { $subtract: [ { $year: "$$NOW" }, 5 ] }
        ] 
      }
    }
  },
  {
    $set: {
      institutions: {
        $reduce: {
          input: {
            $map: {
              input: "$authors",
              as: "author",
              in: "$$author.affiliations"
            }
          },
          initialValue: [],
          in: { $setUnion: [ "$$value", "$$this" ] }
        }
      }
    }
  },
  {
    $project: {
      _id: 1,
      institutions: 1,
      topics: 1
    }
  },
  {
    $unwind: {
      path: "$institutions",
      preserveNullAndEmptyArrays: false
    }
  },
  {
    $unwind: {
      path: "$topics",
      preserveNullAndEmptyArrays: false
    }
  },
  {
    $group: {
      _id: {
        institution: "$institutions",
        topic: "$topics"
      },
      publications: { $count: {} },
    }
  },
  {
    $sort: {
      publications: -1
    }
  },
  {
    $group: {
      _id: "$_id.institution",
      topics: { 
        $push: {
          topic: "$_id.topic",
          publications: "$publications"
        }
      }
    }
  }
])


// Single institution variant
db.papers.aggregate([
  {
    $match: {
      $expr: { $gte: [
          { $year: "$pubDate" }, 
          { $subtract: [ { $year: "$$NOW" }, 5 ] }
        ] 
      },
      $expr: { 
        $in: [
          "QUERY_PARAMETER", 
          {
            $ifNull: [
              {
                $map: {
                  input: {
                    $reduce: {
                      input: {
                        $map: {
                          input: "$authors",
                          as: "author",
                          in: "$$author.affiliations"
                        }
                      },
                      initialValue: [],
                      in: { $setUnion: [ "$$value", "$$this" ] }
                    }
                  },
                  as: "affiliation",
                  in: "$$affiliation._id"
                }
              },
              []
            ]
          }
        ]
      }
    }
  },
  {
    $project: {
      _id: 1,
      topics: 1
    }
  },
  {
    $unwind: {
      path: "$topics",
      preserveNullAndEmptyArrays: false
    }
  },
  {
    $group: {
      _id: "$topics",
      publications: { $count: {} },
    }
  },
  {
    $sort: {
      publications: -1
    }
  }
])


// Simple search paper (given a string)
// searches text in title, abstract and keywords, but NOT authors, affiliations and venue name
// title more relevant? How to do it?
// filter by pubDate, topics, (publication type?)

// !!! Richiee un indice con i campi title, keywords e abstract di tipo text
db.papers.aggregate([
  {
    $match: {
      $expr: {
        $and: [
          {
            $gte: [
              "$pubDate",
              new Date("2000-01-01")
            ]
          },
          {
            $lte: [
              "$pubDate",
              new Date("2050-01-01")
            ]
          }
        ]
      },
      topics: "QUERY_PARAMETER",
      $text: {
        $search: "QUERY_PARAMETER",
        $language: "en",
        $caseSensitive: false,
        $diacriticSensitive: false
      }
    }
  },
  {
    $set: {
      textScore: { $meta: "textScore" },
      inTitle: {
        $regexMatch: {
          input: "$title",
          regex: "QUERY_PARAMETER",
          options: "i"
        }
      }
    }
  },
  {
    $sort: {
      inTitle: -1,
      textScore: -1
    }
  }
])