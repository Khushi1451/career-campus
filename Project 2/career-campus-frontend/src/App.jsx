import React, { useState } from 'react';
import './App.css';

function App() {
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [currentUser, setCurrentUser] = useState(null);
  const [tasks, setTasks] = useState([]);
  const [showLogin, setShowLogin] = useState(true);
  const [roadmaps, setRoadmaps] = useState([]);
  const [userStats, setUserStats] = useState(null);
  const [userBadges, setUserBadges] = useState([]);
  const [leaderboard, setLeaderboard] = useState([]);
  const [activeTab, setActiveTab] = useState('tasks');

  // Form states
  const [loginForm, setLoginForm] = useState({ email: '', password: '' });
  const [registerForm, setRegisterForm] = useState({ name: '', email: '', password: '', year: '', skillLevel: '', goal: '' });
  const [taskForm, setTaskForm] = useState({ subject: '', description: '', category: 'Custom', points: 10 });

  const API_BASE = 'http://localhost:8080/api';

// Password must be at least 8 characters, contain 1 number and 1 special character
const validatePassword = (password) => {
  const regex = /^(?=.*[0-9])(?=.*[!@#$%^&*])[A-Za-z\d!@#$%^&*]{8,}$/;
  return regex.test(password);
};

  // Login function
  const handleLogin = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch(`${API_BASE}/users/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(loginForm)
      });

      if (response.ok) {
        const user = await response.json();
        setCurrentUser(user);
        setIsLoggedIn(true);
        fetchTasks(user.id);
        fetchUserStats(user.id);
        fetchUserBadges(user.id);
        fetchLeaderboard();
        if (user.skillLevel && user.goal) {
          fetchRoadmaps(user.skillLevel, user.goal);
          // Generate roadmap tasks if they don't exist (silently)
          if (user.skillLevel && user.goal) {
            generateRoadmapTasks(false);
          }
        }
      } else {
        alert('Login failed. Please check your credentials.');
      }
    } catch (error) {
      console.error('Login error:', error);
      alert('Login failed. Please try again.');
    }
  };

  // Register function
 const handleRegister = async (e) => {
   e.preventDefault();

   if (!validatePassword(registerForm.password)) {
     alert("Password must be at least 8 characters long, include one number and one special character.");
     return;
   }

   try {
     const response = await fetch(`${API_BASE}/users/register`, {
       method: 'POST',
       headers: { 'Content-Type': 'application/json' },
       body: JSON.stringify(registerForm)
     });

     if (response.ok) {
       const user = await response.json();
       setCurrentUser(user);
       setIsLoggedIn(true);
       setShowLogin(true);
       fetchTasks(user.id);
       fetchUserStats(user.id);
       fetchUserBadges(user.id);
       fetchLeaderboard();
       if (user.skillLevel && user.goal) {
         fetchRoadmaps(user.skillLevel, user.goal);
         generateRoadmapTasks(false);
       }
     } else {
       const error = await response.text();
       alert(`Registration failed: ${error}`);
     }
   } catch (error) {
     console.error('Registration error:', error);
     alert('Registration failed. Please try again.');
   }
 };


  // Fetch tasks for current user
  const fetchTasks = async (userId) => {
    try {
      const response = await fetch(`${API_BASE}/tasks/user/${userId}`);
      if (response.ok) {
        const userTasks = await response.json();
        setTasks(userTasks);
      }
    } catch (error) {
      console.error('Error fetching tasks:', error);
    }
  };

  // Fetch roadmaps for current user
  const fetchRoadmaps = async (skillLevel, goal) => {
    try {
      const response = await fetch(`${API_BASE}/roadmaps?skillLevel=${skillLevel}&goal=${goal}`);
      if (response.ok) {
        const userRoadmaps = await response.json();
        setRoadmaps(userRoadmaps);
      }
    } catch (error) {
      console.error('Error fetching roadmaps:', error);
    }
  };

  // Fetch user statistics
  const fetchUserStats = async (userId) => {
    try {
      const response = await fetch(`${API_BASE}/roadmaps/user/${userId}/stats`);
      if (response.ok) {
        const stats = await response.json();
        setUserStats(stats);
      }
    } catch (error) {
      console.error('Error fetching user stats:', error);
    }
  };

  // Fetch user badges
  const fetchUserBadges = async (userId) => {
    try {
      const response = await fetch(`${API_BASE}/gamification/user/${userId}/badges`);
      if (response.ok) {
        const badges = await response.json();
        setUserBadges(badges);
      }
    } catch (error) {
      console.error('Error fetching user badges:', error);
    }
  };

  // Fetch updated user data (points, streak, etc.)
  const fetchUserData = async (userId) => {
    try {
      const response = await fetch(`${API_BASE}/users/${userId}`);
      if (response.ok) {
        const userData = await response.json();
        setCurrentUser(userData);
      }
    } catch (error) {
      console.error('Error fetching user data:', error);
    }
  };

  // Fetch leaderboard
  const fetchLeaderboard = async () => {
    try {
      const response = await fetch(`${API_BASE}/gamification/leaderboard?limit=10`);
      if (response.ok) {
        const topUsers = await response.json();
        setLeaderboard(topUsers);
      }
    } catch (error) {
      console.error('Error fetching leaderboard:', error);
    }
  };

  // Generate roadmap tasks (with user feedback)
  const generateRoadmapTasks = async (showFeedback = true) => {
    try {
      const response = await fetch(`${API_BASE}/roadmaps/user/${currentUser.id}/regenerate`, {
        method: 'POST'
      });
      if (response.ok) {
        const newTasks = await response.json();
        setTasks(newTasks);
        if (showFeedback) {
          alert(`Successfully generated ${newTasks.length} roadmap tasks! Check the Tasks tab to see them.`);
        }
      } else {
        // Only show error if the response is not ok and user feedback is enabled
        console.error('Failed to generate roadmap tasks:', response.status);
        if (showFeedback) {
          alert('Failed to generate roadmap tasks. Please try again.');
        }
      }
    } catch (error) {
      console.error('Error generating roadmap tasks:', error);
      if (showFeedback) {
        alert('Failed to generate roadmap tasks. Please try again.');
      }
    }
  };

  // Add new task
  const handleAddTask = async (e) => {
    e.preventDefault();
    if (!taskForm.subject.trim()) return;

    try {
      const response = await fetch(`${API_BASE}/tasks/${currentUser.id}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(taskForm)
      });

      if (response.ok) {
        const newTask = await response.json();
        setTasks([...tasks, newTask]);
        setTaskForm({ subject: '', description: '', category: 'Custom', points: 10 });
      }
    } catch (error) {
      console.error('Error adding task:', error);
    }
  };

  // Mark task as done
  const markTaskDone = async (taskId) => {
    try {
      const response = await fetch(`${API_BASE}/tasks/${taskId}/done`, {
        method: 'PUT'
      });

      if (response.ok) {
        setTasks(tasks.map(task =>
          task.id === taskId ? { ...task, status: 'DONE' } : task
        ));

        // Refresh user stats and badges to show updated progress
        if (currentUser) {
          fetchUserStats(currentUser.id);
          fetchUserBadges(currentUser.id);
          // Also refresh the current user data to get updated points and streak
          fetchUserData(currentUser.id);
          // Refresh leaderboard to show updated rankings
          fetchLeaderboard();
        }
      }
    } catch (error) {
      console.error('Error marking task done:', error);
    }
  };

  // Mark task as missed
  const markTaskMissed = async (taskId) => {
    try {
      const response = await fetch(`${API_BASE}/tasks/${taskId}/missed`, {
        method: 'PUT'
      });

      if (response.ok) {
        setTasks(tasks.map(task =>
          task.id === taskId ? { ...task, status: 'MISSED' } : task
        ));

        // Refresh user stats and badges to show updated progress
        if (currentUser) {
          fetchUserStats(currentUser.id);
          fetchUserBadges(currentUser.id);
          // Also refresh the current user data to get updated points and streak
          fetchUserData(currentUser.id);
          // Refresh leaderboard to show updated rankings
          fetchLeaderboard();
        }
      }
    } catch (error) {
      console.error('Error marking task missed:', error);
    }
  };

  // Logout
  const handleLogout = () => {
    setIsLoggedIn(false);
    setCurrentUser(null);
    setTasks([]);
    setLoginForm({ email: '', password: '' });
    setRegisterForm({ name: '', email: '', password: '', year: '', skillLevel: '', goal: '' });
    setTaskForm({ subject: '', description: '', category: 'Custom', points: 10 });
  };

  // Filter tasks by status
  const getTasksByStatus = (status) => {
    return tasks.filter(task => task.status === status);
  };

  const pendingTasks = getTasksByStatus('PENDING');
  const doneTasks = getTasksByStatus('DONE');
  const missedTasks = getTasksByStatus('MISSED');

  if (!isLoggedIn) {
    return (
      <div className="app">
        <div className="auth-container">
          <h1>Task Manager</h1>

          <div className="auth-tabs">
            <button
              className={showLogin ? 'active' : ''}
              onClick={() => setShowLogin(true)}
            >
              Login
            </button>
            <button
              className={!showLogin ? 'active' : ''}
              onClick={() => setShowLogin(false)}
            >
              Register
            </button>
          </div>

          {showLogin ? (
            <form onSubmit={handleLogin} className="auth-form">
              <input
                type="email"
                placeholder="Email"
                value={loginForm.email}
                onChange={(e) => setLoginForm({...loginForm, email: e.target.value})}
                required
              />
              <input
                type="password"
                placeholder="Password"
                value={loginForm.password}
                onChange={(e) => setLoginForm({...loginForm, password: e.target.value})}
                required
              />
              <button type="submit">Login</button>
            </form>
          ) : (
            <form onSubmit={handleRegister} className="auth-form">
              <input
                type="text"
                placeholder="Name"
                value={registerForm.name}
                onChange={(e) => setRegisterForm({...registerForm, name: e.target.value})}
                required
              />
              <input
                type="email"
                placeholder="Email"
                value={registerForm.email}
                onChange={(e) => setRegisterForm({...registerForm, email: e.target.value})}
                required
              />
              <input
                type="password"
                placeholder="Password"
                value={registerForm.password}
                onChange={(e) => setRegisterForm({...registerForm, password: e.target.value})}
                required
              />
              <select
                value={registerForm.year}
                onChange={(e) => setRegisterForm({...registerForm, year: e.target.value})}
                required
              >
                <option value="">Select Year</option>
                <option value="1">1st Year</option>
                <option value="2">2nd Year</option>
                <option value="3">3rd Year</option>
                <option value="4">4th Year</option>
              </select>
              <select
                value={registerForm.skillLevel}
                onChange={(e) => setRegisterForm({...registerForm, skillLevel: e.target.value})}
                required
              >
                <option value="">Select Skill Level</option>
                <option value="beginner">Beginner</option>
                <option value="medium">Medium</option>
              </select>
              <select
                value={registerForm.goal}
                onChange={(e) => setRegisterForm({...registerForm, goal: e.target.value})}
                required
              >
                <option value="">Select Goal</option>
                <option value="internship">Internship</option>
                <option value="placement">Placement</option>
              </select>
              <button type="submit">Register</button>
            </form>
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="app">
      <header className="header">
        <h1>Task Manager</h1>
        <div className="user-info">
          <span>Welcome, {currentUser?.name}!</span>
          <button onClick={handleLogout} className="logout-btn">Logout</button>
        </div>
      </header>

      <main className="main-content">
        {/* Navigation Tabs */}
        <div className="nav-tabs">
          <button
            className={activeTab === 'tasks' ? 'active' : ''}
            onClick={() => setActiveTab('tasks')}
          >
            Tasks
          </button>
          <button
            className={activeTab === 'roadmap' ? 'active' : ''}
            onClick={() => setActiveTab('roadmap')}
          >
            Roadmap
          </button>
          <button
            className={activeTab === 'progress' ? 'active' : ''}
            onClick={() => setActiveTab('progress')}
          >
            Progress
          </button>
          <button
            className={activeTab === 'leaderboard' ? 'active' : ''}
            onClick={() => setActiveTab('leaderboard')}
          >
            Leaderboard
          </button>
        </div>

        {/* Tasks Tab */}
        {activeTab === 'tasks' && (
          <>
            {/* Add Task Form */}
            <div className="add-task-section">
              <h2>Add New Task</h2>
                          <form onSubmit={handleAddTask} className="task-form">
              <input
                type="text"
                placeholder="Task subject"
                value={taskForm.subject}
                onChange={(e) => setTaskForm({...taskForm, subject: e.target.value})}
                required
              />
              <textarea
                placeholder="Task description (optional)"
                value={taskForm.description}
                onChange={(e) => setTaskForm({...taskForm, description: e.target.value})}
              />
              <select
                value={taskForm.category}
                onChange={(e) => setTaskForm({...taskForm, category: e.target.value})}
                required
              >
                <option value="Custom">Custom</option>
                <option value="DSA">DSA</option>
                <option value="Projects">Projects</option>
                <option value="Resume">Resume</option>
                <option value="Interview Prep">Interview Prep</option>
              </select>
              <input
                type="number"
                placeholder="Points (default: 10)"
                value={taskForm.points}
                onChange={(e) => setTaskForm({...taskForm, points: parseInt(e.target.value) || 10})}
                min="1"
                max="100"
              />
              <button type="submit">Add Task</button>
            </form>
            </div>

            {/* Task Lists */}
            <div className="task-lists">
              {/* Pending Tasks */}
              <div className="task-column">
                <h3>Pending ({pendingTasks.length})</h3>
                <div className="task-list">
                  {pendingTasks.map(task => (
                                    <div key={task.id} className="task-card pending">
                  <h4>{task.subject}</h4>
                  {task.description && <p>{task.description}</p>}
                  <div className="task-meta">
                    {task.category && <span className="category-badge">{task.category}</span>}
                    {task.points && <span className="points-badge">+{task.points} pts</span>}
                    {task.resourceLink && (
                      <a href={task.resourceLink} target="_blank" rel="noopener noreferrer" className="resource-link">
                        📚 Resource
                      </a>
                    )}
                  </div>
                  <div className="task-actions">
                    <button onClick={() => markTaskDone(task.id)} className="btn-done">
                      ✓ Done
                    </button>
                    <button onClick={() => markTaskMissed(task.id)} className="btn-missed">
                      ✗ Missed
                    </button>
                  </div>
                </div>
                  ))}
                </div>
              </div>

              {/* Done Tasks */}
              <div className="task-column">
                <h3>Done ({doneTasks.length})</h3>
                <div className="task-list">
                  {doneTasks.map(task => (
                                    <div key={task.id} className="task-card done">
                  <h4>{task.subject}</h4>
                  {task.description && <p>{task.description}</p>}
                  <div className="task-meta">
                    {task.category && <span className="category-badge">{task.category}</span>}
                    {task.points && <span className="points-badge">+{task.points} pts</span>}
                  </div>
                  <span className="status-badge">✓ Completed</span>
                </div>
                  ))}
                </div>
              </div>

              {/* Missed Tasks */}
              <div className="task-column">
                <h3>Missed ({missedTasks.length})</h3>
                <div className="task-list">
                  {missedTasks.map(task => (
                                    <div key={task.id} className="task-card missed">
                  <h4>{task.subject}</h4>
                  {task.description && <p>{task.description}</p>}
                  <div className="task-meta">
                    {task.category && <span className="category-badge">{task.category}</span>}
                    {task.points && <span className="points-badge">+{task.points} pts</span>}
                  </div>
                  <span className="status-badge">✗ Missed</span>
                </div>
                  ))}
                </div>
              </div>
            </div>
          </>
        )}

        {/* Roadmap Tab */}
        {activeTab === 'roadmap' && (
          <div className="roadmap-section">
            <h2>Your Career Roadmap</h2>
            <div className="roadmap-info">
              <p><strong>Skill Level:</strong> {currentUser?.skillLevel || 'Not set'}</p>
              <p><strong>Goal:</strong> {currentUser?.goal || 'Not set'}</p>
              <p><strong>Year:</strong> {currentUser?.year || 'Not set'}</p>
            </div>

            <div className="roadmap-actions">
              <button
                onClick={() => generateRoadmapTasks(true)}
                className="generate-tasks-btn"
                disabled={!currentUser?.skillLevel || !currentUser?.goal}
              >
                {tasks.length > 0 ? 'Regenerate Roadmap Tasks' : 'Generate Roadmap Tasks'}
              </button>
              {tasks.length > 0 && (
                <p className="tasks-info">
                  ✓ {tasks.length} roadmap tasks have been generated and are available in the Tasks tab
                </p>
              )}
            </div>

            <div className="roadmap-categories">
              {roadmaps.map(roadmap => (
                <div key={roadmap.id} className="roadmap-card">
                  <h3>{roadmap.title}</h3>
                  <p>{roadmap.description}</p>
                  <div className="roadmap-meta">
                    <span className="category-badge">{roadmap.category}</span>
                    <span className="duration-badge">{roadmap.estimatedDuration} days</span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Progress Tab */}
        {activeTab === 'progress' && (
          <div className="progress-section">
            <h2>Your Progress</h2>

            {/* Statistics */}
            {userStats && (
              <div className="stats-grid">
                <div className="stat-card">
                  <h3>Total Points</h3>
                  <p className="stat-value">{userStats.totalPoints || 0}</p>
                </div>
                <div className="stat-card">
                  <h3>Tasks Completed</h3>
                  <p className="stat-value">{userStats.completedTasks || 0}</p>
                </div>
                <div className="stat-card">
                  <h3>Completion Rate</h3>
                  <p className="stat-value">{Math.round(userStats.completionRate || 0)}%</p>
                </div>
                <div className="stat-card">
                  <h3>Current Streak</h3>
                  <p className="stat-value">{currentUser?.streak || 0} days</p>
                </div>
              </div>
            )}

            {/* Badges */}
            <div className="badges-section">
              <h3>Your Badges</h3>
              <div className="badges-grid">
                {userBadges.map(userBadge => (
                  <div key={userBadge.id} className="badge-card">
                    <span className="badge-icon">{userBadge.badge.iconUrl}</span>
                    <h4>{userBadge.badge.name}</h4>
                    <p>{userBadge.badge.description}</p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        {/* Leaderboard Tab */}
        {activeTab === 'leaderboard' && (
          <div className="leaderboard-section">
            <h2>Leaderboard</h2>
            <div className="leaderboard-list">
              {leaderboard.map((user, index) => (
                <div key={user.id} className="leaderboard-item">
                  <span className="rank">#{index + 1}</span>
                  <span className="name">{user.name}</span>
                  <span className="points">{user.totalPoints || 0} pts</span>
                  <span className="streak">{user.streak || 0} 🔥</span>
                </div>
              ))}
            </div>
          </div>
        )}
      </main>
    </div>
  );
}

export default App;
