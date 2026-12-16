# HomeOps Design Document

## REST API Endpoints

| Method | Endpoint | Purpose
|---|---|---|
| POST | /api/tasks | Create a task |
| GET | /api/tasks | Retrieve all tasks |
| GET | /api/tasks/{id} | Retrieve a specific task |
| PUT | /api/tasks/{id} | Update a task |
| DELETE | /api/tasks/{id} | Delete a task |
| POST | /api/tasks/{id}/completions | Complete a task |
| GET | /api/tasks/{id}/completions | Retrieve completion history |
