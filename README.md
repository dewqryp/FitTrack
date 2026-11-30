# FitTrack

**FitTrack** is a full-stack fitness tracking application for creating workout plans, recording training sessions, and monitoring exercise progress.

The project is built with Java, Spring Boot, PostgreSQL, React, and TypeScript. It is also used as a practical project for developing backend engineering and test automation skills.

## Features

### Authentication and Profile
- User registration and login
- JWT-based authentication
- Protected frontend routes
- Profile management

### Workout Plans
- Create, view, update, and delete workout plans
- Add exercises to workout plans
- Configure sets, reps, rest time, and exercise order

### Exercise Library
- Browse available exercises
- Search exercises by name and description
- Filter exercises by muscle group
- View equipment information

### Workout Sessions
- Start a workout from a training plan
- Record sets, repetitions, and weights
- Edit and delete recorded sets
- Rest timer with pause and reset
- Finish workout sessions

### Statistics
- Workout history
- Completed workout statistics
- Workout volume
- Exercise weight progression chart

### User Interface
- React and TypeScript
- Responsive layout
- Dark theme with pink accents

## Technology Stack

### Backend
- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT
- PostgreSQL
- Flyway
- Maven
- OpenAPI / Swagger

### Frontend
- React
- TypeScript
- Vite
- React Router
- Axios
- CSS

### Infrastructure
- Docker
- Docker Compose
- Git

## Project Structure

```text
FitTrack/
├── backend/
│   └── FitTrackBackend/
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── contexts/
│   │   ├── pages/
│   │   ├── services/
│   │   └── types/
│   └── package.json
├── docker-compose.yml
└── README.md
```

## Getting Started

### Prerequisites

- Java and Maven
- Node.js and npm
- Docker Desktop

### 1. Start Backend and Database

From the project root:

```bash
docker compose up --build -d
```

### 2. Start Frontend

Open a separate terminal:

```bash
cd frontend
npm install
npm run dev
```

### 3. Open the Application

- Frontend: http://localhost:5173
- Backend API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html

## Frontend Production Build

To verify the frontend production build:

```bash
cd frontend
npm run build
```

## API Documentation

The backend API documentation is available through Swagger UI:

http://localhost:8080/swagger-ui/index.html

## Project Goals

FitTrack is developed as a portfolio project to demonstrate practical skills in:

- Java Backend Development
- REST API design
- Spring Security and JWT authentication
- Relational database design
- Docker-based development
- React and TypeScript integration
- API and UI test automation

## Current Development Status

The MVP backend and frontend functionality has been implemented.

The next development phase focuses on automated testing:

- Unit Testing
- Integration Testing
- API Automation with REST Assured
- UI Automation with Selenium
- Allure reporting
- CI/CD with GitHub Actions

---

**FitTrack — Train consistently. Track progress. Improve.**
