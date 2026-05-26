# ABPulse — Deployment Guide

Complete step-by-step guide to deploy ABPulse on **MongoDB Atlas** (database), **Render** (backend), and **Netlify** (frontend).

---

## Step 1: MongoDB Atlas (Free Tier Database)

1. Go to [https://www.mongodb.com/atlas](https://www.mongodb.com/atlas) and create a free account
2. Click **"Build a Cluster"** → Select **M0 Free Tier**
3. Choose a cloud provider and region (AWS us-east-1 recommended)
4. Click **"Create Cluster"** (takes 1-3 minutes)

### Configure Access:

5. Go to **Database Access** → **Add New Database User**
   - Username: `abpulse`
   - Password: Choose a strong password (save this!)
   - Role: **Atlas Admin**
   - Click **Add User**

6. Go to **Network Access** → **Add IP Address**
   - Click **"Allow Access from Anywhere"** (0.0.0.0/0)
   - This is needed for Render to connect
   - Click **Confirm**

7. Go to **Database** → Click **"Connect"** on your cluster
   - Select **"Connect your application"**
   - Driver: **Java**, Version: **4.3 or later**
   - Copy the connection string. It looks like:
     ```
     mongodb+srv://abpulse:<password>@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority
     ```
   - Replace `<password>` with your actual password
   - Add database name: `mongodb+srv://abpulse:<password>@cluster0.xxxxx.mongodb.net/abpulse?retryWrites=true&w=majority`

---

## Step 2: Push Code to GitHub

1. Create **two GitHub repositories**:
   - `abpulse-backend` — for the Spring Boot backend
   - `abpulse-frontend` — for the static frontend

2. Push the **backend** folder:
   ```bash
   cd backend
   git init
   git add .
   git commit -m "Initial commit: ABPulse Spring Boot backend"
   git branch -M main
   git remote add origin https://github.com/Doomstriker777/abpulse-backend.git
   git push -u origin main
   ```

3. Push the **frontend** folder:
   ```bash
   cd frontend
   git init
   git add .
   git commit -m "Initial commit: ABPulse frontend dashboard"
   git branch -M main
   git remote add origin https://github.com/Doomstriker777/abpulse-frontend.git
   git push -u origin main
   ```

> **Alternative**: You can also keep both in one repo and configure Render/Netlify to use subdirectories.

---

## Step 3: Deploy Backend on Render

1. Go to [https://render.com](https://render.com) and sign up (free tier available)

2. Click **"New +"** → **"Web Service"**

3. Connect your **GitHub account** and select the `abpulse-backend` repository

4. Configure the service:
   | Setting | Value |
   |---------|-------|
   | **Name** | `abpulse-api` |
   | **Region** | Oregon (US West) or closest |
   | **Branch** | `main` |
   | **Runtime** | `Docker` |
   | **Instance Type** | Free |

5. Add **Environment Variables**:
   - `MONGODB_URI` = Your MongoDB Atlas connection string from Step 1
   - `PORT` = `8080`

6. Click **"Create Web Service"**

7. Wait for the build to complete (first build takes 5-10 minutes)

8. Your API will be available at: `https://abpulse-api.onrender.com`
   - Test it: `https://abpulse-api.onrender.com/api/v1/dashboard/overview`

> **Note**: Free tier on Render sleeps after 15 minutes of inactivity. First request after sleep takes ~30 seconds.

---

## Step 4: Deploy Frontend on Netlify

1. Go to [https://www.netlify.com](https://www.netlify.com) and sign up

2. Click **"Add new site"** → **"Import an existing project"**

3. Connect **GitHub** and select the `abpulse-frontend` repository

4. Configure build settings:
   | Setting | Value |
   |---------|-------|
   | **Branch** | `main` |
   | **Build command** | *(leave empty — it's a static site)* |
   | **Publish directory** | `.` |

5. Click **"Deploy site"**

6. Your frontend will be at: `https://random-name.netlify.app`
   - You can change the name in **Site settings** → **Change site name**

---

## Step 5: Connect Frontend to Backend

After both are deployed, you need to tell the frontend where the backend is:

### Option A: Edit `api.js` directly

Open `frontend/js/utils/api.js` and change the BASE_URL:

```javascript
const BASE_URL = window.ABPULSE_API_URL || 'https://abpulse-api.onrender.com/api/v1';
```

Commit and push — Netlify will auto-deploy.

### Option B: Use Netlify Environment Variables

1. In Netlify dashboard → **Site settings** → **Environment variables**
2. Add: `ABPULSE_API_URL` = `https://abpulse-api.onrender.com/api/v1`

Then add this script tag to `index.html` before other scripts:
```html
<script>window.ABPULSE_API_URL = 'https://abpulse-api.onrender.com/api/v1';</script>
```

### Option C: Netlify Proxy (Recommended — avoids CORS issues)

Create/update the `_redirects` file in the frontend root:
```
/api/*  https://abpulse-api.onrender.com/api/:splat  200
/*      /index.html   200
```

Then change `api.js` BASE_URL to:
```javascript
const BASE_URL = window.ABPULSE_API_URL || '/api/v1';
```

This proxies all `/api/*` requests through Netlify to your Render backend.

---

## Step 6: Verify Deployment

1. Open your Netlify URL in a browser
2. The dashboard should load with seeded demo data
3. Test each page: Dashboard, Services, Incidents, Alerts, Teams, Analytics
4. Try creating a new service or incident to verify CRUD operations

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Backend build fails | Check `pom.xml` is valid, ensure Java 17 is used |
| MongoDB connection fails | Verify the connection string, check Network Access allows 0.0.0.0/0 |
| CORS errors in browser | Use Netlify proxy (Option C above) or verify CORS config |
| Frontend shows loading forever | Check browser console for API errors, verify BASE_URL |
| Render free tier is slow | First request after sleep takes ~30s, this is normal |
| Charts not loading | Ensure Chart.js CDN is accessible, check console for errors |

---

## Architecture Summary

```
User Browser
    ↓
[Netlify CDN] — serves static HTML/CSS/JS
    ↓ (API requests)
[Render Web Service] — Spring Boot 3.2 + Java 17
    ↓ (MongoDB driver)
[MongoDB Atlas] — M0 Free Cluster
```
