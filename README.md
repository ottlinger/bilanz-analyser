# bilanz-analyser
Helper to analyze the local Bilanz file (idea from 2026-02-03)

[![GitHub Action master branch status](https://github.com/ottlinger/bilanz-analyser/actions/workflows/maven.yml/badge.svg?branch=main)](https://github.com/ottlinger/bilanz-analyser/actions)

[![AGPL v3.0](https://img.shields.io/github/license/ottlinger/bilanz-analyser.svg)](https://www.gnu.org/licenses/agpl-3.0.en.html)

[![codecov](https://codecov.io/gh/ottlinger/bilanz-analyser/branch/main/graph/badge.svg?token=JSKF2UJRRN)](https://codecov.io/gh/ottlinger/bilanz-analyser)

## Abstract

I do have a highly-customized ODS/spreadsheet with my personal balance sheet. 
It contains a bunch of tables with certain logics.

### Spending

One of them is called Ausgaben/spending and its data is supposed to be visualised with this application.
Other spending type entries are taken from the worksheets:
* Ausgaben
* HausNK
* regelmäßige Ausgaben

### Income

Income entries are taken from the worksheet 'Einnahmen'.

Empty rows and rows with no date are skipped.

# Roadmap

1. ☑️ Process an ODS file and parse its rows - see issue [#3](https://github.com/ottlinger/bilanz-analyser/issues/3) - 2026-02
2. ☑️ Upload an ODS file via a webform for data analysis - 2026-03
3. ☑️ Load and extract its data into an in-memory-database (h2) - 2026-04
4. ☑️ Perform data visualisation on this database to allow drilldowns and lists in various dimensions - 2026-12

## Bootstrap integration

* Latest Bootstrap version: **5.3.9**
* Bootstrap documentation: https://getbootstrap.com/docs/5.3/getting-started/download/
* In *src/main/resources/static* all Bootstrap CSS and JS files are pre-integrated

### Updating Bootstrap

To update Bootstrap to a newer version:

```bash
# Download latest Bootstrap 5.x distribution
cd /tmp
mkdir bootstrap-update
cd bootstrap-update

# Download CSS files
wget https://cdn.jsdelivr.net/npm/bootstrap@5.3.9/dist/css/*.css

# Download JS files
wget https://cdn.jsdelivr.net/npm/bootstrap@5.3.9/dist/js/*.js

# Copy to project
cp *.css /path/to/bilanz-analyser/src/main/resources/static/css/
cp *.js /path/to/bilanz-analyser/src/main/resources/static/js/
```

Alternatively, using npm:

```bash
cd src/main/resources/static
npm install bootstrap@latest
cp -r node_modules/bootstrap/dist/* ./
```

## ECharts

The Apache project ECharts provides interactive visualization:
* https://www.jsdelivr.com/package/npm/echarts
* Download and put in *src/main/resources/static*
* Current setup uses ECharts for dashboard charts and analytics

## Bootstrap icon integration

* https://icons.getbootstrap.com/
* download ZIP
* put all files from the zip into [src/main/resources/static/css/icons/](./src/main/resources/static/css/icons/)
```bash
https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.min.css
```
* Find an icon via: https://icons.getbootstrap.com/?q=file

## Favicon

Generated via https://realfavicongenerator.net/
