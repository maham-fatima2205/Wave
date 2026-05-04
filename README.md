# TaskFlow — Setup Guide (macOS)

## What you need to install (one-time setup)

### Step 1 — Install Homebrew (Mac package manager)
Open Terminal and paste:
```
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
```

### Step 2 — Install Java (JDK 17)
```
brew install openjdk@17
```
Then add it to your PATH (paste both lines):
```
echo 'export PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```
Verify it works:
```
java -version
```
You should see something like: `openjdk version "17.x.x"`

---

### Step 3 — Install MySQL
```
brew install mysql
brew services start mysql
```
Then secure it (follow the prompts — you can press Enter to skip a root password for local dev):
```
mysql_secure_installation
```

---

### Step 4 — Create the database
In Terminal:
```
mysql -u root -p
```
If you set no password just press Enter. Then run:
```sql
source /path/to/taskflow/database_setup.sql
```
Or paste the file contents directly. Type `exit` when done.

**Test user created:**  username = `testuser`  password = `password123`

---

### Step 5 — Download the MySQL JDBC driver
1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Choose **Platform Independent → ZIP Archive** → Download (no login needed, click "No thanks")
3. Unzip it, find `mysql-connector-j-x.x.x.jar`
4. Copy that `.jar` file into your project's `lib/` folder
5. Rename it to `mysql-connector-j-8.3.0.jar`  
   (or update the filename in `.vscode/launch.json` and the compile command below)

---

### Step 6 — Open in VS Code
1. Install VS Code: https://code.visualstudio.com
2. Install the **Extension Pack for Java** (from the Extensions sidebar)
3. Open the `taskflow` folder: **File → Open Folder → select taskflow**
4. VS Code will detect it as a Java project automatically

---

## Compile & Run (Terminal commands)

Make sure you are inside the `taskflow/` folder in Terminal:
```
cd /path/to/taskflow
```

### Compile
```
javac -cp "lib/mysql-connector-j-8.3.0.jar" \
      -d bin \
      src/models/*.java src/dao/*.java src/views/*.java src/Main.java
```

### Run
```
java -cp "bin:lib/mysql-connector-j-8.3.0.jar" Main
```

> On Windows use `;` instead of `:` in the classpath (not needed on Mac).

---

## Project folder structure
```
taskflow/
├── .vscode/
│   ├── settings.json       ← tells VS Code where src/bin/lib are
│   └── launch.json         ← green Run button config
├── src/
│   ├── Main.java           ← entry point
│   ├── models/
│   │   ├── DatabaseConnection.java
│   │   ├── User.java
│   │   ├── Workspace.java
│   │   ├── WorkspaceMember.java
│   │   └── SessionManager.java
│   ├── dao/
│   │   ├── UserDAO.java
│   │   └── WorkspaceDAO.java
│   └── views/
│       ├── LoginFrame.java
│       ├── SignupFrame.java
│       ├── MainDashboardFrame.java
│       ├── EditProfileFrame.java
│       ├── WorkspaceFrame.java
│       └── MembersFrame.java
├── lib/
│   └── mysql-connector-j-8.3.0.jar   ← you download this
├── bin/                               ← compiled .class files go here
├── database_setup.sql                 ← run this in MySQL once
└── README.md
```

---

## If you set a MySQL password
Open `src/models/DatabaseConnection.java` and change:
```java
private static final String PASSWORD = "";
```
to:
```java
private static final String PASSWORD = "your_actual_password";
```

---

## Quick checklist before running
- [ ] `java -version` works in Terminal
- [ ] MySQL is running (`brew services list` shows mysql as `started`)
- [ ] `database_setup.sql` has been run
- [ ] `mysql-connector-j-*.jar` is in the `lib/` folder
- [ ] `DatabaseConnection.java` has the right password (blank if none)
- [ ] Project compiled with no errors
