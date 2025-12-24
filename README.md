# Smart City Project

A modern, scalable smart city management system built with Spring Boot, RESTful APIs, and microservices architecture.

## Overview

This project implements a smart city management system that leverages modern technologies to provide efficient urban management solutions. The system includes:
- RESTful APIs for city management
- Real-time data processing with Kafka
- Docker containerization
- Monitoring with Grafana
- Spring Boot microservices architecture

## Features

- Real-time data processing and analytics
- RESTful API endpoints for city services
- Containerized deployment
- Database management
- Monitoring and visualization

## Prerequisites

- Java 21 or higher
- Maven 3.8.x or higher
- Docker and Docker Compose
- Git

## Project Structure

```
smart-city-project/
├── .vscode/            # VS Code configurations
├── docker-compose.yml  # Docker container configuration
├── grafana/           # Grafana monitoring configurations
├── init-db.sql        # Database initialization scripts
├── pom.xml           # Project configuration
├── src/              # Source code
└── target/           # Build output
```

## Getting Started

1. Clone the repository:
```bash
git clone [repository-url]
cd smart-city-project
```

2. Build the project:
```bash
mvn clean install
```

3. Start the services using Docker Compose:
```bash
docker-compose up
```

## Technologies Used

- Spring Boot 3.1.2
- Java 21
- Apache Kafka 3.5.1
- Docker
- Grafana
- Maven

