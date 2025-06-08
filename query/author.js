// H-INDEX e altri indici (Tutto calcolato sugli ultimi 5 anni):
db.authors.aggregate([
  {
    $match: {
      _id: "QUERY_PARAMETER"
    }
  },
  {
    $set: {
      citations: {
        $sortArray: {
          input: {
            $reduce: {
              input: "$papers",
              initialValue: [],
              in: {
                $concatArrays: [
                  "$$value",
                  {
                    $cond: {
                      if: {
                        $gte: [
                          { $year: "$$this.pubDate" },
                          { $subtract: [ { $year: "$$NOW" }, 5 ] }
                        ]
                      },
                      then: [ "$$this.numCitations" ],
                      else: []
                    }
                  }
                ]
              }
            }
          },
          sortBy: -1
        }
      }
    }
  },
  {
    $unwind: {
      path: "$citations",
      includeArrayIndex: "index"
    }
  },
  {
    $group: {
      _id: "$_id",
      hIndex: {
        $max: {
          $cond: {
            if: { $gte: [ "$citations", { $add: ["$index", 1] } ] },
            then: { $add: ["$index", 1] },
            else: "$$REMOVE"
          }
        }
      },
      i10Index: {
        $sum: {
          $cond: {
            if: { $gte: [ "$citations", 10 ] },
            then: 1,
            else: 0
          }
        }
      },
      totalCitations: {
        $sum: "$citations"
      },
      totalPublications: {
        $count: {}
      },
      authorInfo: {
        $first: "$$ROOT"
      }
    }
  },
  {
    $set: {
      authorInfo: {
        indexes: {
          i10Index: "$i10Index",
          hIndex: "$hIndex",
          totalCitations: "$totalCitations",
          totalPublications: "$totalPublications"
        }
      }
    }
  },
  { 
    $replaceWith: "$authorInfo" 
  },
  {
    $project: {
      citations: 0,
      index: 0
    }
  }
])

// H-INDEX e altri indici (Tutto calcolato sia da sempre che sugli ultimi 5 anni):
db.authors.aggregate([
  {
    $match: {
      _id: "QUERY_PARAMETER"
    }
  },
  {
    $set: {
      citations: {
        recent: {
          $sortArray: {
            input: {
              $reduce: {
                input: "$papers",
                initialValue: [],
                in: {
                  $concatArrays: [
                    "$$value",
                    {
                      $cond: {
                        if: {
                          $gte: [
                            { $year: "$$this.pubDate" },
                            { $subtract: [ { $year: "$$NOW" }, 5 ] }
                          ]
                        },
                        then: [ "$$this.numCitations" ],
                        else: []
                      }
                    }
                  ]
                }
              }
            },
            sortBy: -1
          }
        },
        allTime: {
          $sortArray: {
            input: {
              $reduce: {
                input: "$papers",
                initialValue: [],
                in: {
                  $concatArrays: [
                    "$$value",
                    [ "$$this.numCitations" ]
                  ]
                }
              }
            },
            sortBy: -1
          }
        }
      }
    }
  },
  {
    $set: {
      citations: {
        recent: {
          $cond: {
            if: {
              $ne: ["$citations.recent", []]
            }, 
            then: "$citations.recent",
            else: [null]
          }
        },
        allTime: {
          $cond: {
            if: {
              $ne: ["$citations.allTime", []]
            }, 
            then: "$citations.allTime",
            else: [null]
          }
        }
      }
    }
  },
  {
    $unwind: {
      path: "$citations.allTime",
      includeArrayIndex: "index"
    }
  },
  {
    $group: {
      _id: "$_id",
      allTimehIndex: {
        $max: {
          $cond: {
            if: { $gte: [ "$citations.allTime", { $add: ["$index", 1] } ] },
            then: { $add: ["$index", 1] },
            else: 0
          }
        }
      },
      allTimei10Index: {
        $sum: {
          $cond: {
            if: { $gte: [ "$citations.allTime", 10 ] },
            then: 1,
            else: 0
          }
        }
      },
      allTimeTotalCitations: {
        $sum: "$citations.allTime"
      },
      allTimeTotalPublications: {
        $sum: {
          $cond: {
            if: { $ne: [ "$citations.allTime", null ] },
            then: 1,
            else: 0
          }
        }
      },
      authorInfo: {
        $first: "$$ROOT"
      },
      citations: {
        $first: "$citations"
      }
    }
  },
  {
    $set: {
      authorInfo: {
        indexes: {
          allTime: {
            i10Index: "$allTimei10Index",
            hIndex: "$allTimehIndex",
            totalCitations: "$allTimeTotalCitations",
            totalPublications: "$allTimeTotalPublications"
          }
        }
      }
    }
  },
  {
    $unwind: {
      path: "$citations.recent",
      includeArrayIndex: "index"
    }
  },
  {
    $group: {
      _id: "$_id",
      recenthIndex: {
        $max: {
          $cond: {
            if: { $gte: [ "$citations.recent", { $add: ["$index", 1] } ] },
            then: { $add: ["$index", 1] },
            else: 0
          }
        }
      },
      recenti10Index: {
        $sum: {
          $cond: {
            if: { $gte: [ "$citations.recent", 10 ] },
            then: 1,
            else: 0
          }
        }
      },
      recentTotalCitations: {
        $sum: "$citations.recent"
      },
      recentTotalPublications: {
        $sum: {
          $cond: {
            if: { $ne: [ "$citations.recent", null ] },
            then: 1,
            else: 0
          }
        }
      },
      authorInfo: {
        $first: "$authorInfo"
      }
    }
  },
  {
    $set: {
      authorInfo: {
        indexes: {
          recent: {
            i10Index: "$recenti10Index",
            hIndex: "$recenthIndex",
            totalCitations: "$recentTotalCitations",
            totalPublications: "$recentTotalPublications"
          }
        }
      }
    }
  },
  { 
    $replaceWith: "$authorInfo" 
  },
  {
    $project: {
      citations: 0,
      index: 0
    }
  }
])