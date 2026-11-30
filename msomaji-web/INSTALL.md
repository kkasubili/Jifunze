# MSOMAJI — PHP 8+ & MySQL Installation Guide

MSOMAJI is a self-hosted educational resource platform built with **PHP 8+ (PDO)**, **MySQL / MariaDB**, **HTML5**, **CSS3**, **Vanilla JavaScript**, and **PWA** support. It requires **zero paid APIs** and works on free shared hosting (InfinityFree, AwardSpace, 000webhost, cPanel) as well as local XAMPP/Laragon/LAMP stacks.

---

## 1. Requirements
- PHP **8.0 or higher** with `pdo_mysql`, `fileinfo`, and `mbstring` extensions enabled (standard on free hosting).
- MySQL **5.7+ / 8.0+** or MariaDB **10.4+**.
- HTTPS enabled (recommended for **PWA installation** in Chrome, Edge, and mobile browsers).

---

## 2. Database Setup
1. Open **phpMyAdmin** in your hosting control panel (or `http://localhost/phpmyadmin`).
2. Create a new MySQL database (for example, `msomaji_db`).
   - *Note for free hosting*: Many free hosts prefix your database name (e.g., `epiz_12345_msomaji`). Create the database via your hosting panel first, then select it in phpMyAdmin before importing.
3. Click **Import**, choose `database.sql`, and click **Go**.
   - If your free host disallows `CREATE DATABASE`, open `database.sql` and remove the `CREATE DATABASE ...` and `USE ...` lines before importing into your pre-created database.

---

## 3. Configure Database Credentials
Edit `config/database.php` with your MySQL host, database name, username, and password:

```php
define('DB_HOST', 'localhost');
define('DB_NAME', 'msomaji_db');
define('DB_USER', 'root');
define('DB_PASS', '');
```

---

## 4. Upload Files & Folder Permissions
1. Upload the entire contents of `msomaji-web/` into your web root (`htdocs/`, `public_html/`, or a subfolder like `public_html/msomaji/`).
2. Ensure `uploads/pdfs/` exists and is writable by PHP (`chmod 755 uploads/pdfs` or `775`).
3. Verify `.htaccess` and `uploads/.htaccess` are uploaded so direct script execution inside `uploads/` is blocked.

---

## 5. First Login & Admin Setup
1. Visit your site URL in a browser and click **Sign In → Create an account** (`register.php`).
2. The **very first user** who registers automatically receives the **Admin** role (`admin`). All subsequent registrations default to Student or Teacher.
3. Once signed in as Admin, open **Admin Dashboard** (`admin/index.php`) to:
   - Upload PDF books, schemes of work, lesson plans, notes, and past papers without writing code.
   - Edit or delete existing resources.
   - Manage users (change roles or activate/suspend accounts).
   - Add, edit, or delete Subject & Class categories under Primary, Secondary, College, and University.
   - View live download statistics.

---

## 6. PWA Installation & Android Sync
- **PWA**: On HTTPS (or `localhost`), users see an **"Install MSOMAJI App"** button in the header/banner to install the web app to Android, iOS, or Desktop home screens.
- **Android Companion Sync**: In the MSOMAJI Android app under **Account → PHP 8+ & MySQL Server Connection**, enter your hosted URL (e.g., `https://yourdomain.com`) to verify live API connectivity via `api/resources.php`.
