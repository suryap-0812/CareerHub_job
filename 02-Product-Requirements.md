# 02-Product-Requirements.md

# CareerHub - Product Requirements Document (PRD)

**Project:** CareerHub

**Document Version:** 1.0

**Status:** Draft

**Author:** Product Team

**Related Documents:**

* README.md
* 01-Introduction.md
* 03-Software-Requirements-Specification.md

---

# 1. Introduction

## 1.1 Purpose

This Product Requirements Document (PRD) defines the business objectives, product vision, functional scope, user requirements, and release strategy for CareerHub.

It serves as the foundation for all engineering, UI/UX, database, backend, frontend, testing, and deployment activities.

---

## 1.2 Product Overview

CareerHub is a centralized internship and job aggregation platform that continuously collects publicly available opportunities from multiple trusted sources and presents them in a single searchable application.

Instead of manually browsing numerous career portals, users can search, filter, bookmark, and track opportunities from one dashboard.

CareerHub is **not** a recruitment platform. It redirects users to the original application page while providing organization and tracking features.

---

# 2. Product Vision

To become a reliable and efficient platform where students and fresh graduates can discover and manage internship and job opportunities without repeatedly visiting multiple websites.

---

# 3. Product Mission

CareerHub aims to:

* Aggregate opportunities from multiple sources.
* Eliminate duplicate listings.
* Simplify job discovery.
* Help users organize applications.
* Notify users about newly available opportunities.
* Provide a fast and intuitive experience.

---

# 4. Product Objectives

| ID     | Objective                                  |
| ------ | ------------------------------------------ |
| OBJ-01 | Centralize internship and job listings     |
| OBJ-02 | Reduce manual searching effort             |
| OBJ-03 | Keep listings synchronized automatically   |
| OBJ-04 | Improve opportunity discoverability        |
| OBJ-05 | Track personal applications                |
| OBJ-06 | Notify users of relevant opportunities     |
| OBJ-07 | Build a scalable and maintainable platform |

---

# 5. Target Audience

## Primary Users

* College students
* Final-year students
* Fresh graduates
* Entry-level professionals

### Goals

* Find internships quickly
* Track applications
* Discover new opportunities
* Never miss deadlines

---

## Secondary Users

* Placement coordinators
* Career mentors
* University staff

---

## Administrators

Responsible for:

* Managing scrapers
* Monitoring synchronization
* Managing users
* Managing job sources
* Reviewing platform health

---

# 6. Problem Statement

Current job searching is fragmented.

Users often:

* Visit numerous websites daily.
* Search the same keywords repeatedly.
* Miss application deadlines.
* Encounter duplicate postings.
* Forget where they have already applied.
* Lose track of company hiring updates.

This results in wasted time and poor organization.

---

# 7. Proposed Solution

CareerHub provides a centralized platform that:

1. Collects jobs from supported sources.
2. Normalizes the data.
3. Removes duplicates.
4. Tracks updates.
5. Stores structured information.
6. Provides advanced search.
7. Enables bookmarking.
8. Tracks application progress.
9. Sends notifications for new opportunities.

---

# 8. Product Scope

## In Scope

### Authentication

* Registration
* Login
* Logout
* Password reset

---

### User Management

* Profile
* Preferences
* Notification settings

---

### Job Aggregation

* Scheduled synchronization
* Manual synchronization
* Job normalization
* Duplicate removal

---

### Search

* Keyword search
* Company search
* Location search
* Skill search

---

### Filtering

* Internship
* Full-Time
* Part-Time
* Remote
* Hybrid
* Experience
* Salary
* Posted Date

---

### Bookmarking

* Save jobs
* Remove bookmarks
* Organize saved jobs

---

### Application Tracker

* Wishlist
* Applied
* Assessment
* Interview
* Offer
* Rejected

---

### Company Profiles

* Company overview
* Career page
* Open positions
* Hiring history

---

### Notifications

* New matching jobs
* Deadline reminders
* Job updates

---

### Administration

* User management
* Source management
* Synchronization monitoring
* Logs

---

# 9. Out of Scope

The following features are excluded from Version 1.

* Resume builder
* AI recommendations
* Employer portal
* Resume parser
* Interview preparation
* Resume scoring
* Online assessments
* Video interviews
* Payments

---

# 10. User Personas

## Persona 1

**Name:** Arjun

**Age:** 20

**Role:** Third-Year Computer Science Student

### Goals

* Secure a summer internship.
* Receive notifications for backend roles.
* Keep track of applications.

### Pain Points

* Searches multiple websites daily.
* Misses deadlines.
* Cannot remember applied companies.

---

## Persona 2

**Name:** Meera

**Age:** 22

**Role:** Graduate

### Goals

* Find entry-level software jobs.
* Monitor hiring companies.
* Organize applications.

### Pain Points

* Duplicate listings.
* Unorganized search history.
* Difficult company research.

---

# 11. User Journey

```text
Register
    │
Login
    │
Search Jobs
    │
Apply Filters
    │
View Details
    │
Bookmark Job
    │
Apply on Company Website
    │
Track Application
    │
Receive Notifications
```

---

# 12. Core Features

## 12.1 User Authentication

### Description

Secure authentication for users.

### Priority

Must Have

---

## 12.2 Job Aggregation

### Description

Automatically collect jobs from configured sources.

### Priority

Must Have

---

## 12.3 Search Engine

### Description

