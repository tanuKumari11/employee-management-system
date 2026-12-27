# Leave module: yeh tum khud likhogi

Chhutti maangna, HR ka approve karna, aur approved chhutti ki salary dena. Har step ke baad `mvn test` chalao. Atko toh error copy karke poochho.

Pehle: `git checkout main`, `git pull`, phir `git checkout -b leave-module`

Naya package: `com.roleflow.leave`. **`task` package tumhara namoona hai**, wahan bilkul aisi hi files hain.

## Step 1: Status aur entity

- [ ] `LeaveStatus` enum: `PENDING, APPROVED, REJECTED`
- [ ] `LeaveRequest` entity: `id`, `employee`, `fromDate`, `toDate`, `reason`, `status`

```java
@Entity
@Table(name = "leave_requests")
public class LeaveRequest {
    // Task.java dekhkar fields likho. Naya request hamesha PENDING se shuru hota hai.
}
```

Table ka naam `leave` mat rakhna. MySQL mein `LEAVE` reserved word hai. (Interview mein batane layak baat!)

## Step 2: Repository

- [ ] Ek employee ki saari requests, nayi pehle
- [ ] Sabki requests, nayi pehle
- [ ] Ek mahine ki approved requests

```java
@EntityGraph(attributePaths = "employee")
List<LeaveRequest> findByStatusAndFromDateLessThanEqualAndToDateGreaterThanEqual(
        LeaveStatus status, LocalDate monthEnd, LocalDate monthStart);
```

Socho: `fromDate <= mahine ka aakhri din` aur `toDate >= pehla din` hi kyun? 30 Jan se 2 Feb wali chhutti ka example lekar kaagaz par banao.

## Step 3: Service

- [ ] `ask(employee, from, to, reason)`: `to`, `from` se pehle ho toh `ApiException` (400)
- [ ] `decide(id, status, decider)`: sirf `PENDING` par chale, warna 409. Koi apni khud ki chhutti approve na kar sake.
- [ ] `visibleTo(employee)`: manager ko sab, employee ko sirf apni. `TaskService` mein yahi pattern hai.

## Step 4: Din ginna (sabse zaroori)

Plain Java class banao, `SalaryCalculator` jaisi:

```java
/** Weekdays of this leave that fall inside the month. */
static long paidDays(LocalDate from, LocalDate to, YearMonth month)
```

Hint: `from` aur mahine ke pehle din mein se baad wala lo. `to` aur aakhri din mein se pehle wala lo. Beech ke din `datesUntil(end.plusDays(1))` se lo aur Saturday, Sunday hatao.

## Step 5: Test

`LeaveDaysTest` mein kam se kam:

- [ ] Monday se Wednesday = 3
- [ ] Friday se Monday = 2
- [ ] Do mahinon ke beech ki chhutti, dono mahinon ke liye alag
- [ ] Doosre mahine ki chhutti = 0

## Step 6: Controller

| URL | Kaun |
|---|---|
| `GET /api/leaves` | sab |
| `POST /api/leaves` | sab |
| `PATCH /api/leaves/{id}` | ADMIN, HR |

- [ ] `SecurityConfig` mein `PATCH` wali line jodo. `/api/**` wali line se **upar** rakhna, kyunki pehla match hi chalta hai.

## Step 7: Payroll aur demo data

- [ ] `PayrollService.run` mein approved leave ke din jodo aur `slip.calculate(...)` ko do
- [ ] Koi chhutti ke din office aa gaya toh woh din do baar na gine. Iska test bhi likho.
- [ ] `DemoData.fillWithSamples` mein `employees.deleteAllInBatch()` se **pehle** leave requests delete karo. Warna foreign key ki wajah se app start nahi hogi.

## Step 8: Website

- [ ] `src/pages/leaves.js` banao. `payroll.js` ka structure dekho.
- [ ] `Layout.js` ke `PAGES` mein ek line jodo

## Step 9: Bhejo

```
git add .
git commit -m "Add leave requests and count approved leave in payroll"
git push -u origin leave-module
```

GitHub par **Pull Request** banao. Green tick aaye toh merge karo. Yeh commits tumhare naam se honge, aur interview mein yahi tumhari sabse achhi kahani hogi.
