# Fitness Tracker API

A plain PHP REST API for a Fitness Tracking Android app.

## Setup

1.  **Database**:
    *   Create a MySQL database named `fitness_tracker`.
    *   Import `database/schema.sql` to create tables and seed data.
    *   Update `config/db.php` if your database credentials differ from default (`root`/``).

2.  **Server**:
    *   Serve the project root using a web server (Apache, Nginx, or PHP built-in server).
    *   Example using PHP built-in server:
        ```bash
        php -S localhost:8000
        ```

## API Endpoints

### 1. Register User
**POST** `/api/register.php`

**Request:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "secretpassword",
  "weight_kg": 75.5
}
```

**Response:**
```json
{
  "success": true,
  "user_id": 1
}
```

### 2. Login
**POST** `/api/login.php`

**Request:**
```json
{
  "email": "john@example.com",
  "password": "secretpassword"
}
```

**Response:**
```json
{
  "success": true,
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "weight_kg": 75.5
  }
}
```

### 3. Add Workout
**POST** `/api/workouts/add.php`

**Request:**
```json
{
  "user_id": 1,
  "activity_id": 1, 
  "duration_minutes": 45,
  "distance_km": 5.0,
  "latitude": 37.7749,
  "longitude": -122.4194,
  "workout_date": "2026-03-06 09:00:00"
}
```
*Note: `activity_id` 1 is typically RUNNING (MET ~9.8).*

**Response:**
```json
{
  "success": true,
  "workout_id": 10
}
```

### 4. List Workouts
**GET** `/api/workouts/list.php?user_id=1`

**Response:**
```json
[
  {
    "id": 10,
    "user_id": 1,
    "activity_id": 1,
    "activity_name": "RUNNING",
    "duration_minutes": 45,
    "distance_km": 5,
    "calories_burned": 555,
    "latitude": 37.7749,
    "longitude": -122.4194,
    "workout_date": "2026-03-06 09:00:00"
  }
]
```

### 5. Add Goal
**POST** `/api/goals/add.php`

**Request:**
```json
{
  "user_id": 1,
  "activity_id": 1,
  "goal_type": "DISTANCE",
  "target_value": 20,
  "start_date": "2026-03-01",
  "end_date": "2026-03-07"
}
```

### 6. List Goals
**GET** `/api/goals/list.php?user_id=1`

**Response:**
```json
[
  {
    "id": 1,
    "user_id": 1,
    "activity_id": 1,
    "goal_type": "DISTANCE",
    "target_value": 20,
    "start_date": "2026-03-01",
    "end_date": "2026-03-07",
    "current_value": 5,
    "progress_percent": 25,
    "status": "IN_PROGRESS"
  }
]
```
