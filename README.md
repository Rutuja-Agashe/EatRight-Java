# EatRight

## 📌 About the Project
**EatRight** is a Java Swing-based desktop application designed to help individuals — especially those following a diet plan — track and manage their daily calorie and nutrient intake.  

With EatRight, you can:  
- Create and customize your own diet plans.  
- Add custom food items along with their nutritional details (e.g., calories, fats, proteins, carbohydrates).  
- Create dishes by combining multiple food items.  
- Follow your diet plan regularly and monitor your nutritional intake.  

> **Note:** This project is intended for educational purposes only and is not for commercial use.

---

## 🗄️ Database Setup
The application uses **MySQL** for data storage.  
Follow these steps to set it up:

1. **Install MySQL Workbench**  
   If you don’t have MySQL Workbench installed, download and install it.  
   *Tip:* You can find installation tutorials on YouTube.

2. **Create a MySQL Server**  
   - Username: `root`  
   - Password: *(Set your own password and remember it)*

3. **Generate the Database**  
   - Open MySQL Workbench.  
   - Copy the SQL commands from `SQL.txt` and paste them into the MySQL Workbench query editor.  
   - Execute the script — this will automatically create the required database and tables.

4. **Configure Database Credentials**  
   - Open `DBconnection.java`.  
   - On **line 7**, replace:  
     ```java
     String password = "Your Own Password"; // Your password for the root server
     ```  
     with your actual MySQL root password.

---

## 📦 Adding External Libraries
Some external JAR libraries are required for the project to run.

**Steps:**
1. All required `.jar` files are available in the `/libraries` folder.  
2. Add these JAR files to your project structure:  
   - This process is the same regardless of IDE (VS Code, IntelliJ IDEA, Eclipse, etc.).  
   - If you’re unsure how to do this, search **"How to add JAR files to Java project in [your IDE]"** on YouTube.
3. Once libraries are added successfully, you’re ready to run the project.

---

## ▶️ Running the Project
1. Open the project in your preferred Java IDE.  
2. Ensure MySQL is running and the database has been created.  
3. Run the **`MainMenu.java`** file to start the application.

---

## 💡 Tips
- Always ensure your MySQL server is running before launching the application.  
- Keep your database credentials safe and do not share them publicly.  
- You can customize diet plans, dishes, and food items according to your needs.

---

## 📜 License
This project is provided **for educational use only**. Redistribution or commercial use without permission is prohibited.
