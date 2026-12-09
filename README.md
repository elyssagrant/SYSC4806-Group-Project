# SYSC4806-Group-Project

## Overview
This repository contains the Group Project for SYSC 4806, Software Engineering Lab.
The team will be implementing the Mini-SurveyMonkey concept, with Spring Feature Toggling.

## Azure Deployment
Domain link: sysc4806-group-16-project-hmace8gzfwbrhagx.norwayeast-01.azurewebsites.net

## State of the Project
Current Project Milestone: 3

The following is a summary of the project's core features and the details of their implementation:

<ins>Table 1: Feature Summary</ins>

Feature | Milestone Implemented | Issue Link(s) |Status
--- | --- | --- | ---
Survey Creation and Viewing | 1 | [#20](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/20), [#37](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/37), [#44](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/44) | Complete
Azure Deployment and CI | 1 | [#16](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/16) | Complete
Stylized Frontend | 2 | [#34](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/34), [#57](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/57), [#62](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/62) | Complete
Survey Answering | 2 | [#19](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/19), [#60](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/60) | Complete
Survey Metrics Page | 2 | [#38](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/38), [#64](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/64), [#68](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/68) | Complete
Feature Toggling with FF4J (for Multi-Select and Decimal Range questions) | 2 | [#73](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/73) | Complete
Survey Closing | 3 | [#82](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/82) | Complete
Survey Discovery | 3 | [#75](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/75) | Complete
Accounts | 3 | [#74](https://github.com/elyssagrant/SYSC4806-Group-Project/pull/74) | Complete

## Model Class Diagram
![uml_class_diagram.png](plantUML/rendered/java-class-diagram.svg)

## Persistable Database Schema
![img.png](temp_database_schema.png)

## Project Kanban
Link to Kanban board: https://github.com/users/elyssagrant/projects/3

## Local Deployment Instructions
1. Clone Waveform's Git repository onto local machine
2. Open project in IntelliJ
3. Build the project by double-clicking the 'package' option from the Maven toolbar (Found at 'Waveform' > 'Lifecycle' > 'package')
4. Navigate to the project's /target directory
5. Right-click on the 'Waveform-1.0-SNAPSHOT.jar' file and select 'Run'
6. Navigate to http://localhost:8080 from browser to access the locally deployed Waveform webapp
