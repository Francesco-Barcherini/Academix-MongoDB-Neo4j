# Scraping 

## Files

- `scraper.ipynb`: Jupyter notebook to get the eids of the papers.
  - It starts from some given papers and does a BFS to get papers that they cite and that cite them.
- `scraper_papers.py`: Python script to get data of the papers.
- `scraper_authors.py`: Python script to get data of the authors.
- `processing.py`: Python script to process the data and populate the databases.