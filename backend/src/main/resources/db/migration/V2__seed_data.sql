-- ============================================================
-- CareerHub — V2: Seed Data
-- ============================================================
-- SYSTEM DESIGN NOTE:
-- Seed data lets us test the frontend immediately without
-- waiting for scrapers to run. These are realistic entries
-- that demonstrate the full range of job types, salaries, 
-- and company profiles.
-- ============================================================

-- ---- Companies ----
INSERT INTO companies (name, website, career_page_url, logo_url, description, location, industry, company_size) VALUES
('Google', 'https://google.com', 'https://careers.google.com', NULL, 'A multinational technology company specializing in Internet-related services and products.', 'Bangalore, India', 'Technology', '10000+'),
('Microsoft', 'https://microsoft.com', 'https://careers.microsoft.com', NULL, 'A multinational technology corporation producing computer software, consumer electronics, and personal computers.', 'Hyderabad, India', 'Technology', '10000+'),
('Amazon', 'https://amazon.com', 'https://www.amazon.jobs', NULL, 'A multinational technology company focusing on e-commerce, cloud computing, and artificial intelligence.', 'Bangalore, India', 'Technology', '10000+'),
('Flipkart', 'https://flipkart.com', 'https://www.flipkartcareers.com', NULL, 'An Indian e-commerce company headquartered in Bangalore.', 'Bangalore, India', 'E-commerce', '5000+'),
('Razorpay', 'https://razorpay.com', 'https://razorpay.com/careers', NULL, 'An Indian fintech company that provides payment solutions to businesses.', 'Bangalore, India', 'Fintech', '1000-5000'),
('Infosys', 'https://infosys.com', 'https://www.infosys.com/careers', NULL, 'A global leader in next-generation digital services and consulting.', 'Bangalore, India', 'IT Services', '10000+'),
('Zomato', 'https://zomato.com', 'https://www.zomato.com/careers', NULL, 'An Indian multinational restaurant aggregator and food delivery company.', 'Gurugram, India', 'Food Tech', '5000+'),
('PhonePe', 'https://phonepe.com', 'https://www.phonepe.com/careers', NULL, 'An Indian digital payments and financial services company.', 'Bangalore, India', 'Fintech', '1000-5000'),
('Swiggy', 'https://swiggy.com', 'https://careers.swiggy.com', NULL, 'An Indian online food ordering and delivery platform.', 'Bangalore, India', 'Food Tech', '5000+'),
('TCS', 'https://tcs.com', 'https://www.tcs.com/careers', NULL, 'An Indian multinational information technology services and consulting company.', 'Mumbai, India', 'IT Services', '10000+');

-- ---- Jobs ----
-- We need to compute fingerprint hashes for each job.
-- Using md5 as a substitute for SHA-256 in seed data (simpler syntax).

INSERT INTO jobs (title, company_id, description, requirements, location, employment_type, work_mode, experience_min, experience_max, salary_min, salary_max, salary_currency, skills, source_url, source_job_id, status, fingerprint_hash, posted_at, deadline) VALUES
('Software Engineer Intern', 1, 'Join Google''s engineering team for a summer internship. Work on large-scale distributed systems, search infrastructure, and machine learning platforms.', 'Currently pursuing B.Tech/M.Tech in CS or related field. Strong coding skills in Java, Python, or C++.', 'Bangalore, India', 'INTERNSHIP', 'HYBRID', 0, 0, 40000, 80000, 'INR', ARRAY['Java', 'Python', 'Data Structures', 'Algorithms'], 'https://careers.google.com/jobs/1', 'GOOG-001', 'ACTIVE', md5('software engineer intern|1|bangalore, india'), NOW() - INTERVAL '2 days', NOW() + INTERVAL '30 days'),

('Backend Developer', 2, 'Build scalable microservices for Microsoft Azure cloud platform. Work with distributed systems, APIs, and database technologies.', '1-3 years experience in backend development. Proficiency in Java or C#. Experience with REST APIs and SQL databases.', 'Hyderabad, India', 'FULL_TIME', 'HYBRID', 1, 3, 1200000, 2000000, 'INR', ARRAY['Java', 'C#', 'Spring Boot', 'Azure', 'Microservices'], 'https://careers.microsoft.com/jobs/2', 'MSFT-001', 'ACTIVE', md5('backend developer|2|hyderabad, india'), NOW() - INTERVAL '1 day', NOW() + INTERVAL '45 days'),

