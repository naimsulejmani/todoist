# Todoist - Multi-Tenant Task Management System

A comprehensive multi-tenant task management application built with Spring Boot, similar to Jira, designed for educational purposes.

## Features

### Multi-Tenancy
- **Schema-based Multi-tenancy**: Each company gets its own database schema
- **Company Registration**: Simple registration process for companies
- **Isolated Data**: Complete data isolation between companies

### User Management
- **Company Admin**: Create and manage users within the company
- **Role-Based Access**: Admin and regular user roles
- **Simple Authentication**: Username/password authentication (no email verification)

### Project & Board Management
- **Projects**: Organize work into projects
- **Boards**: Kanban-style boards within projects
- **Customizable Columns**: Define custom workflow columns (Todo, In Progress, Testing, Review, Done, etc.)
- **Visual Kanban View**: Drag tasks between columns visually

### Task Management
- **Rich Task Details**: Title, description, priority, due date
- **Task Assignment**: Assign tasks to team members
- **Priority Levels**: Low, Medium, High, Critical
- **Task Status**: Move tasks between workflow columns
- **My Tasks View**: Users can view all tasks assigned to them

## Technology Stack

- **Backend**: Spring Boot 3.5.7
- **Java Version**: 21 (compiled from Java 25 source)
- **Database**: PostgreSQL
- **ORM**: JPA/Hibernate
- **Template Engine**: Thymeleaf
- **Validation**: Jakarta Validation
- **Utilities**: Lombok
- **Frontend**: Bootstrap 5, Bootstrap Icons

## Prerequisites

- Java 21 or higher (Java 25 recommended for development)
- Maven 3.6+
- Docker and Docker Compose (for PostgreSQL)

## Getting Started

### 1. Start PostgreSQL Database

```bash
docker compose up -d
```

This will start a PostgreSQL container on port 5432.

### 2. Build the Application

```bash
./mvnw clean install
```

### 3. Run the Application

```bash
./mvnw spring-boot:run
```

The application will be available at `http://localhost:8080`

## Usage Guide

### 1. Register a Company

1. Navigate to `http://localhost:8080`
2. Click "Register Company"
3. Fill in:
   - Company Name
   - Schema Name (lowercase, underscores only, e.g., `acme_corp`)
   - Admin Username
   - Admin Password
4. Click "Register Company"

### 2. Login

1. Enter your:
   - Company Schema (the schema name you registered)
   - Username
   - Password
2. Click "Login"

### 3. Admin Tasks

As an admin, you can:

#### Create Users
1. Go to "Users" menu
2. Click "Add User"
3. Fill in user details
4. Choose if the user should be an admin
5. Click "Add User"

#### Create Projects
1. Go to "Projects" menu
2. Click "Create Project"
3. Enter project name and description
4. Click "Create Project"

#### Create Boards
1. Go to "Boards" menu
2. Click "Create Board"
3. Enter board name, description
4. Select a project
5. Define column names (comma-separated), e.g., `Todo, In Progress, Testing, Review, Done`
6. Click "Create Board"

### 4. Regular User Tasks

#### Create Tasks
1. Click "New Task" from dashboard or boards
2. Fill in:
   - Title
   - Description
   - Select Board and Column
   - Set Priority
   - Assign to a user (optional)
   - Set due date (optional)
3. Click "Create Task"

#### View and Manage Tasks
- **Dashboard**: See all your assigned tasks
- **My Tasks**: Dedicated view for your tasks
- **Board View**: See all tasks in a Kanban-style board
- **Move Tasks**: Click the move button to change task status/column

## Database Schema

The application uses PostgreSQL with schema-based multi-tenancy:

- **Public Schema**: Stores company information
- **Company Schemas**: Each company gets its own schema with:
  - Users
  - Projects
  - Boards
  - Board Columns
  - Tasks

## Project Structure

```
src/
├── main/
│   ├── java/dev/naimsulejmani/todoist/
│   │   ├── config/              # Multi-tenancy configuration
│   │   ├── controller/          # MVC Controllers
│   │   ├── domain/              # JPA Entities
│   │   ├── repository/          # Data repositories
│   │   └── service/             # Business logic
│   └── resources/
│       ├── templates/           # Thymeleaf templates
│       │   ├── auth/           # Login/Register pages
│       │   ├── dashboard/      # Dashboard
│       │   ├── projects/       # Project management
│       │   ├── boards/         # Board management
│       │   ├── tasks/          # Task management
│       │   └── users/          # User management
│       └── application.properties
```

## API Endpoints

### Authentication
- `GET /login` - Login page
- `POST /login` - Authenticate user
- `GET /register` - Company registration page
- `POST /register` - Register new company
- `GET /logout` - Logout

### Dashboard
- `GET /dashboard` - Main dashboard

### Projects
- `GET /projects` - List all projects
- `GET /projects/create` - Create project form
- `POST /projects/create` - Save new project
- `GET /projects/{id}/edit` - Edit project form
- `POST /projects/{id}/edit` - Update project
- `POST /projects/{id}/delete` - Soft delete project

### Boards
- `GET /boards` - List all boards
- `GET /boards/{id}` - View board (Kanban view)
- `GET /boards/create` - Create board form
- `POST /boards/create` - Save new board
- `GET /boards/{id}/edit` - Edit board form
- `POST /boards/{id}/edit` - Update board
- `POST /boards/{id}/delete` - Soft delete board

### Tasks
- `GET /tasks` - List user's created tasks
- `GET /tasks/my-tasks` - List user's assigned tasks
- `GET /tasks/create` - Create task form
- `POST /tasks/create` - Save new task
- `GET /tasks/{id}/edit` - Edit task form
- `POST /tasks/{id}/edit` - Update task
- `POST /tasks/{id}/move` - Move task to another column
- `POST /tasks/{id}/delete` - Soft delete task

### Users (Admin only)
- `GET /users` - List all users
- `GET /users/create` - Create user form
- `POST /users/create` - Save new user
- `GET /users/{id}/edit` - Edit user form
- `POST /users/{id}/edit` - Update user
- `POST /users/{id}/delete` - Soft delete user

### API
- `GET /api/boards/{boardId}/columns` - Get columns for a board (AJAX)

## Configuration

Key configuration in `application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/todoist
spring.datasource.username=admin
spring.datasource.password=admin

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Server
server.port=8080
```

## Security Notes

⚠️ **This is an educational project**. For production use, you should implement:

- Password encryption (BCrypt)
- CSRF protection
- Session management
- Email verification
- OAuth2/JWT authentication
- Input sanitization
- SQL injection prevention
- XSS protection

## Development

### Hot Reload

The project includes Spring Boot DevTools for automatic restart on code changes.

### Database Management

To reset the database:

```bash
docker compose down -v
docker compose up -d
```

### Logs

Application logs are configured to show SQL queries and Hibernate actions for debugging.

## Contributing

This is an educational project for students. Feel free to:

- Add new features
- Improve the UI
- Add unit tests
- Implement security features
- Add more task properties

## License

This project is created for educational purposes.

## Author

Naim Sulejmani - Cacttus Education 2024-25

## Support

For questions or issues, please contact your instructor or open an issue in the repository.

