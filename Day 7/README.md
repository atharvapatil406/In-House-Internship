# Java Networking Programs (`JavaNetworking`)

Open this folder directly in **VS Code** (`File -> Open Folder -> JavaNetworking`). No external JARs are required—everything uses the standard `java.net` and `java.io` JDK packages.

## 1. Single-Terminal Programs
Open the VS Code terminal (`Ctrl + ~`) and run:

- **InetAddressDemo** (Requires Internet for external hostname lookup):
  ```bash
  javac InetAddressDemo.java
  java InetAddressDemo
  ```
- **URLDemo** (Offline URL parsing):
  ```bash
  javac URLDemo.java
  java URLDemo
  ```
- **URLConnectionDemo** (Requires Internet):
  ```bash
  javac URLConnectionDemo.java
  java URLConnectionDemo
  ```
- **NetworkDemo**:
  ```bash
  javac NetworkDemo.java
  java NetworkDemo
  ```

## 2. Two-Terminal Client-Server Programs
Click the **Split Terminal** icon (`Ctrl + Shift + 5`) in VS Code so you have **Terminal 1** and **Terminal 2** side-by-side:

- **TCP Client-Server (Port 5000)**:
  - Terminal 1 (Start Server first):
    ```bash
    javac TCPServer.java
    java TCPServer
    ```
  - Terminal 2 (Run Client second):
    ```bash
    javac TCPClient.java
    java TCPClient
    ```

- **UDP Client-Server (Port 6000)**:
  - Terminal 1 (Start Server first):
    ```bash
    javac UDPServer.java
    java UDPServer
    ```
  - Terminal 2 (Run Client second):
    ```bash
    javac UDPClient.java
    java UDPClient
    ```

- **Bonus Mini Project — Two-Way Interactive Chat (Port 8722)**:
  - Terminal 1: `javac ChatServer.java && java ChatServer`
  - Terminal 2: `javac ChatClient.java && java ChatClient`