('Data Science Intern', 3, 'Work with Amazon''s data science team on recommendation systems, demand forecasting, and customer analytics.', 'Pursuing M.Tech/MS in Data Science, Statistics, or CS. Knowledge of Python, SQL, and machine learning fundamentals.', 'Bangalore, India', 'INTERNSHIP', 'ONSITE', 0, 0, 50000, 100000, 'INR', ARRAY['Python', 'SQL', 'Machine Learning', 'Pandas', 'Statistics'], 'https://amazon.jobs/jobs/3', 'AMZN-001', 'ACTIVE', md5('data science intern|3|bangalore, india'), NOW() - INTERVAL '3 days', NOW() + INTERVAL '21 days'),

('Frontend Developer', 4, 'Build responsive web applications for Flipkart''s e-commerce platform. Work on checkout flows, product pages, and search UI.', '0-2 years experience. Proficiency in React, TypeScript, and CSS.', 'Bangalore, India', 'FULL_TIME', 'HYBRID', 0, 2, 800000, 1500000, 'INR', ARRAY['React', 'TypeScript', 'JavaScript', 'CSS', 'Next.js'], 'https://flipkartcareers.com/jobs/4', 'FK-001', 'ACTIVE', md5('frontend developer|4|bangalore, india'), NOW() - INTERVAL '5 days', NOW() + INTERVAL '25 days'),

('Payment Gateway Engineer', 5, 'Design and implement payment processing systems. Work on high-throughput transaction processing, fraud detection, and compliance.', '2-4 years experience in backend development. Experience with payment systems or fintech is a plus.', 'Bangalore, India', 'FULL_TIME', 'ONSITE', 2, 4, 1500000, 2500000, 'INR', ARRAY['Java', 'Spring Boot', 'PostgreSQL', 'Redis', 'Kafka'], 'https://razorpay.com/careers/5', 'RP-001', 'ACTIVE', md5('payment gateway engineer|5|bangalore, india'), NOW() - INTERVAL '1 day', NOW() + INTERVAL '40 days'),

('Associate Software Engineer', 6, 'Join Infosys as an entry-level engineer. Training provided. Work on enterprise software solutions for global clients.', 'B.Tech/B.E. in CS, IT, or ECE. CGPA 7.0 or above. Good communication skills.', 'Pune, India', 'FULL_TIME', 'ONSITE', 0, 1, 450000, 600000, 'INR', ARRAY['Java', 'SQL', 'Agile', 'Communication'], 'https://infosys.com/careers/6', 'INFY-001', 'ACTIVE', md5('associate software engineer|6|pune, india'), NOW() - INTERVAL '7 days', NOW() + INTERVAL '14 days'),

('Full Stack Developer', 7, 'Build features for Zomato''s restaurant discovery and food ordering platform. Work across the stack from database to UI.', '1-3 years experience. Proficiency in React, Node.js or Python, and PostgreSQL.', 'Gurugram, India', 'FULL_TIME', 'HYBRID', 1, 3, 1000000, 1800000, 'INR', ARRAY['React', 'Node.js', 'Python', 'PostgreSQL', 'MongoDB'], 'https://zomato.com/careers/7', 'ZOM-001', 'ACTIVE', md5('full stack developer|7|gurugram, india'), NOW() - INTERVAL '4 days', NOW() + INTERVAL '35 days'),

('Mobile App Developer Intern', 8, 'Develop features for PhonePe''s mobile payment application. Work with React Native and native Android/iOS.', 'Currently pursuing B.Tech. Knowledge of React Native or Flutter. Understanding of mobile app lifecycle.', 'Bangalore, India', 'INTERNSHIP', 'ONSITE', 0, 0, 35000, 60000, 'INR', ARRAY['React Native', 'Flutter', 'Android', 'iOS', 'JavaScript'], 'https://phonepe.com/careers/8', 'PP-001', 'ACTIVE', md5('mobile app developer intern|8|bangalore, india'), NOW() - INTERVAL '2 days', NOW() + INTERVAL '28 days'),

('DevOps Engineer', 9, 'Build and maintain CI/CD pipelines, container orchestration, and cloud infrastructure for Swiggy''s delivery platform.', '2-5 years experience in DevOps/SRE. Experience with Kubernetes, Docker, AWS/GCP, and Terraform.', 'Bangalore, India', 'FULL_TIME', 'REMOTE', 2, 5, 1400000, 2200000, 'INR', ARRAY['Kubernetes', 'Docker', 'AWS', 'Terraform', 'CI/CD', 'Linux'], 'https://careers.swiggy.com/9', 'SWG-001', 'ACTIVE', md5('devops engineer|9|bangalore, india'), NOW() - INTERVAL '6 days', NOW() + INTERVAL '20 days'),

