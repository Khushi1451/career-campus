# Task Manager Frontend

A clean and modern React frontend for the Task Management application.

## Features

- **User Authentication**: Login and registration functionality
- **Task Management**: Create, view, and manage tasks
- **Task Status**: Mark tasks as done or missed
- **Responsive Design**: Works on desktop and mobile devices
- **Clean UI**: Modern, professional interface with smooth animations

## Prerequisites

- Node.js (version 16 or higher)
- Your Spring Boot backend running on `http://localhost:8080`

## Installation

1. Navigate to the frontend directory:
   ```bash
   cd career-campus-frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   npm run dev
   ```

4. Open your browser and go to `http://localhost:5173`

## Backend Setup

Make sure your Spring Boot backend is running:

1. Navigate to the tasks directory:
   ```bash
   cd tasks
   ```

2. Start the Spring Boot application:
   ```bash
   ./mvnw spring-boot:run
   ```

The backend should be running on `http://localhost:8080`

## API Endpoints Used

The frontend connects to these backend endpoints:

- `POST /api/users/register` - User registration
- `POST /api/users/login` - User login
- `GET /api/tasks/user/{userId}` - Get tasks for a specific user
- `POST /api/tasks/{userId}` - Create a new task
- `PUT /api/tasks/{id}/done` - Mark task as done
- `PUT /api/tasks/{id}/missed` - Mark task as missed

## Features Overview

### Authentication
- Clean login/register forms with tab switching
- Form validation and error handling
- Secure password fields

### Task Management
- Add new tasks with subject and description
- View tasks organized by status (Pending, Done, Missed)
- Mark tasks as completed or missed with one click
- Real-time task count display

### User Interface
- Modern gradient background
- Card-based layout for tasks
- Hover effects and smooth transitions
- Responsive design for mobile devices
- Color-coded task status indicators

## Project Structure

```
src/
├── App.jsx          # Main application component
├── App.css          # Application styles
├── index.css        # Global styles
└── main.jsx         # Application entry point
```

## Customization

You can customize the application by:

1. **Colors**: Modify the CSS variables in `App.css`
2. **API Base URL**: Change the `API_BASE` constant in `App.jsx`
3. **Styling**: Update the CSS classes to match your brand

## Troubleshooting

- **CORS Issues**: Make sure your backend has CORS configured to allow requests from `http://localhost:5173`
- **Connection Errors**: Ensure your backend is running on port 8080
- **Build Issues**: Try deleting `node_modules` and running `npm install` again

## Technologies Used

- React 18
- Vite (Build tool)
- CSS3 (Styling)
- Fetch API (HTTP requests)
