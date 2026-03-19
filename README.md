# PetStore-MVC-WebApp

> A traditional Java Web pet store application with classic MVC layering.

This project is a Java Web pet store application built with a traditional MVC architecture. It uses a layered `Servlet + JSP + DAO + Service` design and implements common e-commerce workflows such as product browsing, search, user registration and login, shopping cart management, and order submission. The codebase also includes image captcha, email verification, product auto-complete, and user operation logging.

## ✨ Highlights

- Built with `Maven` and packaged as a `WAR`
- Web layer implemented with `Servlet` and `JSP`
- DAO-based persistence with MySQL
- User registration, login, logout, and profile update
- Product category browsing, product details, and keyword search
- Shopping cart create/update/remove flows
- Order creation, order history, and order detail view
- Email verification for registration
- Image captcha for login
- Product search auto-complete
- User operation logging

## 🧱 Tech Stack

- Java 21
- Maven
- Servlet 4.0
- JSP / JSTL
- MySQL
- Jackson
- FastJSON
- JavaMail
- Spring Context / Tx / Web
- jQuery

## 📁 Project Structure

```text
src
├─ main
│  ├─ java
│  │  └─ csu.web.mypetstore
│  │     ├─ domain        // domain models
│  │     ├─ persistance   // DAO interfaces, DB utils, mail utils, logging utils
│  │     ├─ service       // business services
│  │     └─ web.servlet   // servlet controllers
│  └─ webapp
│     ├─ WEB-INF
│     │  ├─ jsp           // JSP views
│     │  └─ web.xml       // servlet mappings
│     ├─ css
│     ├─ js
│     └─ images
pom.xml
```

## Main Modules

### 👤 User Module

- User registration
- User login and logout
- Account profile update
- Username availability check
- Email verification code validation during registration
- Image captcha validation during login

### 🐾 Catalog Module

- Store entry page
- Category browsing
- Product and item detail viewing
- Keyword-based product search
- Product auto-complete suggestions
- Personalized product list based on favorite category

### 🛒 Cart Module

- Add item to cart
- Update cart item quantity
- Remove item from cart
- Restore cart data from the database for logged-in users

### 📦 Order Module

- Order information entry
- AJAX order submission
- Order history view
- Order detail view

### 🛠️ Utility and Logging

- User operation logging for actions such as login, search, and order creation
- Email sending utility
- Database connection and resource cleanup utility

## 🚀 Entry URLs

Application home page:

```text
http://localhost:8080/mypetstore/
```

Main store entry:

```text
http://localhost:8080/mypetstore/mainForm
```

Some mapped endpoints in the codebase:

- `/mainForm`
- `/categoryForm`
- `/productForm`
- `/itemForm`
- `/searchForm`
- `/cartForm`
- `/addItemToCart`
- `/updateCart`
- `/removeCartItem`
- `/signonForm`
- `/signOn`
- `/newAccount`
- `/myAccount`
- `/signoff`
- `/checkUsername`
- `/productAutoComplete`
- `/orderEntry`
- `/orderAjaxSubmit`
- `/newOrderForm`
- `/confirmOrder`
- `/listOrder`
- `/viewOrder`
- `/captchaImage`
- `/sendCode`

## ✅ Requirements

- JDK 21
- Maven 3.8+
- MySQL 8.x
- Tomcat 9.x

## ⚙️ Configuration Before Running

### 1. 🗄️ Configure the Database Connection

Update the database connection settings in `src/main/java/csu/web/mypetstore/persistance/DBUtil.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/mypetstore";
private static final String USERNAME = "";
private static final String PASSWORD = "";
```

Fill in your local MySQL username and password, and create a database named `mypetstore` in advance.

Note: there does not appear to be a ready-to-use `.sql` initialization script in the repository, so the database schema may need to be imported or reconstructed separately.

### 2. 📧 Configure Email Verification

Update the sender email settings in `src/main/java/csu/web/mypetstore/persistance/MailUtil.java`:

```java
private static final String HOST = "smtp.qq.com";
private static final String SENDER_EMAIL = "...";
private static final String SENDER_PASSWORD = "...";
```

If you do not need the email verification feature, you can disable the related registration flow or replace the values with your own email account and authorization code.

### 3. 🌐 Deploy to a Servlet Container

The generated package name is:

```text
mypetstore.war
```

After deployment to Tomcat, the default access path is typically:

```text
http://localhost:8080/mypetstore/
```

## 🔨 Build and Run

### 1. 📦 Package the Project

```bash
mvn clean package
```

After packaging, the generated `mypetstore.war` file will be available in the `target/` directory.

### 2. ▶️ Deploy Locally

Copy `target/mypetstore.war` into the Tomcat `webapps/` directory, start Tomcat, and then visit:

```text
http://localhost:8080/mypetstore/
```

## 🧩 Layered Design

### 🧾 Domain

Main domain objects include:

- `Account`
- `Category`
- `Product`
- `Item`
- `Cart`
- `CartItem`
- `Order`
- `LineItem`
- `UserOperationLog`

### 🗃️ Persistence

The persistence layer follows an interface-plus-implementation pattern, for example:

- `AccountDao` / `AccountDaoImpl`
- `ProductDao` / `ProductDaoImpl`
- `OrderDao` / `OrderDaoImpl`

It also includes:

- `DBUtil` for database connection management
- `MailUtil` for verification email sending
- `LogUtils` for user operation logging

### ⚡ Service

- `AccountService` for account-related business logic
- `CatalogService` for catalog and search logic
- `OrderService` for order-related business logic

### 🌍 Web

The web layer uses multiple `HttpServlet` classes as controllers. Most routes are configured in `web.xml`, while some auxiliary endpoints are registered via annotations.

## 📌 Notes

- Database username and password must be configured manually
- The email sender configuration should be replaced with your own credentials
- The project includes dependencies through Maven, while some jar files are also kept under `WEB-INF/lib`
- Some source files contain garbled Chinese comments due to historical encoding issues
- `OrderService` uses Spring annotations, but the project is still primarily a traditional Servlet/JSP MVC application

## 🎓 Good For Learning

This project is useful for learning:

- Traditional Java Web MVC project structure
- How Servlet and JSP work together
- DAO-layer design
- Session management
- Form processing and basic validation
- AJAX communication with JSON responses
- Basic e-commerce workflows on top of MySQL

