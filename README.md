# Plant Care Manager

[![Java CI with Maven in Linux](https://github.com/moein373/plant-care-manager-tdd-final/actions/workflows/maven.yml/badge.svg?branch=main)](https://github.com/moein373/plant-care-manager-tdd-final/actions)
[![Coverage Status](https://coveralls.io/repos/github/moein373/plant-care-manager-tdd-final/badge.svg?branch=main)](https://coveralls.io/github/moein373/plant-care-manager-tdd-final?branch=main)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager-tdd-final&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=moein373_plant-care-manager-tdd-final)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager-tdd-final&metric=coverage)](https://sonarcloud.io/summary/new_code?id=moein373_plant-care-manager-tdd-final)
[![Bugs](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager-tdd-final&metric=bugs)](https://sonarcloud.io/summary/new_code?id=moein373_plant-care-manager-tdd-final)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager-tdd-final&metric=code_smells)](https://sonarcloud.io/summary/new_code?id=moein373_plant-care-manager-tdd-final)
[![Duplicated Lines (%)](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager-tdd-final&metric=duplicated_lines_density)](https://sonarcloud.io/summary/new_code?id=moein373_plant-care-manager-tdd-final)
[![Technical Debt](https://sonarcloud.io/api/project_badges/measure?project=moein373_plant-care-manager-tdd-final&metric=sqale_index)](https://sonarcloud.io/summary/new_code?id=moein373_plant-care-manager-tdd-final)

A desktop application for managing household plants and watering information.

## Features

- Add a new plant
- View all registered plants
- Mark a plant as watered
- Delete a plant

## Build and test

Requirements: Java 17, Maven, Docker.

```bash
mvn verify
```

## Run

Start MongoDB:

```bash
docker compose up -d
```

Then run the main class `com.moein.plantcare.app.swing.PlantSwingApp` from Eclipse.

Stop MongoDB:

```bash
docker compose down
```