Search using keywords and structured filters.

### Priority

Must Have

---

## 12.4 Company Module

### Description

Maintain company information and available positions.

### Priority

Must Have

---

## 12.5 Bookmark System

### Description

Allow users to save opportunities.

### Priority

Must Have

---

## 12.6 Application Tracker

### Description

Track the lifecycle of each application.

### Priority

Must Have

---

## 12.7 Notification System

### Description

Notify users about matching opportunities and deadlines.

### Priority

Must Have

---

## 12.8 Admin Dashboard

### Description

Manage the platform and monitor scraper health.

### Priority

Must Have

---

# 13. Functional Requirements

| ID     | Requirement                | Priority |
| ------ | -------------------------- | -------- |
| FR-001 | User Registration          | Must     |
| FR-002 | User Login                 | Must     |
| FR-003 | JWT Authentication         | Must     |
| FR-004 | Synchronize Job Sources    | Must     |
| FR-005 | Normalize Job Data         | Must     |
| FR-006 | Remove Duplicate Jobs      | Must     |
| FR-007 | Search Jobs                | Must     |
| FR-008 | Filter Jobs                | Must     |
| FR-009 | Bookmark Jobs              | Must     |
| FR-010 | Track Applications         | Must     |
| FR-011 | Manage Company Profiles    | Should   |
| FR-012 | Send Notifications         | Must     |
| FR-013 | View Hiring History        | Should   |
| FR-014 | Admin Dashboard            | Must     |
| FR-015 | Audit Synchronization Logs | Should   |

---

# 14. Non-Functional Requirements

## Performance

* Search response under 500 ms.
* Dashboard load under 2 seconds.
* Pagination for large datasets.

---

## Reliability

* Scraper failures should not stop the platform.
* Failed synchronization jobs should retry automatically.

---

## Scalability

The architecture should support:

* 100+ job sources
* 1 million job records
* 100,000 registered users

---

## Security

* JWT Authentication
* BCrypt password hashing
* HTTPS
* Input validation
* SQL Injection protection
* XSS prevention
* Rate limiting

---

## Availability

Target uptime:

99%

---

## Maintainability

* Modular services
* Layered architecture
* Standardized APIs
* Comprehensive logging

---

# 15. Business Rules

| Rule ID | Rule                                             |
| ------- | ------------------------------------------------ |
| BR-001  | Every job belongs to exactly one company.        |
| BR-002  | One company can publish multiple jobs.           |
| BR-003  | Users cannot bookmark the same job twice.        |
| BR-004  | Closed jobs cannot be bookmarked.                |
| BR-005  | Users manage only their own application records. |
| BR-006  | Every synchronization execution is logged.       |
| BR-007  | Deleted jobs remain archived for auditing.       |

---

# 16. User Stories

### US-001

**As a student**, I want to search internships by technology so that I can quickly find relevant opportunities.

---

### US-002

**As a user**, I want to bookmark interesting jobs so that I can review them later.

---

### US-003

**As a user**, I want to receive notifications for new backend internships.

---

### US-004

**As a user**, I want to track whether I have applied for a company.

---

### US-005

**As an administrator**, I want to monitor scraper status so that I know whether synchronization jobs are running correctly.

---

# 17. MoSCoW Prioritization

## Must Have

* Authentication
* Job Aggregation
* Search
* Filtering
* Bookmarking
* Application Tracking
* Notifications
* Admin Dashboard

---

## Should Have

* Company Profiles
* Hiring History
* Synchronization Reports
* Analytics

---

## Could Have

* Browser Extension
* Mobile Application
* CSV Export
* Calendar Integration

---

## Won't Have (Version 1)

* AI Features
* Resume Builder
* Employer Portal
* Recruiter Dashboard
* Premium Subscription

---

# 18. Release Plan

## MVP

* Authentication
* Job Aggregation
* Search
* Filtering
* Bookmarking
* Application Tracking

---

## Version 1.1

* Notifications
* Company Profiles
* Hiring History

---

## Version 1.2

* Analytics Dashboard
* Improved Administration
* Additional Job Sources

---

# 19. Success Metrics

The product will be considered successful if:

* 20+ supported job sources are integrated.
* Duplicate job rate remains below 2%.
* Search completes in under 500 ms.
* Synchronization completes successfully on schedule.
* Users can manage applications without errors.
* Notifications are delivered reliably.
* Platform uptime remains above 99%.

---

# 20. Risks and Mitigation

| Risk                      | Mitigation                         |
| ------------------------- | ---------------------------------- |
| Website structure changes | Modular scraper design             |
| Rate limiting             | Scheduled scraping with throttling |
| Duplicate data            | Deduplication engine               |
| Large database growth     | Indexing and pagination            |
| Scraper failures          | Retry mechanism and monitoring     |

---

# 21. Dependencies

* Supported public job sources
* PostgreSQL Database
* Scheduler Service
* Notification Service
* Authentication Service
* Internet Connectivity
* Docker Environment

---

# 22. Traceability

Each requirement defined in this document maps directly to:

* Software Requirements Specification (SRS)
* Database Schema
* REST API Design
* UI Components
* Backend Services
* Test Cases

This ensures complete traceability throughout the software development lifecycle.

---

# 23. Next Document

The next document is **03-Software-Requirements-Specification.md**, which converts the product requirements into detailed engineering requirements, including validation rules, interfaces, constraints, acceptance criteria, and implementation references.
