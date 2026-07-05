# CareerHub

> One Platform to Discover, Track, and Manage Internship & Job Opportunities

![Version](https://img.shields.io/badge/version-1.0.0-blue)
![Status](https://img.shields.io/badge/status-In%20Development-orange)
![License](https://img.shields.io/badge/license-MIT-green)

---

# Overview

CareerHub is a full-stack web application that aggregates internship and job opportunities from multiple trusted sources into a centralized platform. Instead of manually visiting numerous company career pages and internship portals, users can search, filter, bookmark, and track opportunities through a single interface.

Unlike traditional job portals that rely heavily on manual postings, CareerHub continuously collects publicly available job information from supported sources through scheduled synchronization processes, normalizes the data into a common format, removes duplicates, and presents a clean, searchable catalog.

The platform also provides application tracking, deadline reminders, company profiles, hiring trends, and personalized notification subscriptions.

---

# Objectives

CareerHub aims to solve several common problems faced by students and job seekers:

- Searching multiple websites for opportunities
- Missing application deadlines
- Duplicate job listings
- Poor organization of applications
- Lack of centralized company information
- Difficulty tracking hiring updates

---

# Key Features

## Job Aggregation

Collect opportunities from multiple supported sources.

- Company career portals
- Startup career pages
- University career portals
- Government internship portals
- Public APIs where available

---

## Advanced Search

Search using:

- Job Title
- Company
- Skills
- Location
- Experience
- Employment Type
- Remote Availability
- Posting Date

---

## Smart Filtering

Users can filter jobs by

- Internship
- Full-Time
- Part-Time
- Remote
- Hybrid
- Salary
- Freshers
- Company

---

## Job Bookmarking

Save interesting jobs into custom collections.

Example:

Dream Companies

Backend Roles

Remote Jobs

Summer Internships

---

## Application Tracking

Track the progress of applications.

Wishlist

↓

Applied

↓

Assessment

↓

Interview

↓

Offer

↓

Rejected

---

## Deadline Monitoring

Track

- Application deadlines
- Assessment dates
- Interview schedules

---

## Company Profiles

Each company includes

- Overview
- Career page
- Open positions
- Hiring history
- Required skills

---

## Job Change Tracking

Detect changes including

- Closed positions
- Deadline updates
- Salary modifications
- Requirement changes

---

## Personalized Alerts

Subscribe to notifications based on filters.

Example

Java Internship

Remote

Bangalore

Posted Today

---

# Project Scope

CareerHub is **not** intended to replace existing recruitment platforms.

Instead, it functions as a centralized discovery and tracking platform that helps users efficiently organize opportunities collected from supported public sources and APIs.

---

# Technology Stack

| Layer | Technology |
|---------|------------|
| Frontend | React + TypeScript |
| Backend | Spring Boot |
| Database | PostgreSQL |
| ORM | Spring Data JPA |
| Scraping | Playwright + Jsoup |
| Authentication | JWT |
| Scheduler | Spring Scheduler |
| Cache | Redis (optional) |
| Reverse Proxy | Nginx |
| Containerization | Docker |
| CI/CD | GitHub Actions |
| Monitoring | Prometheus + Grafana |

---

# High-Level Architecture

```
                React Frontend
                      │
             REST API (Spring Boot)
                      │
      ┌───────────────┼────────────────┐
      │               │                │
 Authentication   Job Service   Notification Service
      │               │                │
      └───────────────┼────────────────┘
                      │
               PostgreSQL Database
                      │
      ┌───────────────┼────────────────┐
      │               │                │
 Scheduler      Scraper Engine    Change Detector
```

---

# Documentation

The project documentation is organized into multiple engineering documents.

| File | Description |
|------|-------------|
| 01-Introduction.md | Project Introduction |
| 02-Product-Requirements.md | Product Requirements Document |
| 03-Software-Requirements-Specification.md | Software Requirements |
| 04-System-Architecture.md | High-Level System Design |
| 05-Tech-Stack.md | Technology Decisions |
| 06-Database-Design.md | Database Engineering |
| 07-Authentication.md | Authentication Design |
| 08-Authorization.md | Authorization Model |
| 09-API-Specification.md | REST API Documentation |
| 10-Web-Scraping-Engine.md | Scraping Architecture |
| ... | Remaining Documents |

---

# Development Status

Current Phase

Planning & Architecture

Upcoming

- Product Requirements
- System Architecture
- Database Design
- API Design
- Scraper Engine
- Frontend Development
- Backend Development
- DevOps
- Deployment

---

# License

This project is released under the MIT License.

---

# Author

Designed and developed as a complete software engineering portfolio project demonstrating:

- Full Stack Development
- Backend Engineering
- Distributed Web Scraping
- Database Engineering
- DevOps
- Cloud Deployment
- System Design