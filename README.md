# Spring Batch Demo with MySQL (Docker + MySQL Shell)

This project demonstrates how to set up a MySQL database in Docker, connect via **MySQL Shell**, and run a **Spring Batch job** that imports customer data into the database.

---

## 📌 Prerequisites
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- [MySQL Shell](https://dev.mysql.com/downloads/shell/)

---

## ⚙️ Setup

### 1. Run MySQL in Docker
```bash
docker run --name mysql-demo -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 -d mysql:latest
```

### 2. Connect to MySQL using Shell
Open MySQL Shell:
```bash
mysqlsh
```

Then connect:
```bash
\connect root@localhost:3306
# or
\connect root@localhost:3306 --password
# or directly to our demo DB
\connect root@localhost:3306/batch_processing_demo
```

---

## 🔄 Database Setup

1. Switch to SQL mode:
   ```bash
   \sql
   ```

2. Show existing databases:
   ```sql
   SHOW DATABASES;
   ```

3. Use the project DB:
   ```sql
   USE batch_processing_demo;
   ```

> ⚠️ Note:  
> The `batch_processing_demo` schema is automatically created by Spring Boot because of the property:  
> ```properties
> spring.jpa.hibernate.ddl-auto=create
> ```
> or  
> ```properties
> spring.jpa.hibernate.ddl-auto=update
> ```

Spring Boot takes care of creating the schema and tables on startup.

---

## 🚀 Run the Batch Job

Start the Spring Boot application, then trigger the batch job via API:

```http
GET http://localhost:9191/jobs/importCustomers
```

This will process and insert customer data into the `customers_info` table.

---

## 🔍 Verify Data in MySQL

In MySQL Shell (SQL mode):

```sql
SELECT COUNT(*) FROM customers_info;
```

---

## ⏩ Shortcut Connection

Directly connect in SQL mode to the demo DB:

```bash
mysqlsh --sql root@localhost:3306/batch_processing_demo -p
```

---
