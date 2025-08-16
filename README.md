# 🚀 CryptoSimulator: A Full-Stack Blockchain Simulator  

CryptoSimulator is a **full-stack web application** that simulates the core functionalities of a Proof-of-Work based cryptocurrency.  
It’s an **educational tool** designed to demonstrate fundamental blockchain concepts in a controlled, in-memory environment.  

The application features:  
- A **robust REST API backend** built with **Java + Spring Boot**  
- An **interactive frontend** built with **HTML, CSS, and Vanilla JavaScript**  

Users can:  
✅ Create wallets  
✅ Send funds  
✅ Mine new blocks  
✅ Watch the blockchain grow in real-time  

---
## 🎥 Demo Video


https://github.com/user-attachments/assets/58217450-3d6e-4440-8175-f16bc23b44a8


---

## ✨ Core Features  

- **Wallet Management** – Generate secure wallets with unique public/private **ECDSA** key pairs.  
- **Signed Transactions** – Validate transactions using **digital signatures** to ensure authenticity and ownership of funds.  
- **Realistic Transaction Flow** – Transactions go to a **mempool**, balances update only after block confirmation.  
- **Proof-of-Work Mining** – Mine blocks, solve computational puzzles, confirm transactions, and earn rewards.  
- **Interactive Web UI** – User-friendly interface to manage wallets, send funds, and inspect blockchain state.  

---

## 🛠 Tech Stack  

### Backend  
- Java 17  
- Spring Boot 3 (REST API)  
- Maven (dependency management)  

### Frontend  
- Vanilla JavaScript (ES6+)  
- HTML5  
- CSS3  

---

## 🚀 Getting Started  

Follow these instructions to run the project locally.  

### Prerequisites  
- [Java JDK 17+](https://adoptium.net/)  
- [Apache Maven 3.6+](https://maven.apache.org/)  

### Installation & Running  

```bash
# Clone the repository
git clone https://github.com/malgopesayan/crypto_Simulator.git

# Navigate into the project
cd crypto_Simulator

# Run the Spring Boot app
mvn spring-boot:run
