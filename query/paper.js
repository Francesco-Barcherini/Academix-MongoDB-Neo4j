// Rank universities for each topic or in a time interval, based on number of citations and publications​
db.papers.aggregate([
  {
    $match: {
      topics: "QUERY_PARAMETER",
      $expr: { $gte: [
          { $year: { $dateFromString: { dateString: "$pubDate" } } }, 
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
    $unwind: {
      path: "$institutions",
      preserveNullAndEmptyArrays: false
    }
  },
  {
    $group: {
      _id: "$institutions",
      totalCitations: { $sum: "$citations" },
      avgCitations: { $avg: "$citations" },
      publications: { $count: {} },
      citedPublications: {
        $sum: {
          $cond: {
            if: { $gte: [ "$citations", 1 ] },
            then: 1,
            else: 0
          }
        }
      },
      bigPublications: {
        $sum: {
          $cond: {
            if: { $gte: [ "$citations", 15 ] },
            then: 1,
            else: 0
          }
        }
      },
      hugePublications: {
        $sum: {
          $cond: {
            if: { $gte: [ "$citations", 100 ] },
            then: 1,
            else: 0
          }
        }
      }
    }
  },
  {
    $project: {
      _id: 1,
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
          { $year: { $dateFromString: { dateString: "$pubDate" } } }, 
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