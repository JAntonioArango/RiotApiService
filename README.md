# Riot API Microservice

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen)
![Java](https://img.shields.io/badge/Java-21-blue)
![Redis](https://img.shields.io/badge/Redis-Cache-red)
![WebFlux](https://img.shields.io/badge/WebFlux-Reactive-orange)
![Maven](https://img.shields.io/badge/Maven-Build-blue)
![Swagger](https://img.shields.io/badge/Swagger-API%20Docs-green)
![Docker](https://img.shields.io/badge/Docker-Containerized-blue)

A Spring Boot microservice that provides League of Legends player statistics using the Riot Games API.

## Features

- **Player Information**: Get summoner details by name
- **Rank Information**: Retrieve current ranked status
- **Live Game Status**: Check if player is currently in game
- **Caching**: Redis-based caching for improved performance
- **Rate Limiting**: Built-in rate limiting to respect Riot API limits
- **API Documentation**: Swagger/OpenAPI integration
- **Health Monitoring**: Spring Boot Actuator endpoints

## Prerequisites

- Java 21+
- Maven 3.6+
- Docker & Docker Compose (recommended)
- Riot API Key

**OR for local development:**
- Redis server

## Setup

### Docker Setup (Recommended)

1. **Clone the repository**
2. **Set up environment variables**:
   ```bash
   export RIOT_API_KEY=your-api-key-here
   ```

3. **Run with Docker Compose**:
   ```bash
   docker-compose up --build
   ```

### Local Development Setup

1. **Clone the repository**
2. **Set up environment variables**:
   ```bash
   export RIOT_API_KEY=your-api-key-here
   ```

3. **Start Redis server**:
   ```bash
   redis-server
   ```

4. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

## API Endpoints

- `GET /api/v1/summoner/{summonerName}` - Get summoner information
- `GET /api/v1/summoner/{summonerName}/rank` - Get summoner rank
- `GET /api/v1/summoner/{summonerName}/status` - Check if summoner is in game
- `GET /actuator/health` - Health check endpoint

## Documentation

Visit http://localhost:8080/swagger-ui.html for interactive API documentation.

## Architecture

This microservice demonstrates:

- Reactive programming with WebFlux
- Caching strategies with Redis
- Rate limiting implementation
- Exception handling
- API documentation
- Testing strategies


## Legal Disclaimer

⚠️ **Important Notice**: This project is not affiliated with Riot Games. It is created for educational purposes only to demonstrate Spring Boot microservice development. 

- This is an independent educational project
- Not endorsed by or affiliated with Riot Games
- Uses publicly available Riot Games API
- Complies with Riot Games API Terms of Service
- For learning and portfolio demonstration only