('Quality Analyst', 10, 'Test enterprise software solutions for TCS clients. Write test plans, execute test cases, and perform regression testing.', '0-2 years experience. Knowledge of manual and automated testing. Familiarity with Selenium or Cypress.', 'Chennai, India', 'FULL_TIME', 'ONSITE', 0, 2, 400000, 650000, 'INR', ARRAY['Selenium', 'Testing', 'SQL', 'JIRA', 'Agile'], 'https://tcs.com/careers/10', 'TCS-001', 'ACTIVE', md5('quality analyst|10|chennai, india'), NOW() - INTERVAL '3 days', NOW() + INTERVAL '30 days'),

('Machine Learning Engineer', 1, 'Work on Google''s ML infrastructure. Build and deploy large-scale machine learning models for search, ads, and cloud products.', '2-4 years experience in ML engineering. Strong Python skills. Experience with TensorFlow or PyTorch.', 'Bangalore, India', 'FULL_TIME', 'HYBRID', 2, 4, 2500000, 4000000, 'INR', ARRAY['Python', 'TensorFlow', 'PyTorch', 'Machine Learning', 'Deep Learning'], 'https://careers.google.com/jobs/11', 'GOOG-002', 'ACTIVE', md5('machine learning engineer|1|bangalore, india'), NOW() - INTERVAL '1 day', NOW() + INTERVAL '60 days'),

('Cloud Solutions Architect', 2, 'Help customers design and implement solutions on Microsoft Azure. Technical leadership role combining engineering and consulting.', '5+ years experience in cloud architecture. Azure or AWS certifications preferred.', 'Remote, India', 'FULL_TIME', 'REMOTE', 5, 8, 3000000, 5000000, 'INR', ARRAY['Azure', 'Cloud Architecture', 'Microservices', 'Docker', 'Kubernetes'], 'https://careers.microsoft.com/jobs/12', 'MSFT-002', 'ACTIVE', md5('cloud solutions architect|2|remote, india'), NOW() - INTERVAL '8 days', NOW() + INTERVAL '50 days'),

('SDE Intern', 3, 'Work on Amazon''s core services team. Build features for AWS, Alexa, or e-commerce platform.', 'Currently pursuing B.Tech/M.Tech in CS. Strong problem-solving skills. Familiarity with any programming language.', 'Hyderabad, India', 'INTERNSHIP', 'ONSITE', 0, 0, 60000, 100000, 'INR', ARRAY['Java', 'Python', 'Data Structures', 'Algorithms', 'System Design'], 'https://amazon.jobs/jobs/13', 'AMZN-002', 'ACTIVE', md5('sde intern|3|hyderabad, india'), NOW() - INTERVAL '2 days', NOW() + INTERVAL '15 days'),

('Product Designer', 5, 'Design intuitive and beautiful interfaces for Razorpay''s payment products. Work closely with engineering and product teams.', '1-3 years experience in product/UI design. Proficiency in Figma. Understanding of design systems.', 'Bangalore, India', 'FULL_TIME', 'HYBRID', 1, 3, 1200000, 2000000, 'INR', ARRAY['Figma', 'UI/UX', 'Design Systems', 'Prototyping', 'User Research'], 'https://razorpay.com/careers/14', 'RP-002', 'ACTIVE', md5('product designer|5|bangalore, india'), NOW() - INTERVAL '4 days', NOW() + INTERVAL '30 days'),

('Backend Developer - Python', 7, 'Build restaurant management and logistics systems using Python and Django. Work on real-time order tracking and delivery optimization.', '2-4 years experience. Strong Python skills. Experience with Django or FastAPI. Knowledge of Redis and RabbitMQ.', 'Gurugram, India', 'FULL_TIME', 'ONSITE', 2, 4, 1200000, 2000000, 'INR', ARRAY['Python', 'Django', 'FastAPI', 'Redis', 'RabbitMQ', 'PostgreSQL'], 'https://zomato.com/careers/15', 'ZOM-002', 'ACTIVE', md5('backend developer - python|7|gurugram, india'), NOW() - INTERVAL '5 days', NOW() + INTERVAL '25 days');

-- ---- Scrape Sources ----
INSERT INTO scrape_sources (name, base_url, scraper_type, schedule_cron, is_active) VALUES
('Indeed India', 'https://www.indeed.co.in', 'IndeedScraper', '0 0 */4 * * ?', true),
('Naukri', 'https://www.naukri.com', 'NaukriScraper', '0 0 */4 * * ?', true),
('Glassdoor India', 'https://www.glassdoor.co.in', 'GlassdoorScraper', '0 0 */6 * * ?', true),
('LinkedIn Jobs', 'https://www.linkedin.com/jobs', 'LinkedInScraper', '0 0 */6 * * ?', true),
('Internshala', 'https://internshala.com', 'InternshalaScraper', '0 0 */3 * * ?', true);
