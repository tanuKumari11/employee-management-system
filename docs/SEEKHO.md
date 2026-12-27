# Code samjho, phir interview do

Interviewer code kholkar poochega. Koi pooche ki AI use kiya ya nahi, toh sach bolo: "Pehle maine Next.js frontend banaya tha. Java backend AI ki madad se banaya, use samjha, aur leave module maine khud likha." Aakhri baat tabhi bolna jab [leave module](LEAVE-MODULE.md) sach mein khud likh lo.

## Kis order mein padhna hai

| Din | Files (`backend/src/main/java/com/roleflow`) |
|---|---|
| 1 | `payroll/SalaryCalculator`, phir uska test |
| 2 | `attendance/Attendance` → `AttendanceRepository` → `AttendanceService` → `AttendanceController` |
| 3 | `payroll/Payslip` → `PayrollService` → `PayslipPdf` |
| 4 | `security/SecurityConfig` → `TokenService` → `AuthController` |
| 5 | `src/test/.../ApiTest`, `AttendanceServiceTest`, `MySqlTest` |
| 6 | `frontend/src`: `api.js` → `auth.js` → `useLoad.js` → `pages/tasks.js` |

Ek request ka poora raasta yaad rakho: **Controller → Service → Repository → Database**.

## Interview ke sawaal

**Salary ke liye `double` kyun nahi?**
`double` mein 0.1 + 0.2 theek 0.3 nahi hota. Paise ke liye `BigDecimal` exact hai.

**Pehle multiply, baad mein divide kyun?**
₹10,000 / 30 = 333.33 round ho jaata hai, aur 30 din ka 9,999.90 banta hai. Pehle multiply karne se poore 10,000 aate hain.

**Payroll do baar chala diya toh?**
Purani slip hi update hoti hai. Database mein employee + saal + mahina `unique` hai, isliye doosri slip ban hi nahi sakti.

**`@Transactional` kyun?**
10 mein se 6 logon ki slip ban kar error aa jaye, toh sab wapas ho jaata hai. Aadha payroll kabhi save nahi hota.

**N+1 problem kya hai, aur yahan kaise bachi?**
100 records ke liye 100 alag employee query chalna N+1 hai. `@EntityGraph` employee ko usi query mein le aata hai.

**HR kisi ko Admin bana sakta hai?**
Nahi. URL ka check `SecurityConfig` mein hai, aur "HR sirf employee ko manage karega" wala rule service mein hai.

**Doosre ki payslip ka ID daal diya toh?**
404 aata hai. 403 dete toh pata chal jaata ki woh ID exist karti hai.

**JWT mein kya hai? Employee hata diya toh?**
Employee ID aur role. Har request par `CurrentEmployee` database dekhta hai. Jin requests mein woh use hota hai, wahan hataya hua employee turant ruk jaata hai.

**Employee ko sach mein delete kyun nahi karte?**
Purani payslips usse judi hain. Isliye `active = false` hota hai. Ise soft delete kehte hain.

## Resume mein kya likh sakte ho

Java 21, Spring Boot, REST API, Spring Security, JWT, Spring Data JPA, Hibernate, MySQL, JUnit 5, Mockito, Testcontainers, Docker, GitHub Actions. Sirf woh likhna jo bina dekhe samjha sako.

**Isme nahi hai:** Redis, Kafka, microservices, AWS, asli RFID hardware. Redis aur Kafka ke liye JobCheck ki baat karna.
