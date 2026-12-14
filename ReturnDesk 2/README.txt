JAVA-P019 - Product Return and Refund Desk  (Console + JDBC + MySQL)

SETUP
1. Run sql/schema.sql in MySQL.
2. Eclipse: File > New > Java Project (name: ReturnDesk). Copy the 'com' folder into 'src'.
3. Add MySQL Connector/J jar: Project > Build Path > Add External JARs.
4. Open com/productdesk/util/DBConnection.java and set your MySQL USER and PASSWORD.
5. Run com.productdesk.app.Main as Java Application.

Test invoices: INV-1001 (valid), INV-1002 (expired window), INV-1001 item 3 (non-returnable).
