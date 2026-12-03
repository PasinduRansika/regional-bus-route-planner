
# Regional Bus Route Planner

![Java](https://img.shields.io/badge/Language-Java-orange)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)
![Project](https://img.shields.io/badge/Project-University-blue)

## Overview

Regional Bus Route Planner is a Java-based university mini project focused on the practical application of data structures and algorithms.

The project aims to find the fastest and cheapest bus routes between towns in Sri Lanka while considering road closures, traffic congestion and travel costs.

## Academic Information

| Details | Information |
|---|---|
| University | The Open University of Sri Lanka |
| Faculty | Faculty of Engineering Technology |
| Department | Electrical and Computer Engineering |
| Degree | Bachelor of Software Engineering |
| Course | EEI4365 - Data Structures and Algorithms |
| Project Type | Individual Mini Project |
| Academic Year | 2026 |

## Planned Features

- Load bus stops and road information from CSV files.
- Handle road closures and traffic congestion.
- Identify the starting stop based on the registration number.
- Search bus stops by name.
- Find the fastest route based on travel time.
- Find the cheapest route based on bus fare.
- Display the complete route, bus numbers and total cost.
- Display reachable stops sorted by cost.
- Analyse algorithm performance using different graph sizes.

## Data Structures and Algorithms

| Component | Planned Implementation |
|---|---|
| Graph | Weighted adjacency list |
| Hash Table | Custom hash function with separate chaining |
| Priority Queue | Binary min heap |
| Route Finding | Dijkstra's algorithm |
| Sorting | Merge sort |

The required data structures and algorithms will be implemented independently according to the assignment guidelines.

## Technologies and Tools

- Java
- IntelliJ IDEA
- Git
- GitHub
- CSV files

## Dataset

The project uses two CSV files provided for the mini project.

| File | Description |
|---|---|
| `stops.csv` | Information about 50 towns |
| `roads.csv` | Information about 100 two-way roads |

The original datasets will remain unchanged. Network changes will be applied during program execution.

## Current Project Structure

```text
regional-bus-route-planner/
├── data/
│   ├── stops.csv
│   └── roads.csv
├── src/
│   ├── Main.java
│   ├── Stop.java
│   ├── Road.java
│   └── DataLoader.java
├── .gitignore
└── README.md
```

The project structure will be updated as development progresses.

## Development Progress

- [x] Project initialization
- [x] Git and GitHub setup
- [ ] Stage 1 - Data loading and network changes
- [ ] Stage 2 - Graph and hash table
- [ ] Stage 3 - Binary heap, Dijkstra and sorting
- [ ] Stage 4 - Performance analysis and final submission

## Project Objectives

- Improve understanding of data structures and algorithms.
- Apply Java programming and object-oriented concepts.
- Develop problem-solving and algorithm analysis skills.
- Maintain clean, readable and understandable code.
- Practise version control using Git and GitHub.

## Project Status

This project is currently under development as part of the EEI4365 Data Structures and Algorithms mini project.

## Author

**Pasindu Ransika**

Software Engineering Undergraduate  
The Open University of Sri Lanka

GitHub: [PasinduRansika](https://github.com/PasinduRansika)
